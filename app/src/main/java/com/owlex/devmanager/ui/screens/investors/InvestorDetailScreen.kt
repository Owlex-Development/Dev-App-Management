package com.owlex.devmanager.ui.screens.investors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorHistoryKind
import com.owlex.devmanager.domain.model.InvestorHistoryRecord
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.AppTabs
import com.owlex.devmanager.ui.components.AvatarIcon
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.Reveal
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import com.owlex.devmanager.ui.screens.suppliers.GreenButton
import com.owlex.devmanager.ui.screens.suppliers.TotalRow
import com.owlex.devmanager.ui.screens.suppliers.dial
import com.owlex.devmanager.ui.screens.suppliers.openWhatsAppChat
import com.owlex.devmanager.ui.theme.AppTheme

/**
 * Everything about one investor on its own page, split into tabs: a summary with the two balances, the products they
 * own, the sales money the shop holds for them, and the purchases the shop paid for them.
 */
@Composable
fun InvestorDetailScreen(investorId: Long, modifier: Modifier = Modifier, vm: InvestorDetailViewModel = hiltViewModel()) {
    val account by remember(investorId) { vm.account(investorId) }.collectAsState(initial = null)
    var tab by rememberSaveable { mutableStateOf(0) }
    var entry by remember { mutableStateOf<Boolean?>(null) } // true = payout to the investor, false = repayment to the shop
    var history by remember { mutableStateOf<List<InvestorHistoryRecord>?>(null) }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val acc = account
    LaunchedEffect(investorId, acc?.payoutCents, acc?.debtCents, acc?.repaidCents) { history = vm.history(investorId) }
    val inset = LocalBottomBarInset.current
    val sp = AppTheme.spacing

    if (acc == null) {
        EmptyState(
            icon = R.drawable.ix_linear_trend_up, title = stringResource(R.string.invr_empty_title),
            modifier = modifier.fillMaxSize(),
        )
        return
    }
    Column(modifier.fillMaxSize()) {
        Reveal(entered, 0) {
            AppTabs(
                titles = listOf(
                    stringResource(R.string.invr_tab_summary), stringResource(R.string.invr_tab_products),
                    stringResource(R.string.invr_tab_sales), stringResource(R.string.invr_tab_purchases),
                ),
                selected = tab,
                onSelect = { tab = it },
            )
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                Modifier.fillMaxSize().fadingEdges(bottom = inset),
                contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 20.dp, bottom = inset + sp.md),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                when (tab) {
                    0 -> summary(acc, onPay = { entry = true }, onRepay = { entry = false })
                    1 -> products(acc)
                    2 -> salesMoney(acc, history.orEmpty(), onPay = { entry = true })
                    else -> purchases(acc, history.orEmpty(), onRepay = { entry = false })
                }
            }
        }
    }
    entry?.let { paying ->
        val suggested = if (paying) acc.owedToInvestorCents else acc.owesShopCents
        var amount by remember { mutableStateOf(if (suggested > 0) plainMoney(suggested) else "") }
        val cents = parseCents(amount)
        AppDialog(
            title = stringResource(if (paying) R.string.invr_pay_title else R.string.invr_repay_title),
            onDismissRequest = { entry = null },
            confirmText = stringResource(if (paying) R.string.invr_pay else R.string.invr_repay),
            onConfirm = {
                if (cents != null) {
                    if (paying) vm.pay(acc.investor.id, cents) else vm.repay(acc.investor.id, cents)
                }
                entry = null
            },
            dismissText = stringResource(R.string.common_cancel),
        ) {
            AppField(
                amount, { amount = it }, stringResource(R.string.acc_pay_amount), isError = amount.isNotEmpty() && cents == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }
    }
}

/** Colour of a balance the shop owes the other side (red) or has settled. */
@Composable
private fun owedColor(cents: Long): Color = if (cents > 0) MaterialTheme.colorScheme.error else AppTheme.palette.ink

