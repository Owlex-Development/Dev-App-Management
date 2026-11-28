package com.owlex.devmanager.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object AppRadius {
    val card = 24.dp
    val bar = 28.dp
    val field = 28.dp
    val sheet = 28.dp
    val dialog = 24.dp
    val tile = 14.dp
}

object AppShape {
    val card: Shape = RoundedCornerShape(AppRadius.card)
    val bar: Shape = RoundedCornerShape(AppRadius.bar)
    val field: Shape = RoundedCornerShape(AppRadius.field)
    val dialog: Shape = RoundedCornerShape(AppRadius.dialog)
    val tile: Shape = RoundedCornerShape(AppRadius.tile)
    val sheetTop: Shape = RoundedCornerShape(topStart = AppRadius.sheet, topEnd = AppRadius.sheet)
}

object IconSize {
    val xs = 16.dp
    val sm = 20.dp
    val md = 22.dp
    val lg = 24.dp
    val xl = 32.dp
}

val MinTouch = 44.dp

object StateAlpha {
    const val disabled = 0.38f
    const val pressed = 0.12f
    const val focus = 0.16f
}

fun Modifier.disabledAlpha(enabled: Boolean): Modifier = if (enabled) this else alpha(StateAlpha.disabled)
