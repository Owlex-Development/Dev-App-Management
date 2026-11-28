package com.owlex.devmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    Column(
        modifier.fillMaxSize().padding(sp.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).background(p.panel, CircleShape).border(1.dp, p.panelBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = p.muted, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(sp.lg))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (message != null) {
            Spacer(Modifier.height(sp.xs))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = p.muted, textAlign = TextAlign.Center)
        }
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(sp.lg))
            AppButton(actionText, onAction)
        }
    }
}

@Composable
fun AppDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String? = null,
    onConfirm: () -> Unit = {},
    dismissText: String? = null,
    onDismiss: () -> Unit = onDismissRequest,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val shape = AppShape.dialog
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier.fillMaxWidth().background(p.panel, shape).border(1.dp, p.panelBorder, shape).padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
            if (confirmText != null || dismissText != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(sp.sm, Alignment.End)) {
                    if (dismissText != null) AppOutlinedButton(dismissText, onDismiss)
                    if (confirmText != null) AppButton(confirmText, onConfirm)
                }
            }
        }
    }
}
