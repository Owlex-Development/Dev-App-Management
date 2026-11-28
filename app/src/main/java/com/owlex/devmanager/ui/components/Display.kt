package com.owlex.devmanager.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(AppTheme.palette.line))
}

@Composable
fun AppBadge(text: String, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    Box(
        modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp).background(p.ink, CircleShape).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = p.onInk, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
}

private fun initialsOf(name: String): String =
    name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }

@Composable
fun AppAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp, @DrawableRes fallbackIcon: Int = R.drawable.ix_linear_user) {
    val p = AppTheme.palette
    val text = initialsOf(name)
    Box(
        modifier.size(size).background(p.pill, CircleShape).border(1.dp, p.panelBorder, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (text.isNotEmpty()) {
            Text(text, color = p.ink, style = MaterialTheme.typography.labelLarge.copy(fontSize = (size.value * 0.38f).sp), maxLines = 1)
        } else {
            Icon(painterResource(fallbackIcon), contentDescription = null, tint = p.muted, modifier = Modifier.size(size * 0.5f))
        }
    }
}

@Composable
fun AppListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes leadingIcon: Int? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = onClick != null && trailing == null,
) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val base = if (onClick != null) {
        modifier.pressScale(source, 0.98f).clip(AppShape.tile)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
    } else modifier
    Row(
        base.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) {
            leading()
        } else if (leadingIcon != null) {
            Box(
                Modifier.size(40.dp).background(p.pill, CircleShape).border(1.dp, p.panelBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(leadingIcon), contentDescription = null, modifier = Modifier.size(IconSize.md)) }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = p.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) trailing()
        if (showChevron) {
            Icon(
                painterResource(R.drawable.ix_linear_arrow_right_2), contentDescription = null, tint = p.muted,
                modifier = Modifier.size(IconSize.sm).mirrorInRtl(),
            )
        }
    }
}

@Composable
fun AppLinearProgress(progress: Float?, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    val ink = p.ink
    if (progress != null) {
        val f by animateFloatAsState(progress.coerceIn(0f, 1f), tween(300), label = "linear")
        Box(
            modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(p.line)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f) },
        ) { Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(ink, CircleShape)) }
    } else {
        val t = rememberInfiniteTransition(label = "indeterminate")
        val x by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "x")
        Canvas(modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(p.line)) {
            val seg = size.width * 0.35f
            val start = x * (size.width + seg) - seg
            val left = start.coerceAtLeast(0f)
            val right = (start + seg).coerceAtMost(size.width)
            if (right > left) {
                drawRoundRect(ink, Offset(left, 0f), Size(right - left, size.height), CornerRadius(size.height / 2f))
            }
        }
    }
}

@Composable
fun AppCircularProgress(progress: Float?, modifier: Modifier = Modifier, size: Dp = 40.dp, strokeWidth: Dp = 4.dp) {
    val p = AppTheme.palette
    val ink = p.ink
    val track = p.line
    val spin = rememberInfiniteTransition(label = "spin")
    val angle by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "angle")
    val f by animateFloatAsState((progress ?: 0f).coerceIn(0f, 1f), tween(300), label = "circ")
    val sem = if (progress != null) Modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f) } else Modifier
    Canvas(modifier.size(size).then(sem)) {
        val sw = strokeWidth.toPx()
        val inset = sw / 2f
        val arcSize = Size(this.size.width - sw, this.size.height - sw)
        val tl = Offset(inset, inset)
        drawArc(track, 0f, 360f, false, tl, arcSize, style = Stroke(sw))
        if (progress != null) {
            drawArc(ink, -90f, 360f * f, false, tl, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
        } else {
            drawArc(ink, angle - 90f, 100f, false, tl, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun AppSkeleton(modifier: Modifier = Modifier, shape: Shape = AppShape.tile) {
    val t = rememberInfiniteTransition(label = "skeleton")
    val a by t.animateFloat(0.45f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse), label = "alpha")
    Box(modifier.alpha(a).background(AppTheme.palette.line, shape))
}

@Composable
fun SkeletonListItem(modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppSkeleton(Modifier.size(40.dp), CircleShape)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppSkeleton(Modifier.fillMaxWidth(0.6f).height(14.dp))
            AppSkeleton(Modifier.fillMaxWidth(0.9f).height(12.dp))
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AppTabs(
    titles: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier,
    onLongPress: ((Int) -> Unit)? = null,
) {
    val p = AppTheme.palette
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            titles.forEachIndexed { i, title ->
                val on = i == selected
                val fg by animateColorAsState(if (on) p.ink else p.muted, tween(200), label = "tabFg")
                val bar by animateColorAsState(if (on) p.ink else androidx.compose.ui.graphics.Color.Transparent, tween(200), label = "tabBar")
                val source = remember { MutableInteractionSource() }
                Box(
                    Modifier.weight(1f).heightIn(min = MinTouch)
                        .combinedClickable(
                            interactionSource = source, indication = null, role = Role.Tab,
                            onClick = { onSelect(i) },
                            onLongClick = onLongPress?.let { f -> { f(i) } },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(title, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth(0.5f).height(3.dp).background(bar, CircleShape))
                }
            }
        }
        AppDivider()
    }
}

@Composable
fun AppAccordion(
    title: String, expanded: Boolean, onToggle: () -> Unit,
    modifier: Modifier = Modifier, badge: (@Composable () -> Unit)? = null, leadingIcon: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val rot by animateFloatAsState(if (expanded) 180f else 0f, tween(200), label = "accChev")
    val stateDesc = stringResource(if (expanded) R.string.a11y_expand else R.string.a11y_collapse)
    Column(modifier.fillMaxWidth().background(p.panel, AppShape.card).border(1.dp, p.panelBorder, AppShape.card)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(AppShape.card)
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = stateDesc }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                AvatarIcon(leadingIcon)
                Spacer(Modifier.width(12.dp))
            }
            Text(
                title, style = MaterialTheme.typography.titleMedium, maxLines = 1, softWrap = false,
                modifier = Modifier.weight(1f).marquee(),
            )
            if (badge != null) {
                Spacer(Modifier.width(8.dp))
                badge()
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.ix_linear_arrow_down_2), contentDescription = null, tint = p.muted,
                modifier = Modifier.size(IconSize.sm).graphicsLayer { rotationZ = rot },
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
        ) { Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), content = content) }
    }
}

/** Round badge with an icon, shown at the start of client and supplier bars. */
@Composable
fun AvatarIcon(icon: Int, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    Box(modifier.size(40.dp).background(p.pill, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), null, tint = p.ink, modifier = Modifier.size(IconSize.md))
    }
}
