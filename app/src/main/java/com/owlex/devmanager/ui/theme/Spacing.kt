package com.owlex.devmanager.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val xxs: Dp = 2.dp, val xs: Dp = 4.dp, val sm: Dp = 8.dp, val md: Dp = 12.dp,
    val lg: Dp = 16.dp, val xl: Dp = 24.dp, val xxl: Dp = 32.dp, val xxxl: Dp = 48.dp,
)

@Immutable
data class Elevation(val none: Dp = 0.dp, val low: Dp = 1.dp, val medium: Dp = 3.dp, val high: Dp = 6.dp)

@Immutable
data class ExtraColors(
    val success: Color, val onSuccess: Color, val successContainer: Color,
    val warning: Color, val onWarning: Color, val warningContainer: Color,
    val info: Color, val onInfo: Color, val infoContainer: Color,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
val LocalElevation = staticCompositionLocalOf { Elevation() }
val LocalExtraColors = staticCompositionLocalOf<ExtraColors> { error("ExtraColors not provided") }

val LightExtraColors = ExtraColors(
    success = Color(0xFF047857), onSuccess = Color.White, successContainer = Color(0xFFD1FAE5),
    warning = Color(0xFF9A4507), onWarning = Color.White, warningContainer = Color(0xFFFEF3C7),
    info = Color(0xFF0369A1), onInfo = Color.White, infoContainer = Color(0xFFE0F2FE),
)
val DarkExtraColors = ExtraColors(
    success = Color(0xFF34D399), onSuccess = Color(0xFF022C22), successContainer = Color(0xFF064E3B),
    warning = Color(0xFFFBBF24), onWarning = Color(0xFF3B2504), warningContainer = Color(0xFF78350F),
    info = Color(0xFF38BDF8), onInfo = Color(0xFF082F49), infoContainer = Color(0xFF0B3C5A),
)
