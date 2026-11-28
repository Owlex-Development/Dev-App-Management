package com.owlex.devmanager.ui.screens.suppliers

import com.owlex.devmanager.domain.model.HistoryEntry
import com.owlex.devmanager.domain.model.PurchaseLine
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.Supplier
import com.owlex.devmanager.domain.model.SupplierAccount
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.repository.PurchaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One product in the purchase cart; [quantity] is in the product's own unit. */
data class CartLine(val product: Product, val quantity: Double) {
    val costCents: Long get() = Math.round(quantity * product.costCents)
    val profitCents: Long get() = Math.round(quantity * product.profitCents)
    val packs: Double? get() = if (product.hasPack) quantity / product.packSize else null
}

data class SuppliersUiState(
    val suppliers: List<Supplier> = emptyList(),
    /** Supplier chosen on the Purchase tab; falls back to the first supplier. */
    val selected: Supplier? = null,
    /** Products sold by [selected]. */
    val products: List<Product> = emptyList(),
    val cart: List<CartLine> = emptyList(),
    val accounts: List<SupplierAccount> = emptyList(),
    /** [suppliers] narrowed by the search text; used by the Suppliers tab. */
    val visibleSuppliers: List<Supplier> = emptyList(),
    /** Products of [selected] that are at or below their low stock alert. */
    val lowStockProducts: List<Product> = emptyList(),
) {
    /** Balance with the selected supplier before this purchase: positive is a debt, negative is extra paid. */
    val previousBalanceCents: Long get() = accounts.firstOrNull { it.supplier.id == selected?.id }?.balanceCents ?: 0L

    val cartTotalCents: Long get() = cart.sumOf { it.costCents }
    val cartProfitCents: Long get() = cart.sumOf { it.profitCents }
    fun inCart(productId: Long): Double = cart.firstOrNull { it.product.id == productId }?.quantity ?: 0.0
}

@HiltViewModel
class SuppliersViewModel @Inject constructor(
    private val catalog: CatalogRepository,
    productRepo: ProductRepository,
    private val purchases: PurchaseRepository,
) : ViewModel() {

    private data class Local(
        val selectedId: Long? = null,
        /** Product id to quantity; always belongs to the selected supplier. */
        val cart: Map<Long, Double> = emptyMap(),
        val query: String = "",
    )

    private val local = MutableStateFlow(Local())

    val uiState: StateFlow<SuppliersUiState> = combine(
        catalog.observeSuppliers(), productRepo.observeAll(), local, purchases.observeAccounts(),
    ) { suppliers, products, l, accounts ->
        val chosen = suppliers.firstOrNull { it.id == l.selectedId } ?: suppliers.firstOrNull()
        val own = if (chosen == null) emptyList() else products.filter { it.supplierId == chosen.id }
        val q = l.query.trim()
        SuppliersUiState(
            suppliers = suppliers,
            selected = chosen,
            products = if (q.isEmpty()) own else own.filter { it.name.contains(q, ignoreCase = true) || it.barcode == q },
            // The cart keeps every chosen product, even when the search hides it from the list.
            cart = own.mapNotNull { p -> l.cart[p.id]?.let { CartLine(p, it) } },
            accounts = accounts,
            lowStockProducts = own.filter { it.isLowStock },
            visibleSuppliers = if (q.isEmpty()) suppliers else suppliers.filter { it.name.contains(q, ignoreCase = true) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuppliersUiState())

    fun setQuery(query: String) = local.update { it.copy(query = query) }

    fun select(id: Long) = local.update { it.copy(selectedId = id, cart = emptyMap()) }

    fun clearCart() = local.update { it.copy(cart = emptyMap()) }

    private fun step(product: Product) = if (product.hasPack) product.packSize else 1.0

    fun addToCart(product: Product) = local.update {
        it.copy(cart = it.cart + (product.id to (it.cart[product.id] ?: 0.0) + step(product)))
    }

    fun removeFromCart(product: Product) = local.update { l ->
        val left = (l.cart[product.id] ?: return@update l) - step(product)
        l.copy(cart = if (left > 1e-9) l.cart + (product.id to left) else l.cart - product.id)
    }

    fun addSupplier(name: String, phone: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val id = catalog.addSupplier(clean, phone.trim().ifEmpty { null })
            local.update { it.copy(selectedId = id, cart = emptyMap()) }
        }
    }

    /** Buys everything in the cart: the quantities go straight into the stock. */
    fun buy(paidCents: Long) {
        val s = uiState.value
        val supplier = s.selected ?: return
        if (s.cart.isEmpty()) return
        val total = s.cartTotalCents
        viewModelScope.launch {
            purchases.buy(
                supplier.id,
                s.cart.map { PurchaseLine(it.product.id, it.product.name, it.quantity, it.product.costCents) },
                total, paidCents.coerceAtLeast(0),
            )
            clearCart()
        }
    }

    suspend fun statement(supplierId: Long) = purchases.statement(supplierId)

    /** Every purchase and payment of the supplier, newest first. */
    suspend fun history(supplierId: Long): List<HistoryEntry> {
        val all = purchases.statement(supplierId, limit = 1000)
        return (all.purchases.map { HistoryEntry.Purchase(it) } + all.payments.map { HistoryEntry.Payment(it) })
            .sortedByDescending { it.dateMillis }
    }

    /** Puts every low stock product of the selected supplier in the cart, enough to reach twice its alert level. */
    fun reorderLowStock() {
        val low = uiState.value.lowStockProducts
        local.update { l ->
            l.copy(cart = l.cart + low.associate { p -> p.id to maxOf(l.cart[p.id] ?: 0.0, reorderQuantity(p)) })
        }
    }

    private fun reorderQuantity(p: Product): Double {
        val step = step(p)
        val packs = Math.ceil((p.lowStockAlert * 2 - p.quantity) / step).coerceAtLeast(1.0)
        return packs * step
    }

    fun updateSupplier(id: Long, name: String, phone: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { catalog.updateSupplier(id, clean, phone.trim().ifEmpty { null }) }
    }

    fun deleteSupplier(id: Long) {
        viewModelScope.launch {
            purchases.deleteSupplier(id)
            local.update { it.copy(selectedId = null, cart = emptyMap()) }
        }
    }

    fun payDebt(supplierId: Long, amountCents: Long) {
        if (amountCents <= 0) return
        viewModelScope.launch { purchases.payDebt(supplierId, amountCents) }
    }
}
