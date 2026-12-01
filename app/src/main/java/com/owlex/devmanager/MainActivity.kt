package com.owlex.devmanager

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import com.owlex.devmanager.ui.AppRoot
import com.owlex.devmanager.ui.theme.DevManagerTheme
import com.owlex.devmanager.ui.theme.ColorRoles
import com.owlex.devmanager.ui.theme.Palettes
import com.owlex.devmanager.ui.theme.parseHexColor
import com.owlex.devmanager.ui.theme.withOverrides

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            var themeId by rememberSaveable { mutableStateOf(prefs.getString("theme", "sky") ?: "sky") }
            // User color overrides are stored per palette: "ov_<palette>_<role>" holds a #RRGGBB value.
            var overrides by remember { mutableStateOf(prefs.all.filterKeys { it.startsWith("ov_") }.mapValues { it.value.toString() }) }
            val roleColors = ColorRoles.mapNotNull { role ->
                parseHexColor(overrides["ov_${themeId}_$role"])?.let { role to it }
            }.toMap()
            val palette = Palettes.byId(themeId).withOverrides(roleColors)
            SideEffect {
                val style = if (palette.dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                // Keep the system navigation bar fully ours (no automatic translucent scrim).
                if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
            }
            DevManagerTheme(palette) {
                AppRoot(
                    themeId = themeId,
                    colorOverrides = ColorRoles.associateWith { overrides["ov_${themeId}_$it"] },
                    onColorChange = { role, hex ->
                        val key = "ov_${themeId}_$role"
                        if (hex == null) prefs.edit().remove(key).apply() else prefs.edit().putString(key, hex).apply()
                        overrides = if (hex == null) overrides - key else overrides + (key to hex)
                    },
                    onThemeChange = {
                        themeId = it
                        prefs.edit().putString("theme", it).apply()
                    },
                )
            }
        }
    }
}
