package com.owlex.devmanager.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

fun Modifier.pressScale(source: InteractionSource, pressedScale: Float = 0.94f): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Page entrance animation shared by every screen (the same one the point of sale uses): the content fades in and
 * slides up once [visible] turns true, after [delayMs]. Stagger several blocks by giving them growing delays.
 */
@Composable
fun Reveal(visible: Boolean, delayMs: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val f by animateFloatAsState(if (visible) 1f else 0f, tween(520, delayMillis = delayMs), label = "reveal")
    Box(modifier.graphicsLayer { alpha = f; translationY = (1f - f) * 36.dp.toPx() }) { content() }
}