private fun LazyListScope.summary(acc: InvestorAccount, onPay: () -> Unit, onRepay: () -> Unit) {
    item(key = "who") {
        val context = LocalContext.current
        AppCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarIcon(R.drawable.ix_bold_trend_up)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(acc.investor.name, style = MaterialTheme.typography.titleLarge, color = AppTheme.palette.ink, maxLines = 1)
                    Text(
                        acc.investor.phone ?: stringResource(R.string.sup_no_phone),
                        style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted, maxLines = 1,
                    )
                }
                acc.investor.phone?.let { phone ->
                    GreenButton(R.drawable.ix_linear_message, stringResource(R.string.a11y_whatsapp)) { openWhatsAppChat(context, phone) }
                    Spacer(Modifier.width(8.dp))
                    GreenButton(R.drawable.ix_linear_call, stringResource(R.string.a11y_call)) { dial(context, phone) }
                }
            }
        }
    }
    item(key = "balances") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BalanceCard(
                stringResource(if (acc.owedToInvestorCents < 0) R.string.invr_advance else R.string.invr_card_due),
                formatMoney(kotlin.math.abs(acc.owedToInvestorCents)),
                if (acc.owedToInvestorCents < 0) AppTheme.extra.success else AppTheme.palette.ink,
                Modifier.weight(1f),
            )
            BalanceCard(stringResource(R.string.invr_card_owes), formatMoney(acc.owesShopCents), owedColor(acc.owesShopCents), Modifier.weight(1f))
        }
    }
    item(key = "overview") {
        AppCard(Modifier.fillMaxWidth()) {
            TotalRow(stringResource(R.string.invr_products_label), acc.products.size.toString(), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_stock), formatMoney(acc.stockValueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_sales), formatMoney(acc.revenueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_commission), formatMoney(acc.commissionCents), AppTheme.extra.success)
            // Written-off stock (damaged, expired, lost) is the investor's loss, never the shop's.
            TotalRow(stringResource(R.string.invr_losses), formatMoney(acc.lossCents), owedColor(acc.lossCents))
        }
    }
    item(key = "actions") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(stringResource(R.string.invr_pay), onClick = onPay, modifier = Modifier.weight(1f))
            AppOutlinedButton(stringResource(R.string.invr_repay), onClick = onRepay, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BalanceCard(label: String, value: String, color: Color, modifier: Modifier) {
    AppCard(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
    }
}

private fun LazyListScope.products(acc: InvestorAccount) {
    if (acc.products.isEmpty()) {
        item(key = "none") {
            Text(stringResource(R.string.invr_no_products), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
        }
        return
    }
    items(acc.products, key = { it.productId }) { p ->
        AppCard(Modifier.fillMaxWidth()) {
            Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink, maxLines = 1)
            TotalRow(stringResource(R.string.invr_in_stock), formatQuantity(p.quantity), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_stock), formatMoney(p.stockValueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_commission_rate), formatQuantity(p.commissionPercent) + "%", AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_sold_qty), formatQuantity(p.soldQuantity), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_sales), formatMoney(p.revenueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_commission), formatMoney(p.commissionCents), AppTheme.extra.success)
            if (p.writtenOffQuantity > 0) {
                TotalRow(stringResource(R.string.invr_written_off), formatQuantity(p.writtenOffQuantity), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.invr_losses), formatMoney(p.lossCents), MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun LazyListScope.salesMoney(acc: InvestorAccount, history: List<InvestorHistoryRecord>, onPay: () -> Unit) {
    item(key = "totals") {
        AppCard(Modifier.fillMaxWidth()) {
            TotalRow(stringResource(R.string.invr_sales), formatMoney(acc.revenueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_commission), formatMoney(acc.commissionCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_due), formatMoney(acc.dueCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_paid), formatMoney(acc.payoutCents), AppTheme.palette.ink)
            if (acc.owedToInvestorCents < 0) {
                TotalRow(stringResource(R.string.invr_advance), formatMoney(-acc.owedToInvestorCents), AppTheme.extra.success)
            } else {
                TotalRow(stringResource(R.string.invr_balance), formatMoney(acc.owedToInvestorCents), owedColor(acc.owedToInvestorCents))
            }
        }
    }
    item(key = "pay") { AppButton(stringResource(R.string.invr_pay), onClick = onPay, modifier = Modifier.fillMaxWidth()) }
    item(key = "title") { SectionTitle(stringResource(R.string.invr_payouts)) }
    val payouts = history.filter { it.kind == InvestorHistoryKind.PAYOUT }
    if (payouts.isEmpty()) item(key = "empty") { Empty() } else items(payouts.size, key = { "p$it" }) { HistoryCard(payouts[it]) }
}

private fun LazyListScope.purchases(acc: InvestorAccount, history: List<InvestorHistoryRecord>, onRepay: () -> Unit) {
    item(key = "totals") {
        AppCard(Modifier.fillMaxWidth()) {
            TotalRow(stringResource(R.string.invr_bought), formatMoney(acc.debtCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_repaid), formatMoney(acc.repaidCents), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.invr_owes_shop), formatMoney(acc.owesShopCents), owedColor(acc.owesShopCents))
        }
    }
    item(key = "repay") { AppButton(stringResource(R.string.invr_repay), onClick = onRepay, modifier = Modifier.fillMaxWidth()) }
    item(key = "title") { SectionTitle(stringResource(R.string.invr_purchase_entries)) }
    val entries = history.filter { it.kind != InvestorHistoryKind.PAYOUT }
    if (entries.isEmpty()) item(key = "empty") { Empty() } else items(entries.size, key = { "e$it" }) { HistoryCard(entries[it]) }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink)
}

@Composable
private fun Empty() {
    Text(stringResource(R.string.stmt_none), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
}

@Composable
private fun HistoryCard(r: InvestorHistoryRecord) {
    AppCard(Modifier.fillMaxWidth()) {
        val label = when (r.kind) {
            InvestorHistoryKind.PAYOUT -> R.string.invr_hist_payment
            InvestorHistoryKind.DEBT -> R.string.invr_hist_debt
            InvestorHistoryKind.REPAYMENT -> R.string.invr_hist_repay
        }
        Text(
            stringResource(label, formatDate(r.dateMillis)),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink,
        )
        r.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted) }
        TotalRow(
            stringResource(R.string.stmt_amount), formatMoney(r.amountCents),
            if (r.kind == InvestorHistoryKind.DEBT) MaterialTheme.colorScheme.error else AppTheme.extra.success,
        )
    }
}
