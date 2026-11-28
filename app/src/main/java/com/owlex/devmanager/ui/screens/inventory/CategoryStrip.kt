package com.owlex.devmanager.ui.screens.inventory

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.ui.components.pressScale
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize

/**
 * Horizontal category filter. A long press on any chip switches to edit mode: every category shows a
 * delete button and an add button appears at the end; a check button (or picking a chip) leaves it.
 */
@Composable
fun CategoryStrip(
    categories: List<Category>,
    selectedId: Long?,
    editing: Boolean,
    onSelect: (Long?) -> Unit,
    onLongPress: () -> Unit,
    onDelete: (Category) -> Unit,
    onAdd: () -> Unit,
    onDone: () -> Unit,
    filterActive: Boolean,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val longPress = {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongPress()
    }
    LazyRow(
        modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item(key = "filter") { FilterButton(filterActive, onFilterClick) }
        item(key = "all") {
            Chip(stringResource(R.string.cat_all), selectedId == null, onClick = { onSelect(null) }, onLongClick = longPress)
        }
        items(categories, key = { it.id }) { category ->
            Chip(
                label = category.name,
                selected = selectedId == category.id,
                onClick = { onSelect(category.id) },
                onLongClick = longPress,
                onDelete = if (editing) ({ onDelete(category) }) else null,
            )
        }
        item(key = "edit-actions") {
            AnimatedVisibility(
                visible = editing,
                enter = fadeIn(tween(200)) + expandHorizontally(tween(250)),
                exit = fadeOut(tween(150)) + shrinkHorizontally(tween(200)),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundButton(R.drawable.ix_linear_add, stringResource(R.string.a11y_add_category), onAdd)
                    RoundButton(R.drawable.ix_linear_tick_circle, stringResource(R.string.a11y_done), onDone)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Chip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val p = AppTheme.palette
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val bg by animateColorAsState(if (selected) p.ink else cs.surface, tween(200), label = "chipBg")
    val fg by animateColorAsState(if (selected) p.onInk else p.ink, tween(200), label = "chipFg")
    Row(
        Modifier
            .pressScale(source, 0.95f)
            .height(36.dp)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(1.dp, p.panelBorder, CircleShape)
            .combinedClickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick, onLongClick = onLongClick)
            .padding(start = 14.dp, end = if (onDelete != null) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        AnimatedVisibility(visible = onDelete != null, enter = fadeIn(tween(200)) + expandHorizontally(), exit = fadeOut(tween(120)) + shrinkHorizontally()) {
            Box(
                Modifier.padding(start = 4.dp).size(28.dp).clip(CircleShape)
                    .clickable(role = Role.Button) { onDelete?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ix_linear_close_circle), stringResource(R.string.a11y_delete_category), tint = fg, modifier = Modifier.size(IconSize.sm))
            }
        }
    }
}

@Composable
private fun RoundButton(icon: Int, description: String, onClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.9f)
            .size(36.dp)
            .clip(CircleShape)
            .background(p.ink, CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), description, tint = p.onInk, modifier = Modifier.size(IconSize.sm)) }
}


/** Round button before the "All" chip; filled when a stock filter is active. */
@Composable
private fun FilterButton(active: Boolean, onClick: () -> Unit) {
    val p = AppTheme.palette
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.92f)
            .size(36.dp)
            .clip(CircleShape)
            .background(if (active) p.ink else cs.surface, CircleShape)
            .border(1.dp, p.panelBorder, CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ix_linear_filter), stringResource(R.string.a11y_filters),
            tint = if (active) p.onInk else p.ink, modifier = Modifier.size(IconSize.sm),
        )
    }
}
