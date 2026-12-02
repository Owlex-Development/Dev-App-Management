package com.owlex.devmanager.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.data.local.SaleDao
import com.owlex.devmanager.data.local.SaleTotals
import com.owlex.devmanager.data.local.TopProductRow
import com.owlex.devmanager.data.local.WriteOffDao
import com.owlex.devmanager.domain.model.ExpiryStatus
import com.owlex.devmanager.domain.repository.ClientRepository
import com.owlex.devmanager.domain.repository.InvestorRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.repository.PurchaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/** Length of the period every number on the dashboard refers to. */
enum class DashboardPeriod(val days: Int) { TODAY(1), WEEK(7), MONTH(30), YEAR(365) }

data class DashboardUiState(
    val period: DashboardPeriod = DashboardPeriod.WEEK,
    val revenueCents: Long = 0,
    val profitCents: Long = 0,
    val salesCount: Int = 0,
    val prevRevenueCents: Long = 0,
    val prevProfitCents: Long = 0,
    val prevSalesCount: Int = 0,
    /** Revenue per day, oldest first; at least a week long so the chart always has a shape. */
    val series: List<Float> = emptyList(),
    val topProducts: List<TopProductRow> = emptyList(),
    val outOfStock: Int = 0,
    val lowStock: Int = 0,
    val expiring: Int = 0,
    val expired: Int = 0,
    val clientDebtCents: Long = 0,
    val clientDebtors: Int = 0,
    val supplierDebtCents: Long = 0,
    val supplierCreditors: Int = 0,
    val investorDueCents: Long = 0,
    val investorsOwed: Int = 0,
    val investorDebtCents: Long = 0,
    val stockCostCents: Long = 0,
    val stockRetailCents: Long = 0,
    val investorStockCents: Long = 0,
    val shopLossCents: Long = 0,
) {
    val avgBasketCents: Long get() = if (salesCount > 0) revenueCents / salesCount else 0
    val prevAvgBasketCents: Long get() = if (prevSalesCount > 0) prevRevenueCents / prevSalesCount else 0

    /** What is owed to the shop minus what the shop owes. */
    val netPositionCents: Long
        get() = clientDebtCents + investorDebtCents - supplierDebtCents - investorDueCents

    val attentionCount: Int get() = outOfStock + lowStock + expiring + expired

    val revenueChange: Double? get() = changePercent(revenueCents, prevRevenueCents)
    val profitChange: Double? get() = changePercent(profitCents, prevProfitCents)
    val salesChange: Double? get() = changePercent(salesCount.toLong(), prevSalesCount.toLong())
    val basketChange: Double? get() = changePercent(avgBasketCents, prevAvgBasketCents)
}

/** Change from [previous] to [current] in percent; null when there is nothing to compare with. */
fun changePercent(current: Long, previous: Long): Double? =
    if (previous <= 0) null else (current - previous) * 100.0 / previous

private data class SalesPart(
    val totals: SaleTotals,
    val prev: SaleTotals,
    val series: List<Float>,
    val top: List<TopProductRow>,
)

private data class StorePart(
    val outOfStock: Int, val lowStock: Int, val expiring: Int, val expired: Int,
    val stockCost: Long, val stockRetail: Long, val investorStock: Long,
    val clientDebt: Long, val clientDebtors: Int,
    val supplierDebt: Long, val supplierCreditors: Int,
    val investorDue: Long, val investorsOwed: Int, val investorDebt: Long,
    val shopLoss: Long,
)

private const val DAY_MS = 86_400_000L
private const val MIN_CHART_DAYS = 7

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sales: SaleDao,
    writeOffs: WriteOffDao,
    products: ProductRepository,
    purchases: PurchaseRepository,
    clients: ClientRepository,
    investors: InvestorRepository,
) : ViewModel() {

    private val period = MutableStateFlow(DashboardPeriod.WEEK)

    fun setPeriod(value: DashboardPeriod) { period.value = value }

    private val salesPart = period.flatMapLatest { p ->
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = today.minusDays(p.days - 1L).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        val length = end - start + 1
        val chartDays = maxOf(p.days, MIN_CHART_DAYS)
        val chartStart = today.minusDays(chartDays - 1L).atStartOfDay(zone).toInstant().toEpochMilli()
        val offset = zone.rules.getOffset(java.time.Instant.now()).totalSeconds * 1000L
        val firstDay = (chartStart + offset) / DAY_MS
        combine(
            sales.observeTotals(start, end),
            sales.observeTotals(start - length, start - 1),
            sales.observeDailyRevenue(chartStart, end, offset),
            sales.observeTopProducts(start, end, 5),
        ) { totals, prev, daily, top ->
            val byDay = daily.associate { it.day to it.revenueCents }
            SalesPart(totals, prev, List(chartDays) { i -> (byDay[firstDay + i] ?: 0L) / 100f }, top)
        }
    }

    private val storePart = combine(
        products.observeAll(), purchases.observeAccounts(), clients.observeAccounts(),
        investors.observeAccounts(), writeOffs.observeShopLossCents(),
    ) { all, suppliers, clientAccounts, investorAccounts, shopLoss ->
        StorePart(
            outOfStock = all.count { it.quantity <= 0 && it.lowStockAlert > 0 },
            lowStock = all.count { it.isLowStock && it.quantity > 0 },
            expiring = all.count { it.expiryStatus() == ExpiryStatus.SOON },
            expired = all.count { it.expiryStatus() == ExpiryStatus.EXPIRED },
            stockCost = all.sumOf { Math.round(it.quantity * it.costCents) },
            stockRetail = all.sumOf { Math.round(it.quantity * it.priceCents) },
            investorStock = all.filter { it.investorId != null }.sumOf { Math.round(it.quantity * it.costCents) },
            clientDebt = clientAccounts.sumOf { it.debtCents },
            clientDebtors = clientAccounts.count { it.debtCents > 0 },
            supplierDebt = suppliers.sumOf { it.debtCents },
            supplierCreditors = suppliers.count { it.debtCents > 0 },
            investorDue = investorAccounts.sumOf { it.owedToInvestorCents.coerceAtLeast(0) },
            investorsOwed = investorAccounts.count { it.owedToInvestorCents > 0 },
            investorDebt = investorAccounts.sumOf { it.owesShopCents.coerceAtLeast(0) },
            shopLoss = Math.round(shopLoss),
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(period, salesPart, storePart) { p, s, st ->
        DashboardUiState(
            period = p,
            revenueCents = s.totals.revenueCents, profitCents = s.totals.profitCents, salesCount = s.totals.salesCount,
            prevRevenueCents = s.prev.revenueCents, prevProfitCents = s.prev.profitCents, prevSalesCount = s.prev.salesCount,
            series = s.series, topProducts = s.top,
            outOfStock = st.outOfStock, lowStock = st.lowStock, expiring = st.expiring, expired = st.expired,
            clientDebtCents = st.clientDebt, clientDebtors = st.clientDebtors,
            supplierDebtCents = st.supplierDebt, supplierCreditors = st.supplierCreditors,
            investorDueCents = st.investorDue, investorsOwed = st.investorsOwed, investorDebtCents = st.investorDebt,
            stockCostCents = st.stockCost, stockRetailCents = st.stockRetail, investorStockCents = st.investorStock,
            shopLossCents = st.shopLoss,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
