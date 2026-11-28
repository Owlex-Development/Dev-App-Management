package com.owlex.devmanager.ui.screens.clients

import com.owlex.devmanager.ui.components.Reveal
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Client
import com.owlex.devmanager.domain.model.ClientAccount
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.font.FontWeight
import com.owlex.devmanager.domain.model.ClientHistoryEntry
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.screens.suppliers.shareFileViaWhatsApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.owlex.devmanager.ui.components.AddFab
import com.owlex.devmanager.ui.components.AppAccordion
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.AppTabs
import com.owlex.devmanager.ui.components.AvatarIcon
import com.owlex.devmanager.ui.components.marquee
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import com.owlex.devmanager.ui.screens.suppliers.CardAction
import com.owlex.devmanager.ui.screens.suppliers.ContactSheet
import com.owlex.devmanager.ui.screens.suppliers.GreenButton
import com.owlex.devmanager.ui.screens.suppliers.TotalRow
import com.owlex.devmanager.ui.screens.suppliers.dial
import com.owlex.devmanager.ui.screens.suppliers.openWhatsAppChat
import com.owlex.devmanager.ui.theme.AppTheme

/** Regular buyers: a list with their phone numbers (tab 0) and what each one owes (tab 1). */
@Composable
fun ClientsScreen(query: String, modifier: Modifier = Modifier, vm: ClientsViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(query) { vm.setQuery(query) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Client?>(null) }
    var deleting by remember { mutableStateOf<Client?>(null) }
    val inset = LocalBottomBarInset.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(modifier.fillMaxSize()) {
        Reveal(entered, 0) {
        AppTabs(
            titles = listOf(stringResource(R.string.tab_clients), stringResource(R.string.tab_accounts)),
            selected = tab,
            onSelect = { tab = it },
        )
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) {
        Box(Modifier.fillMaxSize()) {
            if (!state.hasClients) {
                EmptyState(
                    icon = R.drawable.ix_linear_profile_2user,
                    title = stringResource(R.string.cli_empty_title),
                    modifier = Modifier.fillMaxSize(),
                    message = stringResource(R.string.cli_empty_message),
                    actionText = stringResource(R.string.sup_save),
                    onAction = { showAdd = true },
                )
            } else if (tab == 0) {
                ClientsList(state.accounts.map { it.client }, inset, onEdit = { editing = it }, onDelete = { deleting = it })
            } else {
                ClientAccounts(state.accounts, vm, inset)
            }
            if (tab == 0) {
                AddFab(
                    onClick = { showAdd = true },
                    description = stringResource(R.string.a11y_add_client),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = inset + 16.dp),
                )
            }
        }
        }
    }
    if (showAdd || editing != null) {
        val target = editing
        ContactSheet(
            title = stringResource(if (target == null) R.string.cli_add_title else R.string.cli_edit_title),
            nameLabel = stringResource(R.string.cli_name),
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
    deleting?.let { client ->
        AppDialog(
            title = stringResource(R.string.cli_delete_title),
            onDismissRequest = { deleting = null },
            confirmText = stringResource(R.string.sup_delete),
            onConfirm = { vm.delete(client.id); deleting = null },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.cli_delete_message, client.name)) }
    }
}

