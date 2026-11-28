package com.owlex.devmanager.ui.screens.investors

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorPaymentRecord
import com.owlex.devmanager.ui.components.AddFab
import com.owlex.devmanager.ui.components.AppAccordion
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppTabs
import com.owlex.devmanager.ui.components.AvatarIcon
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.Reveal
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.components.marquee
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import com.owlex.devmanager.ui.screens.suppliers.CardAction
import com.owlex.devmanager.ui.screens.suppliers.ContactSheet
import com.owlex.devmanager.ui.screens.suppliers.GreenButton
import com.owlex.devmanager.ui.screens.suppliers.TotalRow
import com.owlex.devmanager.ui.screens.suppliers.dial
import com.owlex.devmanager.ui.screens.suppliers.openWhatsAppChat
import com.owlex.devmanager.ui.theme.AppTheme

/** The people who fund products: their list and contacts (tab 0) and the money tracked for each one (tab 1). */
@Composable
fun InvestorsScreen(query: String, modifier: Modifier = Modifier, vm: InvestorsViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(query) { vm.setQuery(query) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Investor?>(null) }
    var deleting by remember { mutableStateOf<Investor?>(null) }
    val inset = LocalBottomBarInset.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(modifier.fillMaxSize()) {
        Reveal(entered, 0) {
            AppTabs(
                titles = listOf(stringResource(R.string.tab_investors), stringResource(R.string.tab_investments)),
                selected = tab,
                onSelect = { tab = it },
            )
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) {
            Box(Modifier.fillMaxSize()) {
                if (!state.hasInvestors) {
                    EmptyState(
                        icon = R.drawable.ix_linear_trend_up,
                        title = stringResource(R.string.invr_empty_title),
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(R.string.invr_empty_message),
                        actionText = stringResource(R.string.sup_save),
                        onAction = { showAdd = true },
                    )
                } else if (tab == 0) {
                    InvestorsList(state.accounts, inset, onEdit = { editing = it }, onDelete = { deleting = it })
                } else {
                    Investments(state.accounts, vm, inset)
                }
                if (tab == 0) {
                    AddFab(
                        onClick = { showAdd = true },
                        description = stringResource(R.string.a11y_add_investor),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = inset + 16.dp),
                    )
                }
            }
        }
    }
    if (showAdd || editing != null) {
        val target = editing
        ContactSheet(
            title = stringResource(if (target == null) R.string.invr_add_title else R.string.invr_edit_title),
            nameLabel = stringResource(R.string.invr_name),
            saveText = stringResource(if (target == null) R.string.sup_save else R.string.sup_save_changes),
            initialName = target?.name.orEmpty(), initialPhone = target?.phone.orEmpty(),
            onDismiss = { showAdd = false; editing = null },
            onSave = { name, phone ->
                if (target != null) vm.update(target.id, name, phone) else vm.add(name, phone)
                showAdd = false
                editing = null
            },
        )
    }
    deleting?.let { investor ->
        AppDialog(
            title = stringResource(R.string.invr_delete_title),
            onDismissRequest = { deleting = null },
            confirmText = stringResource(R.string.sup_delete),
            onConfirm = { vm.delete(investor.id); deleting = null },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.invr_delete_message, investor.name)) }
    }
}

