package com.owlex.devmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

data class NavBarItem(
    val label: String,
    @DrawableRes val icon: Int,
    @DrawableRes val iconSelected: Int,
)

val BottomNavBarHeight = 56.dp

/** Flat capsule bar: the selected item grows into a pill with its label, the others are plain icons. */
@Composable
fun BottomNavBar(
    items: List<NavBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onLongSelect: (Int) -> Unit = {},
) {
    val p = AppTheme.palette
    Row(
        modifier.fillMaxWidth().height(BottomNavBarHeight)
            .background(p.bar, CircleShape).border(1.dp, p.panelBorder, CircleShape).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { i, item ->
            NavBarEntry(item, selected = i == selectedIndex, onClick = { onSelect(i) }, onLongClick = { onLongSelect(i) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NavBarEntry(item: NavBarItem, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        if (selected) p.ink else p.bar, tween(220), label = "navPill",
    )
    val content by animateColorAsState(if (selected) p.onInk else p.ink, tween(220), label = "navContent")
    Row(
        Modifier
            .pressScale(source, 0.92f)
            .heightIn(min = MinTouch - 4.dp)
            .widthIn(min = MinTouch)
            .clip(CircleShape)
            .background(bg)
            .combinedClickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick, onLongClick = onLongClick)
            .animateContentSize(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow))
            .padding(horizontal = if (selected) 14.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            painterResource(if (selected) item.iconSelected else item.icon),
            contentDescription = item.label,
            tint = content,
            modifier = Modifier.size(IconSize.md),
        )
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(tween(260)) + fadeIn(tween(260)),
            exit = shrinkHorizontally(tween(200)) + fadeOut(tween(120)),
        ) {
            Text(
                item.label,
                color = content,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
