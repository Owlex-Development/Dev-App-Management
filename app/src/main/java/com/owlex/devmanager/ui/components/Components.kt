package com.owlex.devmanager.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.SolidColor
import com.owlex.devmanager.ui.theme.panelBrush
import androidx.compose.ui.Modifier
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.MinTouch

private val ButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    Button(
        onClick = onClick, enabled = enabled, interactionSource = source,
        modifier = modifier.pressScale(source).heightIn(min = MinTouch),
        shape = CircleShape,
        elevation = null,
        contentPadding = ButtonPadding,
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun AppOutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick, enabled = enabled, interactionSource = source,
        modifier = modifier.pressScale(source).heightIn(min = MinTouch),
        shape = CircleShape,
        contentPadding = ButtonPadding,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = AppTheme.palette.panelBorder,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = AppShape.card,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) { Column(Modifier.padding(AppTheme.spacing.md), content = content) }
}

@Composable
fun AppTextField(
    value: String, onValueChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, isError: Boolean = false, supportingText: String? = null,
) = AppField(value, onValueChange, label, modifier, isError, supportingText)

enum class StatusType { Success, Warning, Info, Error }

@Composable
fun StatusChip(text: String, type: StatusType, modifier: Modifier = Modifier) {
    val extra = AppTheme.extra
    val cs = MaterialTheme.colorScheme
    val colors: Pair<Color, Color> = when (type) {
        StatusType.Success -> extra.successContainer to extra.success
        StatusType.Warning -> extra.warningContainer to extra.warning
        StatusType.Info -> extra.infoContainer to extra.info
        StatusType.Error -> cs.errorContainer to cs.error
    }
    val (bg, fg) = colors
    Surface(modifier, shape = CircleShape, color = bg) {
        Text(
            text, color = fg, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

/** Keeps a text on one line; when it is too long it scrolls so the whole text can be read. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun Modifier.marquee(): Modifier = this.basicMarquee(iterations = Int.MAX_VALUE)
