package com.owlex.devmanager.ui.components

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch
import com.owlex.devmanager.ui.theme.disabledAlpha

@Composable
fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 6,
    @DrawableRes leadingIcon: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    inputModifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val border by animateColorAsState(
        when {
            isError -> cs.error
            focused -> cs.primary
            else -> p.panelBorder
        },
        animationSpec = tween(200), label = "border",
    )
    val shape = AppShape.field
    val minL = if (singleLine) 1 else minLines
    val maxL = if (singleLine) 1 else maxOf(maxLines, minLines)
    Column(modifier.fillMaxWidth().disabledAlpha(enabled)) {
        BasicTextField(
            value = value, onValueChange = onValueChange, enabled = enabled,
            singleLine = singleLine, minLines = minL, maxLines = maxL,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
            interactionSource = source,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
            cursorBrush = SolidColor(cs.primary),
            modifier = Modifier.fillMaxWidth().then(inputModifier),
            decorationBox = { inner ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .background(p.pill, shape)
                        .border(if (focused) 1.5.dp else 1.dp, border, shape)
                        .padding(horizontal = 16.dp, vertical = if (singleLine) 0.dp else 12.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(painterResource(leadingIcon), null, tint = p.muted, modifier = Modifier.size(IconSize.sm))
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(label, style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
                        }
                        inner()
                    }
                    if (trailing != null) {
                        Spacer(Modifier.width(8.dp))
                        trailing()
                    }
                }
            },
        )
        if (supportingText != null) {
            Text(
                supportingText,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) cs.error else cs.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }
    }
}

@Composable
fun FieldIconButton(@DrawableRes icon: Int, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.pressScale(source, 0.9f).size(MinTouch).clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), contentDescription = description, tint = p.muted, modifier = Modifier.size(IconSize.sm)) }
}

@Composable
fun AppSearchField(
    value: String, onValueChange: (String) -> Unit, placeholder: String,
    modifier: Modifier = Modifier, enabled: Boolean = true,
) {
    AppField(
        value = value, onValueChange = onValueChange, label = placeholder, modifier = modifier, enabled = enabled,
        leadingIcon = R.drawable.ix_linear_search_normal_1,
        trailing = if (value.isNotEmpty()) {
            { FieldIconButton(R.drawable.ix_linear_close_circle, stringResource(R.string.a11y_clear)) { onValueChange("") } }
        } else null,
    )
}

@Composable
fun AppPasswordField(
    value: String, onValueChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, isError: Boolean = false, supportingText: String? = null, enabled: Boolean = true,
) {
    var visible by remember { mutableStateOf(false) }
    AppField(
        value = value, onValueChange = onValueChange, label = label, modifier = modifier,
        isError = isError, supportingText = supportingText, enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailing = {
            FieldIconButton(
                if (visible) R.drawable.ix_linear_eye_slash else R.drawable.ix_linear_eye,
                stringResource(if (visible) R.string.a11y_hide_password else R.string.a11y_show_password),
            ) { visible = !visible }
        },
    )
}

@Composable
fun AppTextArea(
    value: String, onValueChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, minLines: Int = 3, maxLines: Int = 8,
    isError: Boolean = false, supportingText: String? = null, enabled: Boolean = true,
) {
    AppField(
        value = value, onValueChange = onValueChange, label = label, modifier = modifier,
        isError = isError, supportingText = supportingText, enabled = enabled,
        singleLine = false, minLines = minLines, maxLines = maxLines,
    )
}

@Composable
fun AppSwitch(
    checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier, enabled: Boolean = true, label: String? = null,
) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val track by animateColorAsState(if (checked) p.ink else p.line, tween(200), label = "track")
    val trackBorder by animateColorAsState(if (checked) p.ink else p.stroke, tween(200), label = "trackBorder")
    val thumb by animateColorAsState(if (checked) p.onInk else p.stroke, tween(200), label = "thumb")
    val thumbSize by animateDpAsState(if (checked) 18.dp else 12.dp, tween(200), label = "thumbSize")
    val thumbPad by animateDpAsState(if (checked) 18.dp else 6.dp, tween(200), label = "thumbPad")
    Row(
        modifier.heightIn(min = MinTouch).disabledAlpha(enabled)
            .toggleable(
                value = checked, interactionSource = source, indication = null,
                enabled = enabled && onCheckedChange != null, role = Role.Switch,
                onValueChange = { onCheckedChange?.invoke(it) },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (label != null) Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Box(
            Modifier.pressScale(source, 0.94f).size(width = 40.dp, height = 24.dp)
                .background(track, CircleShape).border(1.5.dp, trackBorder, CircleShape),
        ) {
            Box(
                Modifier.align(Alignment.CenterStart).padding(start = thumbPad).size(thumbSize)
                    .background(thumb, CircleShape),
            )
        }
    }
}

