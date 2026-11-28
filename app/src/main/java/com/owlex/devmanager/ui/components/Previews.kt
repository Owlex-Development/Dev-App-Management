package com.owlex.devmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.DevManagerTheme
import com.owlex.devmanager.ui.theme.Palette
import com.owlex.devmanager.ui.theme.Palettes

/** Wraps previews in the theme with a flat background. */
@Composable
private fun PreviewBox(palette: Palette = Palettes.Sky, content: @Composable () -> Unit) {
    DevManagerTheme(palette) {
        Column(Modifier.background(AppTheme.palette.bg).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

private val sample = listOf(3f, 4f, 3.5f, 5f, 6f, 5.5f, 7f)

@Preview(showBackground = true) @Composable private fun PreviewButtons() = PreviewBox {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppButton("Primary", {}); AppOutlinedButton("Outlined", {}); AppButton("Disabled", {}, enabled = false)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusChip("Success", StatusType.Success); StatusChip("Warning", StatusType.Warning)
        StatusChip("Info", StatusType.Info); StatusChip("Error", StatusType.Error); AppBadge("3")
    }
}

@Preview(showBackground = true) @Composable private fun PreviewFields() = PreviewBox {
    AppTextField("", {}, "Name")
    AppSearchField("query", {}, "Search")
    AppPasswordField("secret", {}, "Password")
    AppTextArea("", {}, "Notes")
    AppTextField("", {}, "Name", isError = true, supportingText = "Required field")
    AppField("", {}, "Disabled", enabled = false)
}

@Preview(showBackground = true) @Composable private fun PreviewSelection() = PreviewBox {
    AppSwitch(true, {}, Modifier.fillMaxWidth(), label = "Notifications")
    AppSwitch(false, {}, Modifier.fillMaxWidth(), label = "Off")
    AppCheckbox(true, {}, Modifier.fillMaxWidth(), label = "Checked")
    AppCheckbox(false, {}, Modifier.fillMaxWidth(), indeterminate = true, label = "Indeterminate")
    AppRadioGroup(listOf("A", "B", "C"), 1, {})
    AppSlider(0.4f, {}, label = "Volume", valueText = "40%")
    AppSegmented(listOf("Day", "Week", "Month"), 1, {})
    AppDropdown(listOf("A", "B"), -1, {}, "Choose")
}

@Preview(showBackground = true) @Composable private fun PreviewContent() = PreviewBox {
    AppCard(Modifier.fillMaxWidth()) {
        AppListItem("Project update", subtitle = "Updated two hours ago", leadingIcon = R.drawable.ix_linear_task_square, onClick = {})
        AppDivider()
        AppListItem("Yacoub Dev", leading = { AppAvatar("Yacoub Dev") }, trailing = { AppBadge("2") })
    }
    AppTabs(listOf("Overview", "Activity", "Files"), 0, {})
    AppAccordion("Details", true, {}) { androidx.compose.material3.Text("Expanded content") }
}

@Preview(showBackground = true) @Composable private fun PreviewProgress() = PreviewBox {
    AppLinearProgress(0.65f)
    AppLinearProgress(null)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { AppCircularProgress(0.65f); AppCircularProgress(null) }
    SkeletonListItem()
}

@Preview(showBackground = true) @Composable private fun PreviewFeedback() = PreviewBox {
    AppBanner("Saved successfully", StatusType.Success, onDismiss = {})
    AppBanner("Check your connection", StatusType.Warning, title = "Heads up")
    AppBanner("A new version is available", StatusType.Info, actionText = "Update", onAction = {})
    AppBanner("Upload failed", StatusType.Error)
}

@Preview(showBackground = true, heightDp = 360) @Composable private fun PreviewErrorState() = PreviewBox {
    ErrorState("Something went wrong", message = "Could not load the data.", retryText = "Try again", onRetry = {})
}

@Preview(showBackground = true) @Composable private fun PreviewCharts() = PreviewBox {
    StatCard("Revenue", "$12,480", delta = "+8.2%", sparkline = sample)
    InteractiveLineChart(sample, Modifier.fillMaxWidth().height(160.dp))
    BarChart(listOf(3f, 5f, 4f, 7f, 6f), listOf("Mon", "Tue", "Wed", "Thu", "Fri"), selected = 3, onSelect = {})
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        val c = chartColors()
        DonutChart(listOf(DonutSlice(45f, c[0]), DonutSlice(30f, c[1]), DonutSlice(25f, c[2])), size = 100.dp, strokeWidth = 14.dp)
        ChartLegend(listOf(LegendItem("Sales", c[0]), LegendItem("Returns", c[1]), LegendItem("Other", c[2])))
    }
    Sparkline(sample, Modifier.fillMaxWidth().height(32.dp))
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11) @Composable private fun PreviewDark() = PreviewBox(Palettes.Dark) {
    AppButton("Primary", {}); AppTextField("", {}, "Name"); AppSwitch(true, {}, label = "Switch")
    AppBanner("Saved", StatusType.Success)
}
