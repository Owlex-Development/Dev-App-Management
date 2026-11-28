package com.owlex.devmanager.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

fun Modifier.mirrorInRtl(): Modifier = composed {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    graphicsLayer { scaleX = if (rtl) -1f else 1f }
}
