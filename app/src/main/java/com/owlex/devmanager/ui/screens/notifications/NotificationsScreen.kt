package com.owlex.devmanager.ui.screens.notifications

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import com.owlex.devmanager.ui.components.Reveal
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.owlex.devmanager.ui.components.AppTabs
import com.owlex.devmanager.ui.components.marquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.screens.inventory.unitShortRes
import com.owlex.devmanager.ui.theme.AppTheme

@Composable
fun NotificationsScreen(
    all: List<AppNotification>,
    onOpen: (AppNotification) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val items = all.filter { (it.kind in ImportantKinds) == (tab == 0) }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    Column(modifier.fillMaxSize()) {
        Reveal(entered, 0) {
        AppTabs(
            titles = listOf(stringResource(R.string.notif_tab_important), stringResource(R.string.notif_tab_alerts)),
            selected = tab,
            onSelect = { tab = it },
        )
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) { NotificationList(items, onOpen, Modifier) }
    }
}

private val ImportantKinds = setOf(AlertKind.EXPIRED, AlertKind.OUT_OF_STOCK, AlertKind.DEBT)

@Composable
private fun NotificationList(items: List<AppNotification>, onOpen: (AppNotification) -> Unit, modifier: Modifier) {
    if (items.isEmpty()) {
        EmptyState(
            icon = R.drawable.ix_linear_notification,
            title = stringResource(R.string.notif_empty_title),
            modifier = modifier.fillMaxSize(),
            message = stringResource(R.string.notif_empty_message),
        )
        return
    }
    val sp = AppTheme.spacing
    LazyColumn(
        modifier.fillMaxSize().fadingEdges(),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = sp.lg),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        itemsIndexed(items) { _, n ->
            val important = n.kind in ImportantKinds
            val cs = MaterialTheme.colorScheme
            AppCard(
                Modifier.fillMaxWidth().clickable { onOpen(n) },
                containerColor = if (important) cs.errorContainer else AppTheme.extra.warningContainer,
                borderColor = (if (important) cs.error else AppTheme.extra.warning).copy(alpha = 0.45f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        n.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = AppTheme.palette.ink, modifier = Modifier.weight(1f).marquee(), maxLines = 1, softWrap = false,
                    )
                    StatusChip(
                        stringResource(
                            when (n.kind) {
                                AlertKind.EXPIRED -> R.string.filter_expired
                                AlertKind.OUT_OF_STOCK -> R.string.filter_out
                                AlertKind.LOW_STOCK -> R.string.filter_low
                                AlertKind.EXPIRING -> R.string.filter_soon
                                AlertKind.DEBT -> R.string.acc_debt
                            },
                        ),
                        when (n.kind) {
                            AlertKind.LOW_STOCK, AlertKind.EXPIRING -> StatusType.Warning
                            else -> StatusType.Error
                        },
                    )
                }
                Text(
                    when (n.kind) {
                        AlertKind.EXPIRED -> stringResource(R.string.notif_expired, formatDate(n.dateMillis))
                        AlertKind.EXPIRING -> stringResource(R.string.notif_expiring, formatDate(n.dateMillis))
                        AlertKind.OUT_OF_STOCK -> stringResource(R.string.notif_out)
                        AlertKind.LOW_STOCK -> stringResource(
                            R.string.notif_low, formatQuantity(n.quantity), stringResource(unitShortRes(n.unit)),
                        )
                        AlertKind.DEBT -> stringResource(R.string.notif_debt, formatMoney(n.cents))
                    },
                    style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                )
            }
        }
    }
}
