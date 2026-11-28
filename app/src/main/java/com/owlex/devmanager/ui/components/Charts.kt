package com.owlex.devmanager.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

@Composable
fun SmoothLineChart(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    markers: List<Int> = emptyList(),
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val pad = 8.dp.toPx()
        val w = size.width
        val h = size.height
        val lo = values.min()
        val span = (values.max() - lo).takeIf { it > 0f } ?: 1f
        val pts = values.mapIndexed { i, v ->
            Offset(w * i / (values.size - 1), pad + (h - 2 * pad) * (1f - (v - lo) / span))
        }
        val line = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val a = pts[i - 1]
                val b = pts[i]
                val cx = (a.x + b.x) / 2f
                cubicTo(cx, a.y, cx, b.y, b.x, b.y)
            }
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(pts.last().x, h)
            lineTo(pts.first().x, h)
            close()
        }
        clipRect(right = w * progress.value) {
            val top = pts.minOf { it.y }
            drawPath(
                fill,
                Brush.verticalGradient(
                    listOf(lineColor.copy(alpha = 0.55f), lineColor.copy(alpha = 0f)),
                    startY = top, endY = h,
                ),
            )
            pts.forEach { drawLine(lineColor.copy(alpha = 0.12f), Offset(it.x, it.y), Offset(it.x, h), 1.dp.toPx()) }
            drawPath(line, lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            markers.forEach { i -> pts.getOrNull(i)?.let { drawCircle(lineColor, 5.dp.toPx(), it) } }
        }
    }
}

@Composable
fun RangeChips(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AppTheme.palette
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            val bg by animateColorAsState(if (on) p.ink else p.pill, tween(200), label = "chipBg")
            val fg by animateColorAsState(if (on) p.onInk else p.ink, tween(200), label = "chipFg")
            val source = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .weight(1f)
                    .pressScale(source, 0.92f)
                    .height(MinTouch)
                    .clip(CircleShape)
                    .clickable(interactionSource = source, indication = null, role = Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.fillMaxWidth().height(36.dp).background(bg, CircleShape).border(1.dp, p.panelBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text(label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
            }
        }
    }
}

@Composable
fun TrendCard(
    title: String,
    value: String,
    delta: String,
    ranges: List<String>,
    selectedRange: Int,
    onRangeSelect: (Int) -> Unit,
    series: List<Float>,
    modifier: Modifier = Modifier,
    markers: List<Int> = emptyList(),
) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AppCard(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(
                painterResource(R.drawable.ix_linear_arrow_right),
                contentDescription = null,
                tint = p.muted,
                modifier = Modifier.size(IconSize.sm).graphicsLayer { scaleX = if (rtl) -1f else 1f },
            )
        }
        Spacer(Modifier.height(sp.sm))
        Text(value, style = MaterialTheme.typography.headlineLarge)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.xs)) {
            Icon(
                painterResource(R.drawable.ix_linear_arrow_up),
                contentDescription = null,
                tint = AppTheme.extra.success,
                modifier = Modifier.size(IconSize.xs),
            )
            Text(delta, style = MaterialTheme.typography.bodyMedium, color = AppTheme.extra.success)
        }
        Spacer(Modifier.height(sp.md))
        SmoothLineChart(series, p.accent, Modifier.fillMaxWidth().height(120.dp), markers)
        Spacer(Modifier.height(sp.md))
        RangeChips(ranges, selectedRange, onRangeSelect)
    }
}
