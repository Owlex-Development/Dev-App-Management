package com.owlex.devmanager.ui.screens.logs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.data.local.AppLogEntity
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.RangeChips
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.theme.AppTheme

@Composable
fun LogsScreen(modifier: Modifier = Modifier, vm: LogsViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current
    val sp = AppTheme.spacing
    val inset = LocalBottomBarInset.current
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val copiedText = stringResource(R.string.logs_copied)

    fun copy(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("log", text))
        Toast.makeText(context, copiedText, Toast.LENGTH_SHORT).show()
    }

    Column(modifier.fillMaxSize().padding(horizontal = sp.md)) {
        Spacer(Modifier.height(26.dp))
        RangeChips(
            options = listOf(
                stringResource(R.string.logs_filter_all), stringResource(R.string.logs_filter_info),
                stringResource(R.string.logs_filter_warn), stringResource(R.string.logs_filter_error),
            ),
            selected = state.filter.ordinal,
            onSelect = { vm.setFilter(LogFilter.entries[it]) },
        )
        Spacer(Modifier.height(sp.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            AppOutlinedButton(
                stringResource(R.string.logs_copy_all), onClick = { copy(state.logs.joinToString("\n\n", transform = ::formatLogLine)) },
                modifier = Modifier.weight(1f), enabled = state.logs.isNotEmpty(),
            )
            AppOutlinedButton(
                stringResource(R.string.logs_clear_all), onClick = { confirmClear = true },
                modifier = Modifier.weight(1f), enabled = state.total > 0,
            )
        }
        Spacer(Modifier.height(sp.sm))
        if (state.logs.isEmpty()) {
            EmptyState(
                icon = R.drawable.ix_linear_document_text,
                title = stringResource(R.string.logs_empty_title),
                modifier = Modifier.fillMaxSize(),
                message = stringResource(R.string.logs_empty_message),
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().fadingEdges(bottom = inset),
                contentPadding = PaddingValues(bottom = inset + sp.xl),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                items(state.logs, key = { it.id }) { log ->
                    LogCard(
                        log, expanded = expandedId == log.id,
                        onToggle = { expandedId = if (expandedId == log.id) null else log.id },
                        onCopy = { copy(formatLogLine(log)) },
                        onDelete = { vm.delete(log.id) },
                    )
                }
            }
        }
    }

    if (confirmClear) {
        AppDialog(
            title = stringResource(R.string.logs_clear_title),
            onDismissRequest = { confirmClear = false },
            confirmText = stringResource(R.string.logs_clear_all),
            onConfirm = { vm.clear(); confirmClear = false },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.logs_clear_message)) }
    }
}

@Composable
private fun LogCard(log: AppLogEntity, expanded: Boolean, onToggle: () -> Unit, onCopy: () -> Unit, onDelete: () -> Unit) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val type = when (log.level) {
        "ERROR" -> StatusType.Error
        "WARN" -> StatusType.Warning
        else -> StatusType.Info
    }
    AppCard(
        Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggle),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            StatusChip(log.level, type)
            Text(log.tag, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), maxLines = 1)
            Text(
                formatLogLine(log).substring(0, 19), style = MaterialTheme.typography.bodySmall, color = p.muted,
            )
        }
        Spacer(Modifier.height(sp.xs))
        Text(
            log.message, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
            maxLines = if (expanded) Int.MAX_VALUE else 3,
        )
        if (expanded) {
            Spacer(Modifier.height(sp.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                AppOutlinedButton(stringResource(R.string.logs_copy), onClick = onCopy, modifier = Modifier.weight(1f))
                AppOutlinedButton(stringResource(R.string.logs_delete), onClick = onDelete, modifier = Modifier.weight(1f))
            }
        }
    }
}
