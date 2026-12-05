package com.owlex.devmanager.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import com.owlex.devmanager.R

@Immutable
data class Palette(
    val id: String,
    @StringRes val name: Int,
    val dark: Boolean,
    val bg: Color,
    val panel: Color,
    val panelBorder: Color,
    val pill: Color,
    val ink: Color,
    val onInk: Color,
    val muted: Color,
    val line: Color,
    val stroke: Color,
    val inactive: Color,
    val accent: Color,
    /** Bottom navigation bar and side drawer surface; its own color so it can differ from `panel`. */
    val bar: Color,
    val extra: ExtraColors = if (dark) DarkExtraColors else LightExtraColors,
)

object Palettes {
    val White = Palette("white", R.string.theme_white, false,
        bg = Color(0xFFFFFFFF), panel = Color(0xFFF4F4F6), panelBorder = Color(0xFFE6E6EA), pill = Color.White,
        ink = Color(0xFF141416), onInk = Color.White, muted = Color(0xFF5E5E66),
        line = Color(0xFFE6E6EA), stroke = Color(0xFF8B8C92), inactive = Color(0xFF5B616B), accent = Color(0xFF0369A1), bar = Color(0xFFEDEDF1))
    val Gray = Palette("gray", R.string.theme_gray, false,
        bg = Color(0xFFCDCDD2), panel = Color(0xFFEEEEF2), panelBorder = Color(0xFFFAFAFB), pill = Color.White,
        ink = Color(0xFF141416), onInk = Color.White, muted = Color(0xFF52525A),
        line = Color(0xFFD3D4D9), stroke = Color(0xFF727279), inactive = Color(0xFF5B616B), accent = Color(0xFF2F5FA8), bar = Color(0xFFF7F7F9))
    val Sand = Palette("sand", R.string.theme_sand, false,
        bg = Color(0xFFE9E2D6), panel = Color(0xFFF4EFE6), panelBorder = Color(0xFFFBF8F2), pill = Color.White,
        ink = Color(0xFF1F1A14), onInk = Color.White, muted = Color(0xFF5F574B),
        line = Color(0xFFD9D0C0), stroke = Color(0xFF898072), inactive = Color(0xFF6B6254), accent = Color(0xFF8A5A2B), bar = Color(0xFFFFFBF2))
    val Sage = Palette("sage", R.string.theme_sage, false,
        bg = Color(0xFFD5DDD6), panel = Color(0xFFEAF0EA), panelBorder = Color(0xFFF6FAF6), pill = Color.White,
        ink = Color(0xFF111A14), onInk = Color.White, muted = Color(0xFF4E5C52),
        line = Color(0xFFC3CEC5), stroke = Color(0xFF727F76), inactive = Color(0xFF55645A), accent = Color(0xFF2F7D5B), bar = Color(0xFFF3F8F3))
    val Sky = Palette("sky", R.string.theme_sky, false,
        bg = Color(0xFFD3DCE6), panel = Color(0xFFE8EEF5), panelBorder = Color(0xFFF5F8FC), pill = Color.White,
        ink = Color(0xFF101722), onInk = Color.White, muted = Color(0xFF4B5868),
        line = Color(0xFFC2CDDA), stroke = Color(0xFF717D8D), inactive = Color(0xFF546072), accent = Color(0xFF0B5FA5), bar = Color(0xFFF3F7FC))
    val Dark = Palette("dark", R.string.theme_dark, true,
        bg = Color(0xFF0F0F11), panel = Color(0xFF1A1A1D), panelBorder = Color(0xFF2E2E33), pill = Color(0xFF2A2A2E),
        ink = Color(0xFFF2F2F4), onInk = Color(0xFF141416), muted = Color(0xFFA1A1A9),
        line = Color(0xFF2E2E33), stroke = Color(0xFF737379), inactive = Color(0xFFA1A1A9), accent = Color(0xFF38BDF8), bar = Color(0xFF232327))
    // Claude design system (Owlex-Data tokens): warm parchment / charcoal surfaces, a single clay accent.
    val Claude = Palette("claude", R.string.theme_claude, false,
        bg = Color(0xFFF0EEE6), panel = Color(0xFFFAF9F5), panelBorder = Color(0xFFE3DACC), pill = Color(0xFFFAF9F5),
        ink = Color(0xFF141413), onInk = Color(0xFFFAF9F5), muted = Color(0xFF5E5D59),
        line = Color(0xFFE3DACC), stroke = Color(0xFF87867F), inactive = Color(0xFF5E5D59), accent = Color(0xFFC6613F), bar = Color(0xFFE3DACC))
    val ClaudeDark = Palette("claude_dark", R.string.theme_claude_dark, true,
        bg = Color(0xFF262620), panel = Color(0xFF30302E), panelBorder = Color(0xFF3D3D3A), pill = Color(0xFF3E3D38),
        ink = Color(0xFFFAF9F5), onInk = Color(0xFF141413), muted = Color(0xFFB0AEA5),
        line = Color(0xFF3D3D3A), stroke = Color(0xFF9A988F), inactive = Color(0xFFB0AEA5), accent = Color(0xFFD97757), bar = Color(0xFF1F1E1D))

