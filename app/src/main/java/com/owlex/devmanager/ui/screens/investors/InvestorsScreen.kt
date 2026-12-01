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
import com.owlex.devmanager.domain.model.InvestorHistoryKind
import com.owlex.devmanager.domain.model.InvestorHistoryRecord
import com.owlex.devmanager.ui.components.AddFab
import com.owlex.devmanager.ui.components.AppAccordion
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppOutlinedButton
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
fun InvestorsScreen(
    query: String,
    tab: Int,
    onTab: (Int) -> Unit,
    onOpenDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    vm: InvestorsViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(query) { vm.setQuery(query) }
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
                onSelect = onTab,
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
                    Investments(state.accounts, inset, onOpenDetail)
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

/** One card per investor with the two balances; tapping opens the investor's own page. */
@Composable
private fun Investments(accounts: List<InvestorAccount>, inset: androidx.compose.ui.unit.Dp, onOpen: (Long) -> Unit) {
    val sp = AppTheme.spacing
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(accounts, key = { it.investor.id }) { acc ->
            AppCard(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onClickLabel = stringResource(R.string.invr_open_details),
                ) { onOpen(acc.investor.id) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarIcon(R.drawable.ix_bold_trend_up)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            acc.investor.name, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.ink,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            stringResource(R.string.invr_products_count, acc.products.size),
                            style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (acc.owedToInvestorCents > 0) {
                        StatusChip(stringResource(R.string.invr_due_badge, formatMoney(acc.owedToInvestorCents)), StatusType.Warning)
                    }
                    if (acc.owesShopCents > 0) {
                        StatusChip(stringResource(R.string.invr_owes_badge, formatMoney(acc.owesShopCents)), StatusType.Error)
                    }
                    if (acc.owedToInvestorCents <= 0 && acc.owesShopCents <= 0) {
                        StatusChip(stringResource(R.string.invr_settled), StatusType.Success)
                    }
                }
            }
        }
    }
}