@Composable
fun AppCheckbox(
    checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier, enabled: Boolean = true, label: String? = null, indeterminate: Boolean = false,
) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val on = checked || indeterminate
    val fill by animateColorAsState(if (on) p.ink else p.pill, tween(150), label = "cbFill")
    val edge by animateColorAsState(if (on) p.ink else p.stroke, tween(150), label = "cbEdge")
    val mark by animateFloatAsState(if (on) 1f else 0f, tween(150), label = "cbMark")
    val onInk = p.onInk
    Row(
        modifier.heightIn(min = MinTouch).disabledAlpha(enabled)
            .toggleable(
                value = checked, interactionSource = source, indication = null,
                enabled = enabled && onCheckedChange != null, role = Role.Checkbox,
                onValueChange = { onCheckedChange?.invoke(it) },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.pressScale(source, 0.9f).size(16.dp)
                .background(fill, RoundedCornerShape(4.dp)).border(1.5.dp, edge, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    if (indeterminate) {
                        moveTo(w * 0.28f, h * 0.5f); lineTo(w * 0.72f, h * 0.5f)
                    } else {
                        moveTo(w * 0.24f, h * 0.52f); lineTo(w * 0.43f, h * 0.70f); lineTo(w * 0.77f, h * 0.31f)
                    }
                }
                drawPath(
                    path, onInk.copy(alpha = mark),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
        if (label != null) Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@Composable
fun AppRadio(
    selected: Boolean, onClick: (() -> Unit)?,
    modifier: Modifier = Modifier, enabled: Boolean = true, label: String? = null,
) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val edge by animateColorAsState(if (selected) p.ink else p.stroke, tween(150), label = "rdEdge")
    val dot by animateDpAsState(if (selected) 8.dp else 0.dp, tween(150), label = "rdDot")
    Row(
        modifier.heightIn(min = MinTouch).disabledAlpha(enabled)
            .selectable(
                selected = selected, interactionSource = source, indication = null,
                enabled = enabled && onClick != null, role = Role.RadioButton,
                onClick = { onClick?.invoke() },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.pressScale(source, 0.9f).size(16.dp).background(p.pill, CircleShape).border(1.5.dp, edge, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Box(Modifier.size(dot).background(p.ink, CircleShape)) }
        if (label != null) Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@Composable
fun AppRadioGroup(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        options.forEachIndexed { i, label ->
            AppRadio(selected = i == selected, onClick = { onSelect(i) }, label = label, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppSlider(
    value: Float, onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier, valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0, enabled: Boolean = true, label: String? = null, valueText: String? = null,
) {
    val p = AppTheme.palette
    Column(modifier.fillMaxWidth().disabledAlpha(enabled)) {
        if (label != null || valueText != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.weight(1f))
                if (valueText != null) Text(valueText, style = MaterialTheme.typography.labelLarge)
            }
        }
        Slider(
            value = value, onValueChange = onValueChange, enabled = enabled,
            valueRange = valueRange, steps = steps, modifier = Modifier.fillMaxWidth(),
            thumb = { Box(Modifier.size(14.dp).background(p.ink, CircleShape)) },
            track = { st ->
                val span = valueRange.endInclusive - valueRange.start
                val frac = if (span > 0f) ((st.value - valueRange.start) / span).coerceIn(0f, 1f) else 0f
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(p.line)) {
                    Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(p.ink))
                }
            },
            colors = SliderDefaults.colors(
                thumbColor = p.ink, activeTrackColor = p.ink, inactiveTrackColor = p.line,
                activeTickColor = p.onInk, inactiveTickColor = p.stroke,
            ),
        )
    }
}

@Composable
fun AppSegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    Row(
        modifier.fillMaxWidth().background(p.panel, CircleShape).border(1.dp, p.panelBorder, CircleShape).padding(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            val bg by animateColorAsState(if (on) p.ink else Color.Transparent, tween(200), label = "segBg")
            val fg by animateColorAsState(if (on) p.onInk else p.ink, tween(200), label = "segFg")
            val source = remember { MutableInteractionSource() }
            Box(
                Modifier.weight(1f).heightIn(min = 36.dp).clip(CircleShape).background(bg, CircleShape)
                    .selectable(selected = on, interactionSource = source, indication = null, role = Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) { Text(label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
        }
    }
}

@Composable
fun AppDropdown(
    options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, placeholder: String,
    modifier: Modifier = Modifier, enabled: Boolean = true,
    /** Optional muted text shown at the end of each option, same order as [options]. */
    trailing: List<String?> = emptyList(),
) {
    var fieldWidth by remember { mutableStateOf(0) }
    val p = AppTheme.palette
    var expanded by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val rot by animateFloatAsState(if (expanded) 180f else 0f, tween(200), label = "chev")
    val current = options.getOrNull(selectedIndex)
    Box(modifier.fillMaxWidth().disabledAlpha(enabled).onSizeChanged { fieldWidth = it.width }) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .background(p.pill, AppShape.field).border(1.dp, p.panelBorder, AppShape.field)
                .clip(AppShape.field)
                .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                current ?: placeholder, style = MaterialTheme.typography.bodyLarge,
                color = if (current != null) p.ink else p.muted, maxLines = 1, modifier = Modifier.weight(1f),
            )
            Icon(
                painterResource(R.drawable.ix_linear_arrow_down_2), contentDescription = null, tint = p.muted,
                modifier = Modifier.size(IconSize.sm).graphicsLayer { rotationZ = rot },
            )
        }
        DropdownMenu(
            expanded = expanded, onDismissRequest = { expanded = false },
            shape = AppShape.tile, containerColor = p.panel,
            tonalElevation = 0.dp, shadowElevation = 0.dp, border = BorderStroke(1.dp, p.panelBorder),
            // The list is as wide as the picker field.
            modifier = Modifier.width(with(LocalDensity.current) { fieldWidth.toDp() }),
        ) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(
                    text = {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                o, fontWeight = if (i == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1, modifier = Modifier.weight(1f),
                            )
                            trailing.getOrNull(i)?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = p.muted) }
                        }
                    },
                    onClick = { onSelect(i); expanded = false },
                )
            }
        }
    }
}
