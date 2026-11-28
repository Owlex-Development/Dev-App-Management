package com.owlex.devmanager.ui.components

import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

@Composable
internal fun statusColors(type: StatusType): Pair<Color, Color> {
    val extra = AppTheme.extra
    val cs = MaterialTheme.colorScheme
    return when (type) {
        StatusType.Success -> extra.successContainer to extra.success
        StatusType.Warning -> extra.warningContainer to extra.warning
        StatusType.Info -> extra.infoContainer to extra.info
        StatusType.Error -> cs.errorContainer to cs.error
    }
}

@DrawableRes
internal fun statusIcon(type: StatusType): Int = when (type) {
    StatusType.Success -> R.drawable.ix_bold_tick_circle
    StatusType.Warning -> R.drawable.ix_bold_danger
    StatusType.Info -> R.drawable.ix_bold_info_circle
    StatusType.Error -> R.drawable.ix_bold_close_circle
}

// ───────── Snackbar ─────────

data class AppSnackbarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    val type: StatusType? = null,
) : SnackbarVisuals

@Composable
fun rememberAppSnackbarState(): SnackbarHostState = remember { SnackbarHostState() }

@Composable
fun AppSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data -> AppSnackbar(data) }
}

@Composable
private fun AppSnackbar(data: SnackbarData) {
    val p = AppTheme.palette
    val v = data.visuals
    val type = (v as? AppSnackbarVisuals)?.type
    Row(
        Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().heightIn(min = 48.dp)
            .background(p.ink, CircleShape).padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (type != null) {
            Icon(painterResource(statusIcon(type)), contentDescription = null, tint = p.onInk, modifier = Modifier.size(IconSize.sm))
        }
        Text(v.message, color = p.onInk, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        if (v.actionLabel != null) {
            Box(
                Modifier.heightIn(min = 36.dp).clip(CircleShape).clickable(role = Role.Button) { data.performAction() }.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) { Text(v.actionLabel!!, color = p.onInk, style = MaterialTheme.typography.labelLarge) }
        }
        if (v.withDismissAction) {
            Box(
                Modifier.size(MinTouch).clip(CircleShape).clickable(role = Role.Button) { data.dismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ix_linear_close_circle), stringResource(R.string.a11y_close), tint = p.onInk, modifier = Modifier.size(IconSize.sm))
            }
        }
    }
}

// ───────── Bottom Sheet ─────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(),
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = AppTheme.palette
    val backdrop = LocalBackdrop.current
    DisposableEffect(backdrop) {
        backdrop?.let { it.sheets++ }
        onDispose { backdrop?.let { it.sheets-- } }
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        // Fog instead of a black shadow behind the sheet.
        scrimColor = p.bg.copy(alpha = 0.78f),
        modifier = modifier,
        shape = AppShape.sheetTop,
        containerColor = p.panel,
        contentColor = p.ink,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(Modifier.padding(vertical = 12.dp).size(width = 36.dp, height = 4.dp).background(p.stroke, CircleShape))
        },
    ) {
        Column(
            Modifier.fillMaxWidth()
                .then(
                    if (scrollable) {
                        // Stops a little below the top of the screen instead of covering it.
                        Modifier.heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.86f)
                            .imePadding().verticalScroll(rememberScrollState())
                    } else Modifier,
                )
                .padding(horizontal = 16.dp).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
        ) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
        // The system navigation bar area gets the same white surface as the app's own bar.
        Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars).background(p.pill))
    }
}


@Composable
fun ErrorState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    retryText: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().padding(sp.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).background(cs.errorContainer, CircleShape).border(1.dp, p.panelBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(painterResource(R.drawable.ix_linear_danger), null, tint = cs.error, modifier = Modifier.size(IconSize.xl)) }
        Spacer(Modifier.height(sp.lg))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (message != null) {
            Spacer(Modifier.height(sp.xs))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = p.muted, textAlign = TextAlign.Center)
        }
        if (retryText != null && onRetry != null) {
            Spacer(Modifier.height(sp.lg))
            AppButton(retryText, onRetry)
        }
    }
}

// ───────── Tooltip ─────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTooltip(text: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = AppTheme.palette
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip(containerColor = p.ink, contentColor = p.onInk) { Text(text) } },
        state = rememberTooltipState(),
        modifier = modifier,
        content = content,
    )
}

// ───────── Banner ─────────

@Composable
fun AppBanner(
    message: String,
    type: StatusType,
    modifier: Modifier = Modifier,
    title: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val p = AppTheme.palette
    val (bg, fg) = statusColors(type)
    val shape = AppShape.card
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).background(bg, shape).border(1.dp, fg.copy(alpha = 0.3f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(statusIcon(type)), contentDescription = null, tint = fg, modifier = Modifier.size(IconSize.lg))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium, color = p.ink)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = p.ink)
            if (actionText != null && onAction != null) {
                val source = remember { MutableInteractionSource() }
                Text(
                    actionText, color = fg, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(CircleShape).padding(vertical = 2.dp)
                        .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onAction),
                )
            }
        }
        if (onDismiss != null) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.ix_linear_close_circle), stringResource(R.string.a11y_close), tint = fg, modifier = Modifier.size(IconSize.sm)) }
        }
    }
}
