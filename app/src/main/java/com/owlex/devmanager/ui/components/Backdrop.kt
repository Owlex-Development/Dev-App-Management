package com.owlex.devmanager.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Counts the sheets currently shown so the app shell can blur the page behind them. */
@Stable
class BackdropState {
    var sheets by mutableIntStateOf(0)
}

val LocalBackdrop = staticCompositionLocalOf<BackdropState?> { null }