@Composable
private fun InvestorsList(
    accounts: List<InvestorAccount>, inset: androidx.compose.ui.unit.Dp,
    onEdit: (Investor) -> Unit, onDelete: (Investor) -> Unit,
) {
    val sp = AppTheme.spacing
    val context = LocalContext.current
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + 88.dp),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(accounts, key = { it.investor.id }) { acc ->
            val investor = acc.investor
            AppCard(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { expandedId = if (expandedId == investor.id) null else investor.id },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarIcon(R.drawable.ix_bold_trend_up)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            investor.name, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.ink,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            investor.phone ?: stringResource(R.string.sup_no_phone),
                            style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            stringResource(R.string.invr_products_count, acc.products.size),
                            style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (investor.phone != null) {
                        GreenButton(R.drawable.ix_linear_message, stringResource(R.string.a11y_whatsapp)) {
                            openWhatsAppChat(context, investor.phone)
                        }
                        Spacer(Modifier.width(8.dp))
                        GreenButton(R.drawable.ix_linear_call, stringResource(R.string.a11y_call)) { dial(context, investor.phone) }
                    }
                }
                AnimatedVisibility(visible = expandedId == investor.id) {
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardAction(R.drawable.ix_linear_edit_2, stringResource(R.string.sup_edit), AppTheme.palette.ink, Modifier.weight(1f)) {
                            onEdit(investor)
                        }
                        CardAction(R.drawable.ix_linear_trash, stringResource(R.string.sup_delete), MaterialTheme.colorScheme.error, Modifier.weight(1f)) {
                            onDelete(investor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Investments(accounts: List<InvestorAccount>, vm: InvestorsViewModel, inset: androidx.compose.ui.unit.Dp) {
    val sp = AppTheme.spacing
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var paying by remember { mutableStateOf<InvestorAccount?>(null) }
    var history by remember { mutableStateOf<InvestorAccount?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(accounts, key = { it.investor.id }) { acc ->
            val id = acc.investor.id
            AppAccordion(
                title = acc.investor.name,
                leadingIcon = R.drawable.ix_bold_trend_up,
                expanded = expandedId == id,
                onToggle = { expandedId = if (expandedId == id) null else id },
                badge = when {
                    // The shop owes the investor: red. The investor was paid ahead: green.
                    acc.balanceCents > 0 -> {
                        { StatusChip(stringResource(R.string.invr_balance_badge, formatMoney(acc.balanceCents)), StatusType.Error) }
                    }
                    acc.balanceCents < 0 -> {
                        { StatusChip(stringResource(R.string.invr_advance_badge, formatMoney(-acc.balanceCents)), StatusType.Success) }
                    }
                    else -> null
                },
            ) {
                TotalRow(stringResource(R.string.invr_stock), formatMoney(acc.stockValueCents), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.invr_profit), formatMoney(acc.profitCents), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.invr_paid), formatMoney(acc.paidCents), AppTheme.palette.ink)
                if (acc.balanceCents < 0) {
                    TotalRow(stringResource(R.string.invr_advance), formatMoney(-acc.balanceCents), AppTheme.extra.success)
                } else {
                    TotalRow(
                        stringResource(R.string.invr_balance), formatMoney(acc.balanceCents),
                        if (acc.balanceCents > 0) MaterialTheme.colorScheme.error else AppTheme.palette.ink,
                    )
                }
                Spacer(Modifier.height(sp.sm))
                Text(
                    stringResource(R.string.invr_linked_products), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = AppTheme.palette.ink,
                )
                if (acc.products.isEmpty()) {
                    Text(stringResource(R.string.invr_no_products), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
                }
                acc.products.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.bodyLarge, color = AppTheme.palette.ink, maxLines = 1)
                            Text(
                                stringResource(
                                    R.string.invr_product_line, formatQuantity(p.ratePercent),
                                    formatMoney(p.stockValueCents), formatQuantity(p.soldQuantity),
                                ),
                                style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(formatMoney(p.profitCents), style = MaterialTheme.typography.titleMedium, color = AppTheme.extra.success)
                    }
                }
                Spacer(Modifier.height(sp.sm))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AppButton(stringResource(R.string.invr_pay), onClick = { paying = acc }, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    FieldIconButton(R.drawable.ix_linear_receipt_text, stringResource(R.string.a11y_invr_history)) { history = acc }
                }
            }
        }
    }
    history?.let { acc -> PaymentsSheet(acc, vm, onDismiss = { history = null }) }
    paying?.let { acc ->
        var amount by remember { mutableStateOf(if (acc.balanceCents > 0) plainMoney(acc.balanceCents) else "") }
        val cents = parseCents(amount)
        AppDialog(
            title = stringResource(R.string.invr_pay_title),
            onDismissRequest = { paying = null },
            confirmText = stringResource(R.string.invr_pay),
            onConfirm = {
                if (cents != null) vm.pay(acc.investor.id, cents)
                paying = null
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentsSheet(account: InvestorAccount, vm: InvestorsViewModel, onDismiss: () -> Unit) {
    var entries by remember { mutableStateOf<List<InvestorPaymentRecord>?>(null) }
    LaunchedEffect(account.investor.id, account.paidCents) { entries = vm.payments(account.investor.id) }
    val muted = AppTheme.palette.muted
    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.invr_history_title, account.investor.name),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        scrollable = true,
    ) {
        val list = entries
        when {
            list == null -> Text(stringResource(R.string.notes_loading), color = muted)
            list.isEmpty() -> Text(stringResource(R.string.stmt_none), color = muted)
            else -> list.forEach { r ->
                AppCard(Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.invr_hist_payment, formatDate(r.dateMillis)),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink,
                    )
                    TotalRow(stringResource(R.string.stmt_amount), formatMoney(r.amountCents), AppTheme.extra.success)
                }
            }
        }
    }
}
