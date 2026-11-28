package com.owlex.devmanager.ui.screens.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.Client
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SaleLine
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ClientRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.repository.SaleRepository
import com.owlex.devmanager.ui.parseCents
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DiscountMode { PERCENT, AMOUNT }

/** A cart put aside to serve another customer; restored later with its discount and client. */
private data class HeldCart(
    val id: Long, val createdAt: Long, val cart: Map<Long, Double>,
    val mode: DiscountMode, val discount: String, val clientId: Long?,
)

/** What the held-carts list shows for one parked cart. */
data class HeldSummary(val id: Long, val createdAt: Long, val itemCount: Int, val totalCents: Long, val clientName: String?)

/** Discount in cents for a [subtotalCents]: a percent of it or a fixed amount, never more than the subtotal. */
fun discountOf(subtotalCents: Long, mode: DiscountMode, text: String): Long {
    val v = parseCents(text) ?: return 0
    val raw = if (mode == DiscountMode.PERCENT) Math.round(subtotalCents * (v / 100.0) / 100.0) else v
    return raw.coerceIn(0, subtotalCents)
}

data class PosLine(val product: Product, val quantity: Double) {
    val totalCents: Long get() = Math.round(quantity * product.priceCents)
}

data class PosUiState(
    val query: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val products: List<Product> = emptyList(),
    val lines: List<PosLine> = emptyList(),
    val discountMode: DiscountMode = DiscountMode.PERCENT,
    val discountText: String = "",
    val clients: List<Client> = emptyList(),
    val clientId: Long? = null,
    /** Amount the client pays now; null means the whole total. Only used when a client is chosen. */
    val paidText: String? = null,
    /** Every product, for the quick search inside the cart. */
    val catalog: List<Product> = emptyList(),
    val heldCarts: List<HeldSummary> = emptyList(),
) {
    val itemCount: Int get() = lines.size
    val subtotalCents: Long get() = lines.sumOf { it.totalCents }

    val discountCents: Long get() = discountOf(subtotalCents, discountMode, discountText)
    val totalCents: Long get() = subtotalCents - discountCents

    /** What is paid now: everything for a walk-in customer, the typed amount (capped by the total) for a client. */
    val paidCents: Long get() =
        if (clientId == null) totalCents else (paidText?.let { parseCents(it) } ?: totalCents).coerceIn(0, totalCents)
    val remainingCents: Long get() = totalCents - paidCents
    fun inCart(productId: Long): Double = lines.firstOrNull { it.product.id == productId }?.quantity ?: 0.0
}

