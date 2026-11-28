package com.owlex.devmanager.ui.screens.inventory

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.domain.model.Supplier
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.parseAmount
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductFormUiState(
    val name: String = "",
    val cost: String = "",
    val price: String = "",
    val barcode: String = "",
    val expiryMillis: Long? = null,
    val supplierId: Long? = null,
    val investorId: Long? = null,
    val categoryId: Long? = null,
    val rate: String = "",
    val quantity: String = "",
    val unit: SaleUnit = SaleUnit.UNIT,
    val lowStock: String = "",
    val packSize: String = "",
    val imagePath: String? = null,
    val suppliers: List<Supplier> = emptyList(),
    val investors: List<Investor> = emptyList(),
    val categories: List<Category> = emptyList(),
    val nameError: Boolean = false,
    val costError: Boolean = false,
    val priceError: Boolean = false,
    val rateError: Boolean = false,
    val quantityError: Boolean = false,
    val lowStockError: Boolean = false,
    val packSizeError: Boolean = false,
    val barcodeUsed: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val isEditing: Boolean = false,
) {
    /** The investor fields stay locked until at least one investor exists in the app. */
    val investorEnabled: Boolean get() = investors.isNotEmpty()

    /** The rate stays locked until an investor is chosen. */
    val rateEnabled: Boolean get() = investorId != null

    val profitCents: Long? get() {
        val c = parseCents(cost) ?: return null
        val p = parseCents(price) ?: return null
        return p - c
    }

    /** Cost of one pack: pack size times the unit cost; null until both are valid. */
    val packCostCents: Long? get() {
        val n = parseAmount(packSize)?.takeIf { it > 0 } ?: return null
        return Math.round(n * (parseCents(cost) ?: return null))
    }

    /** Selling price of one pack: pack size times the unit price; null until both are valid. */
    val packPriceCents: Long? get() {
        val n = parseAmount(packSize)?.takeIf { it > 0 } ?: return null
        return Math.round(n * (parseCents(price) ?: return null))
    }

    /** Profit as a percentage of the cost; null when the cost is zero or unknown. */
    val profitPercent: Double? get() {
        val c = parseCents(cost)?.takeIf { it > 0 } ?: return null
        return (profitCents ?: return null) * 100.0 / c
    }
}

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val products: ProductRepository,
    private val catalog: CatalogRepository,
) : ViewModel() {

    private var editingId: Long = 0
    private var editingCreatedAt: Long = System.currentTimeMillis()

    private val _state = MutableStateFlow(ProductFormUiState())
    val uiState: StateFlow<ProductFormUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { catalog.observeCategories().collect { list -> _state.update { it.copy(categories = list) } } }
        viewModelScope.launch { catalog.observeSuppliers().collect { list -> _state.update { it.copy(suppliers = list) } } }
        viewModelScope.launch {
            catalog.observeInvestors().collect { list ->
                _state.update { s ->
                    val keep = s.investorId?.takeIf { id -> list.any { it.id == id } }
                    s.copy(investors = list, investorId = keep, rate = if (keep == null) "" else s.rate)
                }
            }
        }
    }

    /** Fills the form with an existing product; later saves update it instead of adding a new one. */
    fun load(id: Long) {
        if (editingId == id) return
        viewModelScope.launch {
            val product = products.get(id) ?: return@launch
            editingId = product.id
            editingCreatedAt = product.createdAt
            _state.update {
                it.copy(
                    name = product.name, cost = plainMoney(product.costCents), price = plainMoney(product.priceCents),
                    barcode = product.barcode.orEmpty(), expiryMillis = product.expiryDate,
                    supplierId = product.supplierId, investorId = product.investorId, categoryId = product.categoryId,
                    rate = product.investorRatePercent?.let(::formatQuantity).orEmpty(),
                    quantity = formatQuantity(product.quantity), unit = product.unit,
                    lowStock = if (product.lowStockAlert > 0) formatQuantity(product.lowStockAlert) else "",
                    packSize = if (product.packSize > 0) formatQuantity(product.packSize) else "",
                    imagePath = product.imagePath, isEditing = true,
                )
            }
        }
    }

    fun onName(v: String) = _state.update { it.copy(name = v, nameError = false) }
    fun onCost(v: String) = _state.update { it.copy(cost = v, costError = false) }
    fun onPrice(v: String) = _state.update { it.copy(price = v, priceError = false) }
    fun onBarcode(v: String) = _state.update { it.copy(barcode = v.trim(), barcodeUsed = false) }
    fun onExpiry(millis: Long?) = _state.update { it.copy(expiryMillis = millis) }
    fun onCategory(id: Long?) = _state.update { it.copy(categoryId = id) }
    fun onSupplier(id: Long?) = _state.update { it.copy(supplierId = id) }
    fun onInvestor(id: Long?) = _state.update { it.copy(investorId = id, rate = if (id == null) "" else it.rate, rateError = false) }
    fun onRate(v: String) = _state.update { it.copy(rate = v, rateError = false) }
    fun onQuantity(v: String) = _state.update { it.copy(quantity = v, quantityError = false) }
    fun onUnit(u: SaleUnit) = _state.update { it.copy(unit = u) }
    fun onPackSize(v: String) = _state.update { it.copy(packSize = v, packSizeError = false) }
    fun onLowStock(v: String) = _state.update { it.copy(lowStock = v, lowStockError = false) }

    fun onImagePicked(uri: String) {
        viewModelScope.launch {
            runCatching { products.saveImage(uri) }.onSuccess { path -> _state.update { it.copy(imagePath = path) } }
        }
    }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val cost = parseCents(s.cost)
        val price = parseCents(s.price)
        val quantity = parseAmount(s.quantity, blankAsZero = true)
        val lowStock = parseAmount(s.lowStock, blankAsZero = true)
        val packSize = parseAmount(s.packSize, blankAsZero = true)
        val rate = if (s.investorId != null) parseAmount(s.rate)?.takeIf { it <= 100.0 } else null
        val invalid = s.name.isBlank() || cost == null || price == null || quantity == null || lowStock == null || packSize == null ||
            (s.investorId != null && rate == null)
        if (invalid) {
            _state.update {
                it.copy(
                    nameError = s.name.isBlank(), costError = cost == null, priceError = price == null,
                    quantityError = quantity == null, lowStockError = lowStock == null, packSizeError = packSize == null,
                    rateError = s.investorId != null && rate == null,
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val barcode = s.barcode.ifBlank { null }
            if (barcode != null && products.barcodeExists(barcode, editingId)) {
                _state.update { it.copy(saving = false, barcodeUsed = true) }
                return@launch
            }
            try {
                val product =
                    Product(
                        id = editingId, createdAt = editingCreatedAt,
                        name = s.name.trim(), imagePath = s.imagePath, costCents = cost!!, priceCents = price!!,
                        barcode = barcode, expiryDate = s.expiryMillis, supplierId = s.supplierId, categoryId = s.categoryId,
                        investorId = s.investorId, investorRatePercent = rate, quantity = quantity!!,
                        unit = s.unit, lowStockAlert = lowStock!!, packSize = packSize!!,
                    )
                if (editingId != 0L) products.update(product) else products.add(product)
                _state.update { it.copy(saving = false, saved = true) }
            } catch (e: SQLiteConstraintException) {
                _state.update { it.copy(saving = false, barcodeUsed = true) }
            }
        }
    }
}
