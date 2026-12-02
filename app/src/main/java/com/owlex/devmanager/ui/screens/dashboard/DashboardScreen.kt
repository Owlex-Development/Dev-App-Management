package com.owlex.devmanager.ui.screens.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.RangeChips
import com.owlex.devmanager.ui.components.Reveal
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.InteractiveLineChart
import com.owlex.devmanager.ui.components.StatCard
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatDayTime
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import java.util.Locale

@Composable
fun DashboardScreen(
    onOpenInventory: () -> Unit,
    onOpenClients: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenInvestors: () -> Unit,
    onOpenPos: () -> Unit,
    modifier: Modifier = Modifier,
    vm: DashboardViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsState()
    val sp = AppTheme.spacing
    val inset = LocalBottomBarInset.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    var detail by rememberSaveable { mutableStateOf<KpiKind?>(null) }
    detail?.let { KpiDetailSheet(it, state, onDismiss = { detail = null }) }

    LazyColumn(
        modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.xl),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        item {
            Reveal(entered, 0) {
                QuickActions(onNewSale = onOpenPos, onAddProduct = onOpenInventory, onPurchase = onOpenSuppliers)
            }
        }
        item {
            Reveal(entered, 70) {
                RangeChips(
                    options = listOf(
                        stringResource(R.string.dash_period_today), stringResource(R.string.dash_period_week),
                        stringResource(R.string.dash_period_month), stringResource(R.string.dash_period_year),
                    ),
                    selected = state.period.ordinal,
                    onSelect = { vm.setPeriod(DashboardPeriod.entries[it]) },
                )
            }
        }
        item { Reveal(entered, 140) { KpiGrid(state) { detail = it } } }
        item { Reveal(entered, 210) { SalesChartCard(state) } }
        item {
            Reveal(entered, 280) {
                AttentionCard(state, onOpenInventory, onOpenClients, onOpenSuppliers, onOpenInvestors)
            }
        }
        item { Reveal(entered, 350) { FinanceCard(state, onOpenClients, onOpenSuppliers, onOpenInvestors) } }
        item { Reveal(entered, 420) { StockValueCard(state, onOpenInventory) } }
        item { Reveal(entered, 490) { PaymentsCard(state, onOpenClients) } }
        item { Reveal(entered, 560) { RecentSalesCard(state, onOpenPos) } }
        item { Reveal(entered, 630) { TopProductsCard(state, onOpenInventory) } }
    }
}

@Composable
private fun QuickActions(onNewSale: () -> Unit, onAddProduct: () -> Unit, onPurchase: () -> Unit) {
    val sp = AppTheme.spacing
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
        QuickTile(R.drawable.ix_linear_shopping_cart, stringResource(R.string.dash_quick_sale), onNewSale, Modifier.weight(1f))
        QuickTile(R.drawable.ix_linear_add, stringResource(R.string.dash_quick_product), onAddProduct, Modifier.weight(1f))
        QuickTile(R.drawable.ix_linear_truck, stringResource(R.string.dash_quick_purchase), onPurchase, Modifier.weight(1f))
    }
}

