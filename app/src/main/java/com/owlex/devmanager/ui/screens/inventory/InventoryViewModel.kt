package com.owlex.devmanager.ui.screens.inventory

import com.owlex.devmanager.domain.model.ExpiryStatus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Quick stock filters shown under the category strip. */
enum class StockFilter { ALL, LOW, OUT, SOON, EXPIRED }

data class InventoryUiState(
    val loaded: Boolean = false,
    val categories: List<Category> = emptyList(),
    /** Null means every product. */
    val selectedCategoryId: Long? = null,
    /** True after a long press on the category strip: delete and add buttons are shown. */
    val editingCategories: Boolean = false,
    /** Products of the selected category. */
    val products: List<Product> = emptyList(),
    val filter: StockFilter = StockFilter.ALL,
    /** Investor names by id, to show who owns a product. */
    val investorNames: Map<Long, String> = emptyMap(),
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val products: ProductRepository,
    private val catalog: CatalogRepository,
) : ViewModel() {

    private val selected = MutableStateFlow<Long?>(null)
    private val editing = MutableStateFlow(false)
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(StockFilter.ALL)

    val uiState: StateFlow<InventoryUiState> = combine(
        products.observeAll(), catalog.observeCategories(), selected, editing, query, filter, catalog.observeInvestors(),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val all = values[0] as List<Product>
        @Suppress("UNCHECKED_CAST")
        val categories = values[1] as List<Category>
        val sel = values[2] as Long?
        val edit = values[3] as Boolean
        val q = values[4] as String
        val f = values[5] as StockFilter
        @Suppress("UNCHECKED_CAST")
        val owners = values[6] as List<com.owlex.devmanager.domain.model.Investor>
        // A deleted category falls back to "All".
        val active = sel?.takeIf { id -> categories.any { it.id == id } }
        InventoryUiState(
            loaded = true,
            categories = categories,
            selectedCategoryId = active,
            editingCategories = edit,
            products = when {
                // A search looks through every product, whatever category is selected.
                q.isNotBlank() -> all.filter {
                    it.name.contains(q.trim(), ignoreCase = true) || it.barcode?.contains(q.trim(), ignoreCase = true) == true
                }
                active == null -> all
                else -> all.filter { it.categoryId == active }
            }.filter { matches(it, f) },
            filter = f,
            investorNames = owners.associate { it.id to it.name },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InventoryUiState())

    fun selectFilter(f: StockFilter) {
        filter.value = f
    }

    private fun matches(p: Product, f: StockFilter): Boolean = when (f) {
        StockFilter.ALL -> true
        StockFilter.LOW -> p.isLowStock
        StockFilter.OUT -> p.quantity <= 0
        StockFilter.SOON -> p.expiryStatus() == ExpiryStatus.SOON
        StockFilter.EXPIRED -> p.expiryStatus() == ExpiryStatus.EXPIRED
    }

    fun selectCategory(id: Long?) {
        selected.value = id
        editing.value = false
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun writeOff(id: Long, quantity: Double, reason: com.owlex.devmanager.domain.model.WriteOffReason) {
        viewModelScope.launch { products.writeOff(id, quantity, reason) }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch { products.delete(id) }
    }

    fun startEditingCategories() = editing.update { true }
    fun stopEditingCategories() = editing.update { false }

    fun addCategory(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { catalog.addCategory(clean) }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch { catalog.deleteCategory(id) }
    }
}
