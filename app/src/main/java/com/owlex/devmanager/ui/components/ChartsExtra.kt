package com.owlex.devmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import kotlin.math.roundToInt

@Composable
fun chartColors(): List<Color> {
    val p = AppTheme.palette
    val e = AppTheme.extra
    return listOf(p.accent, e.success, e.warning, p.ink, p.stroke)
}

data class LegendItem(val label: String, val color: Color)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartLegend(items: List<LegendItem>, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(10.dp).background(it.color, CircleShape))
                Text(it.label, style = MaterialTheme.typography.labelMedium, color = p.muted)
            }
        }
    }
}

@Composable
fun Sparkline(values: List<Float>, modifier: Modifier = Modifier, color: Color = AppTheme.palette.accent) {
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val pad = 3.dp.toPx()
        val lo = values.min()
        val span = (values.max() - lo).takeIf { it > 0f } ?: 1f
        val pts = values.mapIndexed { i, v ->
            Offset(size.width * i / (values.size - 1), pad + (size.height - 2 * pad) * (1f - (v - lo) / span))
        }
        val path = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val a = pts[i - 1]
                val b = pts[i]
                val cx = (a.x + b.x) / 2f
                cubicTo(cx, a.y, cx, b.y, b.x, b.y)
            }
        }
        drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color, 3.dp.toPx(), pts.last())
    }
}

@Composable
fun BarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    selected: Int? = null,
    onSelect: ((Int) -> Unit)? = null,
    barColor: Color = AppTheme.palette.accent,
    plotHeight: Dp = 120.dp,
) {
    val p = AppTheme.palette
    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEachIndexed { i, v ->
            val f by animateFloatAsState((v / max).coerceIn(0.02f, 1f), tween(500), label = "bar")
            val on = selected == null || selected == i
            val colMod = if (onSelect != null) {
                Modifier.weight(1f).clip(AppShape.tile).clickable(role = Role.Button) { onSelect(i) }
            } else Modifier.weight(1f)
            Column(colMod, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(plotHeight), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth(0.7f).fillMaxHeight(f)
                            .background(
                                lerp(barColor.copy(alpha = 0.22f), barColor, (v / max).coerceIn(0f, 1f))
                                    .copy(alpha = if (on) 1f else 0.35f),
                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(labels.getOrElse(i) { "" }, style = MaterialTheme.typography.labelMedium, color = p.muted, maxLines = 1)
            }
        }
    }
}

data class DonutSlice(val value: Float, val color: Color)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    strokeWidth: Dp = 18.dp,
    center: @Composable () -> Unit = {},
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val track = AppTheme.palette.line
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val sw = strokeWidth.toPx()
            val inset = sw / 2f
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - sw, this.size.height - sw)
            val tl = Offset(inset, inset)
            val total = slices.sumOf { it.value.toDouble() }.toFloat()
            if (total <= 0f) {
                drawArc(track, 0f, 360f, false, tl, arcSize, style = Stroke(sw))
                return@Canvas
            }
            val gap = if (slices.size > 1) 3f else 0f
            var start = -90f
            slices.forEach { s ->
                val sweep = 360f * s.value / total
                val draw = ((sweep - gap) * progress.value).coerceAtLeast(0f)
                drawArc(s.color, start + gap / 2f, draw, false, tl, arcSize, style = Stroke(sw, cap = StrokeCap.Butt))
                start += sweep
            }
        }
        center()
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    delta: String? = null,
    positive: Boolean = true,
    @DrawableRes icon: Int? = null,
    sparkline: List<Float>? = null,
) {
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val tone = if (positive) AppTheme.extra.success else MaterialTheme.colorScheme.error
    AppCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            if (icon != null) Icon(painterResource(icon), null, tint = p.muted, modifier = Modifier.size(IconSize.sm))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(sp.xs))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(value, style = MaterialTheme.typography.headlineMedium)
                if (delta != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.xs)) {
                        Icon(
                            painterResource(R.drawable.ix_linear_arrow_up), null, tint = tone,
                            modifier = Modifier.size(IconSize.xs).graphicsLayer { rotationZ = if (positive) 0f else 180f },
                        )
                        Text(delta, style = MaterialTheme.typography.bodyMedium, color = tone)
                    }
                }
            }
            if (sparkline != null) Sparkline(sparkline, Modifier.size(width = 88.dp, height = 40.dp), if (positive) AppTheme.extra.success else MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun InteractiveLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = AppTheme.palette.accent,
    labels: List<String> = emptyList(),
    format: (Float) -> String = { String.format(java.util.Locale.US, "%.2f", it) },
) {
    val p = AppTheme.palette
    var sel by remember(values) { mutableIntStateOf(-1) }
    var wPx by remember { mutableIntStateOf(0) }
    var bubbleW by remember { mutableIntStateOf(0) }
    val topPad = 36.dp
    fun idxOf(x: Float): Int = if (values.size < 2 || wPx <= 0) 0 else ((x / wPx) * (values.size - 1)).roundToInt().coerceIn(0, values.size - 1)
    Box(
        modifier.onSizeChanged { wPx = it.width }.pointerInput(values) {
            awaitEachGesture {
                val down = awaitFirstDown()
                sel = idxOf(down.position.x)
                do {
                    val ev = awaitPointerEvent()
                    ev.changes.firstOrNull()?.let { c -> sel = idxOf(c.position.x); c.consume() }
                } while (ev.changes.any { it.pressed })
            }
        },
    ) {
        SmoothLineChart(values, lineColor, Modifier.fillMaxWidth().fillMaxHeight().padding(top = topPad))
        Canvas(Modifier.fillMaxWidth().fillMaxHeight().padding(top = topPad)) {
            if (sel < 0 || sel >= values.size || values.size < 2) return@Canvas
            val pad = 8.dp.toPx()
            val lo = values.min()
            val span = (values.max() - lo).takeIf { it > 0f } ?: 1f
            val x = size.width * sel / (values.size - 1)
            val y = pad + (size.height - 2 * pad) * (1f - (values[sel] - lo) / span)
            drawLine(p.stroke, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
            drawCircle(p.pill, 7.dp.toPx(), Offset(x, y))
            drawCircle(lineColor, 5.dp.toPx(), Offset(x, y))
        }
        if (sel in values.indices && values.size >= 2) {
            val cx = wPx * sel / (values.size - 1).toFloat()
            val x = (cx - bubbleW / 2f).roundToInt().coerceIn(0, (wPx - bubbleW).coerceAtLeast(0))
            Column(
                Modifier.offset { IntOffset(x, 0) }.onSizeChanged { bubbleW = it.width }
                    .background(p.ink, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(format(values[sel]), color = p.onInk, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                labels.getOrNull(sel)?.let { Text(it, color = p.onInk, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
            }
        }
    }
}