@Composable
private fun QuickTile(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    AppCard(
        modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
    ) {
        Icon(painterResource(icon), null, tint = p.accent, modifier = Modifier.size(IconSize.lg).align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(sp.xs))
        Text(
            label, style = MaterialTheme.typography.labelLarge, maxLines = 1,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun KpiGrid(state: DashboardUiState, onOpen: (KpiKind) -> Unit) {
    val sp = AppTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            Kpi(R.string.dash_revenue, formatMoney(state.revenueCents), state.revenueChange, R.drawable.ix_linear_trend_up, Modifier.weight(1f)) { onOpen(KpiKind.REVENUE) }
            Kpi(R.string.dash_profit, formatMoney(state.profitCents), state.profitChange, R.drawable.ix_linear_chart_2, Modifier.weight(1f)) { onOpen(KpiKind.PROFIT) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            Kpi(R.string.dash_sales, state.salesCount.toString(), state.salesChange, R.drawable.ix_linear_receipt_2, Modifier.weight(1f)) { onOpen(KpiKind.SALES) }
            Kpi(R.string.dash_basket, formatMoney(state.avgBasketCents), state.basketChange, R.drawable.ix_linear_shopping_cart, Modifier.weight(1f)) { onOpen(KpiKind.BASKET) }
        }
    }
}

@Composable
private fun Kpi(titleRes: Int, value: String, change: Double?, @DrawableRes icon: Int, modifier: Modifier, onClick: () -> Unit) {
    StatCard(
        title = stringResource(titleRes), value = value,
        modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        delta = change?.let { String.format(Locale.US, "%.0f%%", kotlin.math.abs(it)) },
        positive = (change ?: 0.0) >= 0, icon = icon,
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = AppTheme.spacing.sm))
}

@Composable
private fun SalesChartCard(state: DashboardUiState) {
    val p = AppTheme.palette
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_chart_title))
        if (state.series.any { it > 0f }) {
            InteractiveLineChart(
                values = state.series, labels = state.labels, lineColor = p.accent,
                modifier = Modifier.fillMaxWidth().height(190.dp),
                format = { formatMoney(Math.round(it * 100.0)) },
            )
        } else {
            Text(stringResource(R.string.dash_top_empty), color = p.muted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AttentionCard(
    state: DashboardUiState,
    onInventory: () -> Unit, onClients: () -> Unit, onSuppliers: () -> Unit, onInvestors: () -> Unit,
) {
    val p = AppTheme.palette
    val danger = MaterialTheme.colorScheme.error
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_attention))
        var shown = 0
        fun mark(show: Boolean) = show.also { if (it) shown++ }
        if (mark(state.outOfStock > 0)) InfoRow(R.drawable.ix_linear_box_remove, stringResource(R.string.dash_out_of_stock, state.outOfStock), null, danger, onInventory)
        if (mark(state.lowStock > 0)) InfoRow(R.drawable.ix_linear_box, stringResource(R.string.dash_low_stock, state.lowStock), null, p.ink, onInventory)
        if (mark(state.expired > 0)) InfoRow(R.drawable.ix_linear_danger, stringResource(R.string.dash_expired, state.expired), null, danger, onInventory)
        if (mark(state.expiring > 0)) InfoRow(R.drawable.ix_linear_calendar_1, stringResource(R.string.dash_expiring, state.expiring), null, p.ink, onInventory)
        if (mark(state.clientDebtCents > 0)) InfoRow(R.drawable.ix_linear_profile_2user, stringResource(R.string.dash_attn_clients, state.clientDebtors), formatMoney(state.clientDebtCents), p.ink, onClients)
        if (mark(state.supplierDebtCents > 0)) InfoRow(R.drawable.ix_linear_truck, stringResource(R.string.dash_attn_suppliers, state.supplierCreditors), formatMoney(state.supplierDebtCents), p.ink, onSuppliers)
        if (mark(state.investorDueCents > 0)) InfoRow(R.drawable.ix_linear_trend_up, stringResource(R.string.dash_attn_investors, state.investorsOwed), formatMoney(state.investorDueCents), p.ink, onInvestors)
        if (shown == 0) InfoRow(R.drawable.ix_linear_tick_circle, stringResource(R.string.dash_all_good), null, AppTheme.extra.success, null)
    }
}

