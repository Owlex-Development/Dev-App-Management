package com.owlex.devmanager.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.PurchaseLine
import com.owlex.devmanager.domain.model.SaleLine
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.domain.model.WriteOffReason
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ClientRepository
import com.owlex.devmanager.domain.repository.InvestorRepository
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

enum class DemoClearState { IDLE, CLEARING, CLEARED }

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
    private val investors: InvestorRepository,
    private val demo: com.owlex.devmanager.data.local.DemoDao,
) : ViewModel() {
    private val _state = MutableStateFlow(DemoState.IDLE)
    val state: StateFlow<DemoState> = _state

    private val _clearState = MutableStateFlow(DemoClearState.IDLE)
    val clearState: StateFlow<DemoClearState> = _clearState

    /** Deletes only the items the sample data created, found by their sample names. */
    fun clear() {
        if (_clearState.value == DemoClearState.CLEARING) return
        _clearState.value = DemoClearState.CLEARING
        viewModelScope.launch {
            demo.clear(DemoNames.products, DemoNames.suppliers, DemoNames.clients, DemoNames.categories, DemoNames.investors)
            _state.value = DemoState.IDLE
            _clearState.value = DemoClearState.CLEARED
        }
    }

    fun load() {
        if (_state.value == DemoState.LOADING) return
        _state.value = DemoState.LOADING
        viewModelScope.launch {
            val loaded = products.barcodeExists("DEMO0001")
            val investorsLoaded = investors.observeAccounts().first().any { it.investor.name == "Partner B" }
            _clearState.value = DemoClearState.IDLE
            _state.value = when {
                !loaded -> { seed(); seedInvestors(); DemoState.DONE }
                // Demo data from an older version: only the investor part is missing.
                !investorsLoaded -> { seedInvestors(); DemoState.DONE }
                else -> DemoState.ALREADY
            }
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

        val partner = investors.add("Partner A", "+212600000010")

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

    /** More investors, products tied to them (with sales, so profit shares exist) and a couple of payouts. */
    private suspend fun seedInvestors() {
        val b = investors.add("Partner B", "+212600000011")
        val c = investors.add("Partner C", "+212600000012")
        investors.add("Partner D (no products)", null)
        val existing = products.observeAll().first()
        suspend fun link(name: String, investor: Long, rate: Double) {
            existing.firstOrNull { it.name == name }?.let { products.update(it.copy(investorId = investor, investorRatePercent = rate)) }
        }
        link("Cola 1L", b, 15.0)
        link("Potato Chips", b, 12.5)
        link("Mineral Water 1.5L", c, 25.0)
        link("White Cheese", c, 30.0)
        val energy = products.add(Product(name = "Energy Drink", costCents = 1200, priceCents = 1900, barcode = "DEMO0010", quantity = 40.0, lowStockAlert = 10.0, investorId = b, investorRatePercent = 30.0))
        products.add(Product(name = "Notebook Pack", costCents = 1500, priceCents = 2500, barcode = "DEMO0011", quantity = 60.0, lowStockAlert = 12.0, investorId = c, investorRatePercent = 40.0))
        sales.sell(listOf(SaleLine(energy, "Energy Drink", 5.0, 1900, 1200)), 9500, 9500, null)
        // The shop pays suppliers for investor stock first: the cost becomes the investor's debt, later repaid.
        val suppliersByName = catalog.observeSuppliers().first().associateBy { it.name }
        val byName = products.observeAll().first().associateBy { it.name }
        suppliersByName["Beverage Hub"]?.let { bev ->
            val cola = byName["Cola 1L"]
            purchases.buy(
                bev.id,
                listOfNotNull(cola?.let { PurchaseLine(it.id, it.name, 12.0, 700) }, PurchaseLine(energy, "Energy Drink", 20.0, 1200)),
                8400 + 24000, 20000,
            )
        }
        suppliersByName["Al Noor Wholesale"]?.let { alpha ->
            byName["Olive Oil"]?.let { purchases.buy(alpha.id, listOf(PurchaseLine(it.id, it.name, 10.0, 3500)), 35000, 35000) }
        }
        val accounts = investors.observeAccounts().first()
        accounts.firstOrNull { it.investor.name == "Partner A" }?.let { investors.repay(it.investor.id, 5000) }
        investors.repay(b, 10000)
        // Write-offs: investor stock is the investor's loss, the shop's own stock is the shop's.
        products.writeOff(energy, 3.0, WriteOffReason.DAMAGED)
        byName["Yogurt Cup"]?.let { products.writeOff(it.id, 4.0, WriteOffReason.EXPIRED) }
        accounts.firstOrNull { it.investor.name == "Partner A" }?.let { investors.pay(it.investor.id, 1000) }
        investors.pay(b, 500)
    }
}

/** Names the sample data uses; the loader creates them and the cleaner finds them again. */
private object DemoNames {
    val products = listOf(
        "Cola 1L", "Mineral Water 1.5L", "Orange Juice", "Potato Chips", "Chocolate Biscuits", "Fresh Milk 1L",
        "Yogurt Cup", "White Cheese", "Tomatoes", "Olive Oil", "Dish Soap", "Bleach 2L",
        "Loose Candy (no barcode, no category)", "Energy Drink", "Notebook Pack",
    )
    val suppliers = listOf("Al Noor Wholesale", "Fresh Farms", "CleanCo Supplies", "Beverage Hub", "Empty Supplier (no products)")
    val clients = listOf("Sara Benali", "Youssef Amrani", "Layla Haddad", "New Client (no activity)")
    val categories = listOf("Drinks", "Snacks", "Dairy", "Produce", "Cleaning")
    val investors = listOf("Partner A", "Partner B", "Partner C", "Partner D (no products)")
}
