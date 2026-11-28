package com.owlex.devmanager.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashBackground = Color(0xFF151415)

/** Slight overshoot so each piece settles into place with a tiny bounce. */
private val Overshoot = Easing { x ->
    val t = x - 1f
    t * t * (3f * t + 2f) + 1f
}

/** Where a piece starts (icon units), how it is rotated at the start, and when it starts moving. */
private class PieceSpec(val fromX: Float, val fromY: Float, val rotation: Float, val delayMs: Long)

private val Specs = listOf(
    PieceSpec(-1300f, 160f, -35f, 0),   // left wing from the left
    PieceSpec(1300f, -160f, 35f, 0),    // right wing from the right
    PieceSpec(0f, -1300f, 120f, 140),   // knot from the top
    PieceSpec(0f, 1400f, -25f, 260),    // tie from the bottom
)

/**
 * Welcome animation: the four pieces of the app icon fly in from different sides and meet in the
 * center, a soft ring pulses out, the name fades in, then [onFinished] is called. Tap to skip.
 */
@Composable
fun SplashOverlay(onFinished: () -> Unit) {
    val pieces = remember { LogoPaths.map { PathParser().parsePathString(it).toPath() } }
    val bounds = remember { pieces.map { it.getBounds() } }
    val union = remember {
        Rect(bounds.minOf { it.left }, bounds.minOf { it.top }, bounds.maxOf { it.right }, bounds.maxOf { it.bottom })
    }
    val progress = remember { Specs.map { Animatable(0f) } }
    val ring = remember { Animatable(0f) }
    val pulse = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        coroutineScope {
            Specs.forEachIndexed { i, spec ->
                launch {
                    delay(spec.delayMs)
                    progress[i].animateTo(1f, tween(950, easing = Overshoot))
                }
            }
            launch { delay(1100); pulse.animateTo(1f, tween(500)) }
            launch { delay(1150); ring.animateTo(1f, tween(750, easing = LinearOutSlowInEasing)) }
            launch { delay(1300); title.animateTo(1f, tween(500)) }
        }
        delay(450)
        finish()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(SplashBackground)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = 230.dp.toPx() / union.width
            val cx = size.width / 2f
            val cy = size.height / 2f - 24.dp.toPx()
            val bump = 1f + 0.05f * sin(PI.toFloat() * pulse.value)
            val ringBase = 115.dp.toPx()
            drawCircle(
                Color.White.copy(alpha = (1f - ring.value) * 0.35f * if (ring.value > 0f) 1f else 0f),
                radius = ringBase * (0.7f + 0.9f * ring.value),
                center = Offset(cx, cy),
                style = Stroke(2.dp.toPx()),
            )
            withTransform({
                translate(cx, cy)
                scale(s * bump, s * bump, pivot = Offset.Zero)
                translate(-union.center.x, -union.center.y)
            }) {
                pieces.forEachIndexed { i, path ->
                    val spec = Specs[i]
                    val t = progress[i].value
                    val inv = 1f - t
                    val b = bounds[i]
                    withTransform({
                        translate(spec.fromX * inv, spec.fromY * inv)
                        rotate(spec.rotation * inv, pivot = Offset(b.center.x, b.center.y))
                    }) {
                        drawPath(path, Color.White.copy(alpha = (t * 3f).coerceIn(0f, 1f)))
                    }
                }
            }
        }
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 150.dp)
                .graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 24.dp.toPx()
                },
        )
    }
}