@Composable
private fun FinanceCard(state: DashboardUiState, onClients: () -> Unit, onSuppliers: () -> Unit, onInvestors: () -> Unit) {
    val p = AppTheme.palette
    val net = state.netPositionCents
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_finance))
        AmountRow(stringResource(R.string.dash_fin_receivable), formatMoney(state.clientDebtCents), onClick = onClients)
        AmountRow(stringResource(R.string.dash_fin_investor_debt), formatMoney(state.investorDebtCents), onClick = onInvestors)
        AmountRow(stringResource(R.string.dash_fin_payable), formatMoney(state.supplierDebtCents), onClick = onSuppliers)
        AmountRow(stringResource(R.string.dash_fin_investor_due), formatMoney(state.investorDueCents), onClick = onInvestors)
        Box(Modifier.padding(vertical = AppTheme.spacing.xs).fillMaxWidth().height(1.dp).background(p.panelBorder))
        AmountRow(
            stringResource(R.string.dash_fin_net), formatMoney(net),
            bold = true, tone = if (net >= 0) AppTheme.extra.success else MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun StockValueCard(state: DashboardUiState, onInventory: () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_stock))
        AmountRow(stringResource(R.string.dash_stock_cost), formatMoney(state.stockCostCents), onClick = onInventory)
        AmountRow(stringResource(R.string.dash_stock_retail), formatMoney(state.stockRetailCents), onClick = onInventory)
        AmountRow(stringResource(R.string.dash_stock_profit), formatMoney(state.stockRetailCents - state.stockCostCents), bold = true, onClick = onInventory)
        AmountRow(stringResource(R.string.dash_stock_investor), formatMoney(state.investorStockCents), onClick = onInventory)
        AmountRow(stringResource(R.string.dash_stock_loss), formatMoney(state.shopLossCents), tone = if (state.shopLossCents > 0) MaterialTheme.colorScheme.error else null)
    }
}

@Composable
private fun TopProductsCard(state: DashboardUiState, onInventory: () -> Unit) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_top))
        if (state.topProducts.isEmpty()) {
            Text(stringResource(R.string.dash_top_empty), color = p.muted, style = MaterialTheme.typography.bodyMedium)
        }
        val max = state.topProducts.maxOfOrNull { it.revenueCents }?.coerceAtLeast(1) ?: 1
        state.topProducts.forEachIndexed { i, row ->
            if (i > 0) Spacer(Modifier.height(sp.sm))
            Row(
                Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onInventory),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(row.productName, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                    Text(stringResource(R.string.dash_sold, formatQuantity(row.quantity)), style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                Text(formatMoney(row.revenueCents), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(sp.xs))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(p.pill)) {
                Box(Modifier.fillMaxWidth(row.revenueCents.toFloat() / max).fillMaxHeight().clip(CircleShape).background(p.accent))
            }
        }
    }
}

@Composable
private fun AmountRow(label: String, value: String, bold: Boolean = false, tone: Color? = null, onClick: (() -> Unit)? = null) {
    val p = AppTheme.palette
    Row(
        Modifier.fillMaxWidth().heightIn(min = 36.dp)
            .then(if (onClick != null) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = p.muted, style = MaterialTheme.typography.bodyMedium)
        Text(
            value, color = tone ?: p.ink, style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else null,
        )
    }
}

@Composable
private fun InfoRow(@DrawableRes icon: Int, text: String, value: String?, tone: Color, onClick: (() -> Unit)?) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp)
            .then(if (onClick != null) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        Icon(painterResource(icon), null, tint = tone, modifier = Modifier.size(IconSize.md))
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        if (value != null) Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        if (onClick != null) {
            Icon(
                painterResource(R.drawable.ix_linear_arrow_right), null, tint = p.muted,
                modifier = Modifier.size(IconSize.xs).graphicsLayer { scaleX = if (rtl) -1f else 1f },
            )
        }
    }
}