    val all = listOf(White, Gray, Sand, Sage, Sky, Dark, Claude, ClaudeDark)
    fun byId(id: String): Palette = all.firstOrNull { it.id == id } ?: Sky
}

val LocalPalette = staticCompositionLocalOf { Palettes.White }

private fun schemeOf(p: Palette): ColorScheme {
    val error = if (p.dark) ErrorDark else ErrorLight
    val errorContainer = if (p.dark) ErrorContainerDark else ErrorContainerLight
    val onErrorContainer = if (p.dark) Color(0xFFFEE2E2) else Color(0xFF7F1D1D)
    val onError = if (p.dark) Color(0xFF450A0A) else Color.White
    val base = if (p.dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.ink, onPrimary = p.onInk,
        primaryContainer = p.pill, onPrimaryContainer = p.ink,
        secondary = p.ink, onSecondary = p.onInk,
        secondaryContainer = p.line, onSecondaryContainer = p.ink,
        tertiary = Accent, onTertiary = Ink,
        background = p.bg, onBackground = p.ink,
        surface = p.panel, onSurface = p.ink,
        surfaceVariant = p.line, onSurfaceVariant = p.muted,
        surfaceContainerLowest = p.panel, surfaceContainerLow = p.panel, surfaceContainer = p.panel,
        surfaceContainerHigh = p.pill, surfaceContainerHighest = p.line,
        outline = p.stroke, outlineVariant = p.line,
        error = error, onError = onError, errorContainer = errorContainer, onErrorContainer = onErrorContainer,
    )
}

@Composable
fun DevManagerTheme(
    palette: Palette = Palettes.White,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalSpacing provides Spacing(),
        LocalElevation provides Elevation(),
        LocalExtraColors provides palette.extra,
        // Text and icons without an explicit color default to black otherwise, which is wrong on dark palettes.
        LocalContentColor provides palette.ink,
    ) {
        MaterialTheme(colorScheme = schemeOf(palette), typography = appTypography(
            arabic = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "ar",
            claude = palette.id.startsWith("claude"),
        ), shapes = AppShapes, content = content)
    }
}

@Composable
fun appBackgroundBrush(): Brush = SolidColor(LocalPalette.current.bg)

@Composable
fun panelBrush(): Brush = SolidColor(LocalPalette.current.panel)

object AppTheme {
    val palette: Palette @Composable get() = LocalPalette.current
    val spacing: Spacing @Composable get() = LocalSpacing.current
    val elevation: Elevation @Composable get() = LocalElevation.current
    val extra: ExtraColors @Composable get() = LocalExtraColors.current
}

/** Role names a user can recolor in the design system page. */
val ColorRoles = listOf("bg", "panel", "bar", "ink", "accent")

/** Applies user-chosen colors (role to color) over a palette; the text color on `ink` is picked for contrast. */
fun Palette.withOverrides(colors: Map<String, Color>): Palette {
    if (colors.isEmpty()) return this
    val newInk = colors["ink"] ?: ink
    return copy(
        bg = colors["bg"] ?: bg,
        panel = colors["panel"] ?: panel,
        ink = newInk,
        onInk = if (colors.containsKey("ink")) {
            if (newInk.luminance() > 0.5f) Color(0xFF141416) else Color.White
        } else {
            onInk
        },
        accent = colors["accent"] ?: accent,
        bar = colors["bar"] ?: bar,
    )
}

fun Palette.colorOf(role: String): Color = when (role) {
    "bg" -> bg
    "panel" -> panel
    "ink" -> ink
    "bar" -> bar
    else -> accent
}

/** Parses "#RRGGBB" or "RRGGBB"; null when the text is not a valid color. */
fun parseHexColor(text: String?): Color? {
    val hex = text?.trim()?.removePrefix("#") ?: return null
    if (hex.length != 6) return null
    val value = hex.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or value)
}