@Composable
private fun ClientsList(clients: List<Client>, inset: androidx.compose.ui.unit.Dp, onEdit: (Client) -> Unit, onDelete: (Client) -> Unit) {
    val sp = AppTheme.spacing
    val context = LocalContext.current
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + 88.dp),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(clients, key = { it.id }) { client ->
            AppCard(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { expandedId = if (expandedId == client.id) null else client.id },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarIcon(R.drawable.ix_bold_profile_circle)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            client.name, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.ink,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            client.phone ?: stringResource(R.string.sup_no_phone),
                            style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (client.phone != null) {
                        GreenButton(R.drawable.ix_linear_message, stringResource(R.string.a11y_whatsapp)) {
                            openWhatsAppChat(context, client.phone)
                        }
                        Spacer(Modifier.width(8.dp))
                        GreenButton(R.drawable.ix_linear_call, stringResource(R.string.a11y_call)) { dial(context, client.phone) }
                    }
                }
                // Tapping the card slides the actions open.
                AnimatedVisibility(visible = expandedId == client.id) {
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardAction(R.drawable.ix_linear_edit_2, stringResource(R.string.sup_edit), AppTheme.palette.ink, Modifier.weight(1f)) {
                            onEdit(client)
                        }
                        CardAction(R.drawable.ix_linear_trash, stringResource(R.string.sup_delete), MaterialTheme.colorScheme.error, Modifier.weight(1f)) {
                            onDelete(client)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientAccounts(accounts: List<ClientAccount>, vm: ClientsViewModel, inset: androidx.compose.ui.unit.Dp) {
    val sp = AppTheme.spacing
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Pair of the account and whether the amount is a payment received (true) or a debt added (false).
    var entry by remember { mutableStateOf<Pair<ClientAccount, Boolean>?>(null) }
    var history by remember { mutableStateOf<ClientAccount?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(accounts, key = { it.client.id }) { acc ->
            val id = acc.client.id
            AppAccordion(
                title = acc.client.name,
                leadingIcon = R.drawable.ix_bold_profile_circle,
                expanded = expandedId == id,
                onToggle = { expandedId = if (expandedId == id) null else id },
                badge = when {
                    // The client owes the shop: red. The shop owes the client: green.
                    acc.debtCents > 0 -> {
                        { StatusChip(stringResource(R.string.acc_debt_badge, formatMoney(acc.debtCents)), StatusType.Error) }
                    }
                    acc.creditCents > 0 -> {
                        { StatusChip(stringResource(R.string.cli_credit_badge, formatMoney(acc.creditCents)), StatusType.Success) }
                    }
                    else -> null
                },
            ) {
                TotalRow(stringResource(R.string.cli_total), formatMoney(acc.totalCents), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.acc_paid), formatMoney(acc.paidCents), AppTheme.palette.ink)
                when {
                    acc.creditCents > 0 -> TotalRow(stringResource(R.string.cli_credit), formatMoney(acc.creditCents), AppTheme.extra.success)
                    else -> TotalRow(
                        stringResource(R.string.cli_remaining), formatMoney(acc.debtCents),
                        if (acc.debtCents > 0) MaterialTheme.colorScheme.error else AppTheme.palette.ink,
                    )
                }
                Spacer(Modifier.height(sp.sm))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(stringResource(R.string.cli_receive), onClick = { entry = acc to true }, modifier = Modifier.weight(1f))
                    AppOutlinedButton(stringResource(R.string.cli_add_debt), onClick = { entry = acc to false }, modifier = Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FieldIconButton(R.drawable.ix_linear_receipt_text, stringResource(R.string.a11y_cli_history)) { history = acc }
                    // Shares the statement as a PDF through WhatsApp.
                    FieldIconButton(R.drawable.ix_linear_share, stringResource(R.string.a11y_share_statement)) {
                        scope.launch {
                            val statement = vm.statement(id)
                            val file = withContext(Dispatchers.IO) { ClientStatementPdf.create(context, acc, statement) }
                            shareFileViaWhatsApp(context, file, "application/pdf")
                        }
                    }
                }
            }
        }
    }
    history?.let { acc -> ClientHistorySheet(acc, vm, onDismiss = { history = null }) }
    entry?.let { (acc, receiving) ->
        var amount by remember { mutableStateOf(if (receiving) plainMoney(acc.debtCents) else "") }
        val cents = parseCents(amount)
        AppDialog(
            title = stringResource(if (receiving) R.string.cli_receive_title else R.string.cli_add_debt_title),
            onDismissRequest = { entry = null },
            confirmText = stringResource(if (receiving) R.string.cli_receive else R.string.cli_add_debt),
            onConfirm = {
                if (cents != null) {
                    if (receiving) vm.receivePayment(acc.client.id, cents) else vm.addDebt(acc.client.id, cents)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientHistorySheet(account: ClientAccount, vm: ClientsViewModel, onDismiss: () -> Unit) {
    var entries by remember { mutableStateOf<List<ClientHistoryEntry>?>(null) }
    LaunchedEffect(account.client.id) { entries = vm.history(account.client.id) }
    val muted = AppTheme.palette.muted
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.hist_title, account.client.name),
        sheetState = sheetState,
        scrollable = true,
    ) {
        val list = entries
        when {
            list == null -> Text(stringResource(R.string.notes_loading), color = muted)
            list.isEmpty() -> Text(stringResource(R.string.stmt_none), color = muted)
            else -> list.forEach { entry ->
                AppCard(Modifier.fillMaxWidth()) {
                    when (entry) {
                        is ClientHistoryEntry.Sale -> {
                            val r = entry.record
                            Text(
                                stringResource(R.string.cli_hist_sale, formatDate(r.dateMillis)),
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink,
                            )
                            r.items.forEach {
                                Text(
                                    "${it.name} × ${formatQuantity(it.quantity)} @ ${formatMoney(it.unitPriceCents)}",
                                    style = MaterialTheme.typography.bodyMedium, color = muted,
                                )
                            }
                            TotalRow(stringResource(R.string.stmt_total), formatMoney(r.totalCents), AppTheme.palette.ink)
                            TotalRow(stringResource(R.string.stmt_paid), formatMoney(r.paidCents), AppTheme.palette.ink)
                            if (r.totalCents > r.paidCents) {
                                TotalRow(stringResource(R.string.cli_remaining), formatMoney(r.totalCents - r.paidCents), MaterialTheme.colorScheme.error)
                            }
                        }
                        is ClientHistoryEntry.Entry -> {
                            val payment = entry.record.amountCents > 0
                            Text(
                                stringResource(if (payment) R.string.cli_hist_payment else R.string.cli_hist_debt, formatDate(entry.record.dateMillis)),
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppTheme.palette.ink,
                            )
                            TotalRow(
                                stringResource(R.string.stmt_amount), formatMoney(kotlin.math.abs(entry.record.amountCents)),
                                if (payment) AppTheme.extra.success else MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}