enum class KpiKind { REVENUE, PROFIT, SALES, BASKET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KpiDetailSheet(kind: KpiKind, state: DashboardUiState, onDismiss: () -> Unit) {
    val p = AppTheme.palette
    val title = when (kind) {
        KpiKind.REVENUE -> R.string.dash_revenue
        KpiKind.PROFIT -> R.string.dash_profit
        KpiKind.SALES -> R.string.dash_sales
        KpiKind.BASKET -> R.string.dash_basket
    }
    val isCount = kind == KpiKind.SALES
    fun fmt(cents: Long) = if (isCount) cents.toString() else formatMoney(cents)
    val (current, previous, change) = when (kind) {
        KpiKind.REVENUE -> Triple(state.revenueCents, state.prevRevenueCents, state.revenueChange)
        KpiKind.PROFIT -> Triple(state.profitCents, state.prevProfitCents, state.profitChange)
        KpiKind.SALES -> Triple(state.salesCount.toLong(), state.prevSalesCount.toLong(), state.salesChange)
        KpiKind.BASKET -> Triple(state.avgBasketCents, state.prevAvgBasketCents, state.basketChange)
    }
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(title)) {
        AmountRow(stringResource(R.string.dash_detail_current), fmt(current), bold = true)
        AmountRow(stringResource(R.string.dash_detail_previous), fmt(previous))
        AmountRow(
            stringResource(R.string.dash_detail_change),
            change?.let { String.format(Locale.US, "%+.1f%%", it) } ?: "-",
            tone = when {
                change == null -> null
                change >= 0 -> AppTheme.extra.success
                else -> MaterialTheme.colorScheme.error
            },
        )
        when (kind) {
            KpiKind.REVENUE -> {
                AmountRow(stringResource(R.string.dash_detail_per_day), formatMoney(state.avgPerDayCents))
                AmountRow(stringResource(R.string.dash_collected), formatMoney(state.paidCents))
                AmountRow(stringResource(R.string.dash_credit), formatMoney(state.creditCents))
            }
            KpiKind.PROFIT -> {
                AmountRow(stringResource(R.string.dash_detail_margin), String.format(Locale.US, "%.1f%%", state.marginPercent))
                AmountRow(stringResource(R.string.dash_detail_per_day), formatMoney(state.profitCents / state.period.days))
            }
            KpiKind.SALES -> {
                AmountRow(stringResource(R.string.dash_detail_per_day), String.format(Locale.US, "%.1f", state.salesCount.toDouble() / state.period.days))
            }
            KpiKind.BASKET -> {
                AmountRow(stringResource(R.string.dash_revenue), formatMoney(state.revenueCents))
                AmountRow(stringResource(R.string.dash_sales), state.salesCount.toString())
            }
        }
        val best = state.bestDayIndex
        if (best >= 0 && kind != KpiKind.BASKET) {
            AmountRow(
                stringResource(R.string.dash_detail_best_day, state.labels.getOrElse(best) { "" }),
                formatMoney(state.bestDayCents),
            )
        }
        Spacer(Modifier.height(AppTheme.spacing.lg))
    }
}

@Composable
private fun PaymentsCard(state: DashboardUiState, onClients: () -> Unit) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_payments))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(p.pill)) {
            Box(Modifier.fillMaxWidth(state.collectedPercent).fillMaxHeight().clip(CircleShape).background(AppTheme.extra.success))
        }
        Spacer(Modifier.height(sp.sm))
        AmountRow(stringResource(R.string.dash_collected), formatMoney(state.paidCents), tone = AppTheme.extra.success)
        AmountRow(
            stringResource(R.string.dash_credit), formatMoney(state.creditCents),
            tone = if (state.creditCents > 0) MaterialTheme.colorScheme.error else null, onClick = onClients,
        )
    }
}

@Composable
private fun RecentSalesCard(state: DashboardUiState, onOpenPos: () -> Unit) {
    val p = AppTheme.palette
    AppCard(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.dash_recent))
        if (state.recentSales.isEmpty()) {
            Text(stringResource(R.string.dash_recent_empty), color = p.muted, style = MaterialTheme.typography.bodyMedium)
        }
        state.recentSales.forEach { sale ->
            val unpaid = (sale.totalCents - sale.paidCents).coerceAtLeast(0)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onOpenPos),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(formatDayTime(sale.createdAt), style = MaterialTheme.typography.bodyMedium)
                    if (unpaid > 0) {
                        Text(
                            stringResource(R.string.dash_unpaid, formatMoney(unpaid)),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Text(formatMoney(sale.totalCents), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
