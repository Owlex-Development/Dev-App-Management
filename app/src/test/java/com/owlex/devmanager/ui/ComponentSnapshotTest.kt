package com.owlex.devmanager.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.*
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.DevManagerTheme
import com.owlex.devmanager.ui.theme.Palettes
import org.junit.Rule
import org.junit.Test

class ComponentSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.Light.NoActionBar",
        renderingMode = SessionParams.RenderingMode.V_SCROLL,
    )

    private fun shot(name: String, content: @Composable () -> Unit) {
        Palettes.all.forEach { pal ->
            paparazzi.snapshot(name = "${name}_${pal.id}") {
                DevManagerTheme(pal) {
                    Column(
                        Modifier.fillMaxWidth().background(AppTheme.palette.bg).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) { content() }
                }
            }
        }
    }

    private val sample = listOf(3f, 4f, 3.5f, 5f, 6f, 5.5f, 7f)

    @Test fun buttons() = shot("buttons") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton("Primary", {}); AppOutlinedButton("Outlined", {}); AppButton("Disabled", {}, enabled = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusChip("Success", StatusType.Success); StatusChip("Warning", StatusType.Warning)
            StatusChip("Info", StatusType.Info); StatusChip("Error", StatusType.Error); AppBadge("3")
        }
    }

    @Test fun fields() = shot("fields") {
        AppTextField("", {}, "Name")
        AppSearchField("query", {}, "Search")
        AppPasswordField("secret", {}, "Password")
        AppTextArea("", {}, "Notes")
        AppTextField("", {}, "Name", isError = true, supportingText = "Required field")
        AppField("", {}, "Disabled", enabled = false)
    }

    @Test fun selection() = shot("selection") {
        AppSwitch(true, {}, Modifier.fillMaxWidth(), label = "On")
        AppSwitch(false, {}, Modifier.fillMaxWidth(), label = "Off")
        AppCheckbox(true, {}, Modifier.fillMaxWidth(), label = "Checked")
        AppCheckbox(false, {}, Modifier.fillMaxWidth(), label = "Unchecked")
        AppRadioGroup(listOf("A", "B", "C"), 1, {})
        AppSlider(0.4f, {}, label = "Volume", valueText = "40%")
        AppSegmented(listOf("Day", "Week", "Month"), 1, {})
        AppDropdown(listOf("A", "B"), 0, {}, "Choose")
    }

    @Test fun content() = shot("content") {
        AppCard(Modifier.fillMaxWidth()) {
            AppListItem("Project update", subtitle = "Updated two hours ago", leadingIcon = R.drawable.ix_linear_task_square, onClick = {})
            AppDivider()
            AppListItem("Yacoub Dev", leading = { AppAvatar("Yacoub Dev") }, trailing = { AppBadge("2") })
        }
        AppTabs(listOf("Overview", "Activity", "Files"), 0, {})
        AppAccordion("Details", true, {}) { Text("Expanded content") }
        AppAccordion("Collapsed", false, {}) { Text("Hidden") }
    }

    @Test fun progress() = shot("progress") {
        AppLinearProgress(0.65f)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { AppCircularProgress(0.65f) }
    }

    @Test fun feedback() = shot("feedback") {
        AppBanner("Saved successfully", StatusType.Success, onDismiss = {})
        AppBanner("Check your connection", StatusType.Warning, title = "Heads up")
        AppBanner("A new version is available", StatusType.Info, actionText = "Update", onAction = {})
        AppBanner("Upload failed", StatusType.Error)
    }

    @Test fun charts() = shot("charts") {
        StatCard("Revenue", "$12,480", delta = "+8.2%", sparkline = sample)
        BarChart(listOf(3f, 5f, 4f, 7f, 6f), listOf("Mon", "Tue", "Wed", "Thu", "Fri"), selected = 3, onSelect = {})
        ChartLegend(chartColors().take(3).mapIndexed { i, c -> LegendItem("Series ${i + 1}", c) })
        Sparkline(sample, Modifier.fillMaxWidth().height(32.dp))
    }
}