@HiltViewModel
class PosViewModel @Inject constructor(
    productRepo: ProductRepository,
    catalog: CatalogRepository,
    clientRepo: ClientRepository,
    private val sales: SaleRepository,
) : ViewModel() {

    private data class Local(
        val query: String = "",
        val categoryId: Long? = null,
        val cart: Map<Long, Double> = emptyMap(),
        val mode: DiscountMode = DiscountMode.PERCENT,
        val discount: String = "",
        val clientId: Long? = null,
        val paid: String? = null,
        val held: List<HeldCart> = emptyList(),
    )

    private val local = MutableStateFlow(Local())
    private val allProducts = productRepo.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<PosUiState> = combine(
        allProducts, catalog.observeCategories(), clientRepo.observeAccounts(), local,
    ) { products, categories, accounts, l ->
        val q = l.query.trim()
        PosUiState(
            query = l.query,
            categories = categories,
            selectedCategoryId = l.categoryId,
            products = products.filter { p ->
                (l.categoryId == null || p.categoryId == l.categoryId) &&
                    (q.isEmpty() || p.name.contains(q, ignoreCase = true) || p.barcode == q)
            },
            // A product removed or sold out elsewhere drops out of the cart.
            lines = products.mapNotNull { p -> l.cart[p.id]?.let { PosLine(p, it.coerceAtMost(p.quantity)) } }
                .filter { it.quantity > 0 },
            discountMode = l.mode,
            discountText = l.discount,
            clients = accounts.map { it.client },
            clientId = l.clientId,
            paidText = l.paid,
            catalog = products,
            heldCarts = l.held.map { h ->
                val sub = products.sumOf { p -> Math.round((h.cart[p.id] ?: 0.0) * p.priceCents) }
                HeldSummary(
                    h.id, h.createdAt, products.count { h.cart.containsKey(it.id) }, sub - discountOf(sub, h.mode, h.discount),
                    accounts.firstOrNull { it.client.id == h.clientId }?.client?.name,
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PosUiState())

    /** A scanned barcode puts the matching product straight into the cart; unknown codes go to the search field. */
    fun scanned(code: String) {
        val match = allProducts.value.firstOrNull { it.barcode == code }
        if (match != null) add(match) else setQuery(code)
    }

    fun setQuery(text: String) = local.update { it.copy(query = text) }
    fun selectCategory(id: Long?) = local.update { it.copy(categoryId = id) }

    fun add(product: Product) = local.update {
        val next = (it.cart[product.id] ?: 0.0) + 1.0
        if (next > product.quantity) it else it.copy(cart = it.cart + (product.id to next))
    }

    /** Adds a weighed product by the money the buyer pays: the quantity is that money divided by the unit price. */
    fun addByPrice(product: Product, cents: Long) = local.update {
        if (cents <= 0 || product.priceCents <= 0) return@update it
        val next = ((it.cart[product.id] ?: 0.0) + cents.toDouble() / product.priceCents).coerceAtMost(product.quantity)
        it.copy(cart = it.cart + (product.id to next))
    }

    fun remove(product: Product) = local.update { l ->
        val left = (l.cart[product.id] ?: return@update l) - 1.0
        l.copy(cart = if (left > 1e-9) l.cart + (product.id to left) else l.cart - product.id)
    }

    fun drop(product: Product) = local.update { it.copy(cart = it.cart - product.id) }

    fun clear() = local.update { it.copy(cart = emptyMap(), discount = "", paid = null, clientId = null) }

    /** Puts the current cart aside (with its discount and client) and starts an empty one. */
    fun hold() = local.update { l ->
        if (l.cart.isEmpty()) l else l.copy(
            held = l.held + HeldCart(System.currentTimeMillis(), System.currentTimeMillis(), l.cart, l.mode, l.discount, l.clientId),
            cart = emptyMap(), discount = "", paid = null, clientId = null,
        )
    }

    /** Brings a held cart back; a cart that is being built right now is held in its place. */
    fun restore(id: Long) = local.update { l ->
        val h = l.held.firstOrNull { it.id == id } ?: return@update l
        val rest = l.held - h
        val swapped = if (l.cart.isEmpty()) rest else rest + HeldCart(System.nanoTime(), System.currentTimeMillis(), l.cart, l.mode, l.discount, l.clientId)
        l.copy(held = swapped, cart = h.cart, mode = h.mode, discount = h.discount, clientId = h.clientId, paid = null)
    }

    fun deleteHeld(id: Long) = local.update { l -> l.copy(held = l.held.filterNot { it.id == id }) }

    fun setDiscountMode(mode: DiscountMode) = local.update { it.copy(mode = mode) }
    fun setDiscount(text: String) = local.update { it.copy(discount = text) }
    fun selectClient(id: Long?) = local.update { it.copy(clientId = id, paid = null) }
    fun setPaid(text: String) = local.update { it.copy(paid = text) }

    /** Sells everything in the cart; the quantities leave the stock and any unpaid part becomes the client's debt. */
    fun checkout(onDone: () -> Unit) {
        val s = uiState.value
        if (s.lines.isEmpty()) return
        viewModelScope.launch {
            sales.sell(
                s.lines.map { SaleLine(it.product.id, it.product.name, it.quantity, it.product.priceCents, it.product.costCents) },
                s.totalCents, s.paidCents, s.clientId,
            )
            clear()
            onDone()
        }
    }
}
