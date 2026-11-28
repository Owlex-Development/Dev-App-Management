package com.owlex.devmanager.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.data.local.InvestorDao
import com.owlex.devmanager.data.local.InvestorEntity
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.PurchaseLine
import com.owlex.devmanager.domain.model.SaleLine
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ClientRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.repository.PurchaseRepository
import com.owlex.devmanager.domain.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class DemoState { IDLE, LOADING, DONE, ALREADY }

/**
 * Fills the app with sample data of every kind (stock states, units, packs, investors, debts and credits)
 * so each screen can be tried. Safe to press twice: it stops when the first demo barcode already exists.
 */
@HiltViewModel
class DemoViewModel @Inject constructor(
    private val products: ProductRepository,
    private val catalog: CatalogRepository,
    private val purchases: PurchaseRepository,
    private val clients: ClientRepository,
    private val sales: SaleRepository,
    private val investors: InvestorDao,
) : ViewModel() {
    private val _state = MutableStateFlow(DemoState.IDLE)
    val state: StateFlow<DemoState> = _state

    fun load() {
        if (_state.value == DemoState.LOADING) return
        _state.value = DemoState.LOADING
        viewModelScope.launch {
            _state.value = if (products.barcodeExists("DEMO0001")) DemoState.ALREADY else { seed(); DemoState.DONE }
        }
    }

    private suspend fun seed() {
        val day = 24L * 60 * 60 * 1000
        val today = System.currentTimeMillis() / day * day

        val drinks = catalog.addCategory("Drinks")
        val snacks = catalog.addCategory("Snacks")
        val dairy = catalog.addCategory("Dairy")
        val produce = catalog.addCategory("Produce")
        val cleaning = catalog.addCategory("Cleaning")

        val alpha = catalog.addSupplier("Al Noor Wholesale", "+212600000001")
        val fresh = catalog.addSupplier("Fresh Farms", "+212600000002")
        val clean = catalog.addSupplier("CleanCo Supplies", "+212600000003")
        val bev = catalog.addSupplier("Beverage Hub", null)
        catalog.addSupplier("Empty Supplier (no products)", "+212600000005")

        val partner = investors.insert(InvestorEntity(name = "Partner A"))

        suspend fun add(p: Product) = products.add(p)

        val cola = add(Product(name = "Cola 1L", costCents = 700, priceCents = 1000, barcode = "DEMO0001", categoryId = drinks, supplierId = bev, quantity = 48.0, lowStockAlert = 12.0, packSize = 6.0))
        val water = add(Product(name = "Mineral Water 1.5L", costCents = 300, priceCents = 500, barcode = "DEMO0002", categoryId = drinks, supplierId = bev, quantity = 120.0, lowStockAlert = 24.0, packSize = 6.0))
        val juice = add(Product(name = "Orange Juice", costCents = 900, priceCents = 1400, barcode = "DEMO0003", categoryId = drinks, supplierId = bev, quantity = 5.0, lowStockAlert = 10.0, expiryDate = today + 12 * day))
        val chips = add(Product(name = "Potato Chips", costCents = 400, priceCents = 700, barcode = "DEMO0004", categoryId = snacks, supplierId = alpha, quantity = 36.0, lowStockAlert = 10.0, packSize = 12.0, expiryDate = today + 120 * day))
        val biscuits = add(Product(name = "Chocolate Biscuits", costCents = 550, priceCents = 900, barcode = "DEMO0005", categoryId = snacks, supplierId = alpha, quantity = 0.0, lowStockAlert = 8.0))
        val milk = add(Product(name = "Fresh Milk 1L", costCents = 600, priceCents = 850, barcode = "DEMO0006", categoryId = dairy, supplierId = fresh, quantity = 20.0, lowStockAlert = 6.0, expiryDate = today + 5 * day))
        add(Product(name = "Yogurt Cup", costCents = 250, priceCents = 400, barcode = "DEMO0007", categoryId = dairy, supplierId = fresh, quantity = 18.0, lowStockAlert = 6.0, expiryDate = today - 3 * day))
        val cheese = add(Product(name = "White Cheese", costCents = 4200, priceCents = 5500, categoryId = dairy, supplierId = fresh, quantity = 4.5, lowStockAlert = 2.0, unit = SaleUnit.KILOGRAM, expiryDate = today + 20 * day))
        val tomato = add(Product(name = "Tomatoes", costCents = 500, priceCents = 900, categoryId = produce, supplierId = fresh, quantity = 25.0, lowStockAlert = 5.0, unit = SaleUnit.KILOGRAM))
        val olive = add(Product(name = "Olive Oil", costCents = 3500, priceCents = 4800, categoryId = produce, supplierId = alpha, quantity = 30.0, lowStockAlert = 5.0, unit = SaleUnit.LITER, investorId = partner, investorRatePercent = 20.0))
        val soap = add(Product(name = "Dish Soap", costCents = 800, priceCents = 1300, barcode = "DEMO0008", categoryId = cleaning, supplierId = clean, quantity = 14.0, lowStockAlert = 4.0, packSize = 12.0, investorId = partner, investorRatePercent = 10.0))
        val bleach = add(Product(name = "Bleach 2L", costCents = 1000, priceCents = 1600, barcode = "DEMO0009", categoryId = cleaning, supplierId = clean, quantity = 3.0, lowStockAlert = 5.0))
        add(Product(name = "Loose Candy (no barcode, no category)", costCents = 50, priceCents = 100, quantity = 200.0))

        // Purchases: one with debt, one fully paid, one overpaid (credit), one untouched supplier.
        purchases.buy(alpha, listOf(PurchaseLine(chips, "Potato Chips", 24.0, 400), PurchaseLine(biscuits, "Chocolate Biscuits", 20.0, 550)), 20600, 10000)
        purchases.buy(fresh, listOf(PurchaseLine(milk, "Fresh Milk 1L", 12.0, 600), PurchaseLine(tomato, "Tomatoes", 10.0, 500)), 12200, 12200)
        purchases.buy(bev, listOf(PurchaseLine(cola, "Cola 1L", 24.0, 700)), 16800, 20000)
        purchases.payDebt(alpha, 2000)

        // Clients: debt, credit, settled and a brand new one.
        clients.add("Sara Benali", "+212611000001")
        clients.add("Youssef Amrani", "+212611000002")
        clients.add("Layla Haddad", "+212611000003")
        clients.add("New Client (no activity)", null)
        val accounts = clients.observeAccounts().first()
        fun idOf(name: String) = accounts.first { it.client.name == name }.client.id
        val sara = idOf("Sara Benali")
        val youssef = idOf("Youssef Amrani")
        val layla = idOf("Layla Haddad")

        sales.sell(listOf(SaleLine(cola, "Cola 1L", 6.0, 1000, 700), SaleLine(chips, "Potato Chips", 4.0, 700, 400)), 8800, 3000, sara)
        sales.sell(listOf(SaleLine(milk, "Fresh Milk 1L", 3.0, 850, 600), SaleLine(cheese, "White Cheese", 1.2, 5500, 4200)), 9150, 9150, youssef)
        sales.sell(listOf(SaleLine(olive, "Olive Oil", 2.0, 4800, 3500), SaleLine(soap, "Dish Soap", 2.0, 1300, 800)), 12200, 12200, layla)
        sales.sell(listOf(SaleLine(water, "Mineral Water 1.5L", 2.0, 500, 300)), 1000, 1000, null)
        sales.sell(listOf(SaleLine(bleach, "Bleach 2L", 1.0, 1600, 1000), SaleLine(juice, "Orange Juice", 2.0, 1400, 900)), 4400, 4400, null)
        clients.addDebt(sara, 2500)
        clients.receivePayment(youssef, 1500)   // paid extra -> credit
        clients.receivePayment(sara, 1000)
    }
}
