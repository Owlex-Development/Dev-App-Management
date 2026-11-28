package com.owlex.devmanager.ui.screens

import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.AppField
import androidx.compose.runtime.remember
import androidx.compose.foundation.border
import com.owlex.devmanager.ui.theme.parseHexColor
import com.owlex.devmanager.ui.theme.colorOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.*
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.Palettes
import kotlinx.coroutines.launch

@Composable
fun GalleryScreen(
    themeId: String,
    onThemeChange: (String) -> Unit,
    colorOverrides: Map<String, String?>,
    onColorChange: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val paletteIdx = Palettes.all.indexOfFirst { it.id == themeId }.coerceAtLeast(0)
    run {
        val p = AppTheme.palette
        val sp = AppTheme.spacing
        val snack = rememberAppSnackbarState()
        val scope = rememberCoroutineScope()
        val snackMsg = stringResource(R.string.gal_snack_msg)
        val snackAction = stringResource(R.string.gal_snack_action)
        Box(modifier.fillMaxSize().background(p.bg)) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.padding(horizontal = sp.md)) {
                    AppDropdown(
                        options = Palettes.all.map { stringResource(it.name) },
                        selectedIndex = paletteIdx, onSelect = { onThemeChange(Palettes.all[it].id) },
                        placeholder = stringResource(R.string.gal_palette),
                    )
                }
                GalleryBody(
                    themeId = themeId, colorOverrides = colorOverrides, onColorChange = onColorChange,
                    onShowSnackbar = {
                        scope.launch {
                            snack.showSnackbar(AppSnackbarVisuals(snackMsg, snackAction, withDismissAction = true, type = StatusType.Success))
                        }
                    },
                )
            }
            AppSnackbarHost(snack, Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** Wraps an element with a small caption (number + component name) so it can be referenced by name. */
@Composable
private fun Named(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppTheme.palette.muted)
        content()
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(AppTheme.spacing.md))
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) { content() }
    }
}

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun GalleryBody(
    themeId: String,
    colorOverrides: Map<String, String?>,
    onColorChange: (String, String?) -> Unit,
    onShowSnackbar: () -> Unit,
) {
    val sp = AppTheme.spacing
    var text by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var sw by rememberSaveable { mutableStateOf(true) }
    var cb by rememberSaveable { mutableStateOf(true) }
    var radio by rememberSaveable { mutableIntStateOf(0) }
    var slider by rememberSaveable { mutableFloatStateOf(0.4f) }
    var seg by rememberSaveable { mutableIntStateOf(0) }
    var drop by rememberSaveable { mutableIntStateOf(-1) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var acc by rememberSaveable { mutableStateOf(false) }
    var barSel by rememberSaveable { mutableIntStateOf(2) }
    var trendRange by rememberSaveable { mutableIntStateOf(0) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf(false) }
    var banner by rememberSaveable { mutableStateOf(true) }
    val opts = listOf(stringResource(R.string.gal_opt_a), stringResource(R.string.gal_opt_b), stringResource(R.string.gal_opt_c))
    val days = listOf(R.string.gal_day_1, R.string.gal_day_2, R.string.gal_day_3, R.string.gal_day_4, R.string.gal_day_5).map { stringResource(it) }
    val colors = chartColors()
    val line = listOf(3.1f, 3.6f, 3.3f, 4.2f, 5.0f, 4.6f, 5.8f, 6.4f, 6.1f)

    val inset = LocalBottomBarInset.current
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = sp.md, bottom = sp.md + inset),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        item {
            Section(stringResource(R.string.gal_sec_colors)) {
                Text(stringResource(R.string.gal_colors_hint), style = MaterialTheme.typography.bodySmall, color = AppTheme.palette.muted)
                com.owlex.devmanager.ui.theme.ColorRoles.forEach { role ->
                    ColorRoleRow(themeId, role, colorOverrides[role]) { onColorChange(role, it) }
                }
                AppOutlinedButton(
                    stringResource(R.string.gal_colors_reset),
                    {
                        com.owlex.devmanager.ui.theme.ColorRoles.forEach { onColorChange(it, null) }
                    },
                    Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_buttons)) {
                Named("1.1 AppButton + AppOutlinedButton") {
                Row(horizontalArrangement = Arrangement.spacedBy(sp.md)) {
                    AppButton(stringResource(R.string.btn_primary), {}, Modifier.weight(1f))
                    AppOutlinedButton(stringResource(R.string.btn_outlined), {}, Modifier.weight(1f))
                }
                }
                Named("1.2 AppButton (disabled)") { AppButton(stringResource(R.string.gal_btn_disabled), {}, Modifier.fillMaxWidth(), enabled = false) }
                Named("1.3 StatusChip + AppBadge") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(sp.sm), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
                    StatusChip(stringResource(R.string.chip_success), StatusType.Success)
                    StatusChip(stringResource(R.string.chip_warning), StatusType.Warning)
                    StatusChip(stringResource(R.string.chip_info), StatusType.Info)
                    StatusChip(stringResource(R.string.chip_error), StatusType.Error)
                    AppBadge("3")
                }
                }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_fields)) {
                Named("2.1 AppTextField") { AppTextField(text, { text = it }, stringResource(R.string.gal_name)) }
                Named("2.2 AppSearchField") { AppSearchField(search, { search = it }, stringResource(R.string.gal_search)) }
                Named("2.3 AppPasswordField") { AppPasswordField(pass, { pass = it }, stringResource(R.string.gal_password)) }
                Named("2.4 AppTextArea") { AppTextArea(notes, { notes = it }, stringResource(R.string.gal_notes)) }
                Named("2.5 AppTextField (error)") { AppTextField("", {}, stringResource(R.string.gal_name), isError = true, supportingText = stringResource(R.string.gal_required)) }
                Named("2.6 AppField (disabled)") { AppField("", {}, stringResource(R.string.gal_disabled), enabled = false) }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_select)) {
                Named("3.1 AppSwitch") { AppSwitch(sw, { sw = it }, Modifier.fillMaxWidth(), label = stringResource(R.string.gal_notifications)) }
                Named("3.2 AppSwitch (disabled)") { AppSwitch(true, null, Modifier.fillMaxWidth(), enabled = false, label = stringResource(R.string.gal_disabled)) }
                Named("3.3 AppCheckbox") { AppCheckbox(cb, { cb = it }, Modifier.fillMaxWidth(), label = stringResource(R.string.gal_remember)) }
                Named("3.4 AppCheckbox (indeterminate)") { AppCheckbox(false, {}, Modifier.fillMaxWidth(), indeterminate = true, label = stringResource(R.string.gal_opt_c)) }
                Named("3.5 AppRadio / AppRadioGroup") { AppRadioGroup(opts, radio, { radio = it }) }
                Named("3.6 AppSlider") { AppSlider(slider, { slider = it }, label = stringResource(R.string.gal_volume), valueText = "${(slider * 100).toInt()}%") }
                Named("3.7 AppSegmented") {
                AppSegmented(
                    listOf(stringResource(R.string.gal_seg_day), stringResource(R.string.gal_seg_week), stringResource(R.string.gal_seg_month)),
                    seg, { seg = it },
                )
                }
                Named("3.8 AppDropdown") { AppDropdown(opts, drop, { drop = it }, stringResource(R.string.gal_choose)) }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_content)) {
                Named("4.1 AppListItem (icon)") {
                AppListItem(
                    stringResource(R.string.gal_item_title), subtitle = stringResource(R.string.gal_item_sub),
                    leadingIcon = R.drawable.ix_linear_task_square, onClick = {},
                )
                }
                AppDivider()
                Named("4.2 AppListItem (avatar + badge)") {
                AppListItem(
                    stringResource(R.string.gal_person), subtitle = stringResource(R.string.gal_item_sub),
                    leading = { AppAvatar(stringResource(R.string.gal_person)) },
                    trailing = { AppBadge("2") },
                )
                }
                AppDivider()
                Named("4.3 AppTabs") { AppTabs(listOf(stringResource(R.string.gal_tab_one), stringResource(R.string.gal_tab_two), stringResource(R.string.gal_tab_three)), tab, { tab = it }) }
                Named("4.4 AppAccordion") {
                AppAccordion(stringResource(R.string.gal_acc_title), acc, { acc = !acc }) {
                    Text(stringResource(R.string.gal_acc_body), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
                }
                }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_progress)) {
                Named("5.1 AppLinearProgress") { AppLinearProgress(0.65f) }
                Named("5.2 AppLinearProgress (indeterminate)") { AppLinearProgress(null) }
                Named("5.3 AppCircularProgress") {
                Row(horizontalArrangement = Arrangement.spacedBy(sp.lg), verticalAlignment = Alignment.CenterVertically) {
                    AppCircularProgress(0.65f)
                    AppCircularProgress(null)
                }
                }
                Named("5.4 SkeletonListItem") { SkeletonListItem() }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_feedback)) {
                Named("6.1 AppBanner (success)") { if (banner) AppBanner(stringResource(R.string.gal_banner_success), StatusType.Success, onDismiss = { banner = false }) }
                Named("6.2 AppBanner (warning)") { AppBanner(stringResource(R.string.gal_banner_warning), StatusType.Warning) }
                Named("6.3 AppBanner (info + action)") { AppBanner(stringResource(R.string.gal_banner_info), StatusType.Info, actionText = stringResource(R.string.gal_ok), onAction = {}) }
                Named("6.4 AppBanner (error)") { AppBanner(stringResource(R.string.gal_banner_error), StatusType.Error) }
                Named("6.5 AppSnackbar / AppBottomSheet / AppDialog triggers") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(sp.sm), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
                    AppOutlinedButton(stringResource(R.string.gal_show_snackbar), onShowSnackbar)
                    AppOutlinedButton(stringResource(R.string.gal_show_sheet), { sheet = true })
                    AppOutlinedButton(stringResource(R.string.gal_show_dialog), { dialog = true })
                }
                }
                Named("6.6 AppTooltip") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                    AppTooltip(stringResource(R.string.gal_tooltip_text)) {
                        Icon(painterResource(R.drawable.ix_linear_add), stringResource(R.string.gal_tooltip_text), Modifier.size(IconSize.lg))
                    }
                    Text(stringResource(R.string.gal_tooltip_hint), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
                }
                }
                Named("6.7 ErrorState") {
                Box(Modifier.fillMaxWidth().height(240.dp)) {
                    ErrorState(stringResource(R.string.gal_error_title), message = stringResource(R.string.gal_error_msg), retryText = stringResource(R.string.gal_retry), onRetry = {})
                }
                }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_states)) {
                Named("7.1 EmptyState") {
                Box(Modifier.fillMaxWidth().height(260.dp)) {
                    EmptyState(
                        icon = R.drawable.ix_linear_task_square,
                        title = stringResource(R.string.gal_empty_title),
                        message = stringResource(R.string.gal_empty_msg),
                        actionText = stringResource(R.string.gal_empty_action),
                        onAction = {},
                    )
                }
                }
            }
        }
        item {
            Section(stringResource(R.string.gal_sec_charts)) {
                Named("8.1 StatCard (with icon + sparkline)") {
                Row(horizontalArrangement = Arrangement.spacedBy(sp.md)) {
                    Named("8.2 StatCard") { StatCard(stringResource(R.string.gal_stat_title), stringResource(R.string.gal_stat_value), Modifier.weight(1f), stringResource(R.string.gal_stat_delta), true, R.drawable.ix_linear_star, line) }
                }
                }
                StatCard(stringResource(R.string.gal_stat_title2), stringResource(R.string.gal_stat_value2), Modifier.fillMaxWidth(), stringResource(R.string.gal_stat_delta2), false)
                Named("8.3 TrendCard") {
                TrendCard(
                    title = stringResource(R.string.chart_title),
                    value = stringResource(R.string.gal_stat_value),
                    delta = stringResource(R.string.chart_delta, stringResource(R.string.gal_stat_delta)),
                    ranges = listOf(
                        stringResource(R.string.range_1w), stringResource(R.string.range_1m),
                        stringResource(R.string.range_3m), stringResource(R.string.range_1y), stringResource(R.string.range_all),
                    ),
                    selectedRange = trendRange,
                    onRangeSelect = { trendRange = it },
                    series = line,
                )
                }
                Named("8.4 InteractiveLineChart") { InteractiveLineChart(line, Modifier.fillMaxWidth().height(180.dp), labels = days + days.take(4)) }
                Named("8.5 BarChart") { BarChart(listOf(3f, 5f, 4f, 7f, 6f), days, selected = barSel, onSelect = { barSel = it }) }
                Named("8.6 DonutChart + ChartLegend") {
                Row(horizontalArrangement = Arrangement.spacedBy(sp.lg), verticalAlignment = Alignment.CenterVertically) {
                    DonutChart(listOf(DonutSlice(45f, colors[0]), DonutSlice(30f, colors[1]), DonutSlice(25f, colors[2])), size = 120.dp, strokeWidth = 16.dp) {
                        Text("100", style = MaterialTheme.typography.titleLarge)
                    }
                    ChartLegend(
                        listOf(
                            LegendItem(stringResource(R.string.gal_leg_a), colors[0]),
                            LegendItem(stringResource(R.string.gal_leg_b), colors[1]),
                            LegendItem(stringResource(R.string.gal_leg_c), colors[2]),
                        ),
                    )
                }
                }
                Named("8.7 Sparkline") { Sparkline(line, Modifier.fillMaxWidth().height(32.dp)) }
            }
        }
        item { Spacer(Modifier.height(sp.xxxl)) }
    }

    if (sheet) AppBottomSheet(onDismissRequest = { sheet = false }, title = stringResource(R.string.gal_sheet_title)) {
        Text(stringResource(R.string.gal_sheet_body), style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted)
        AppButton(stringResource(R.string.gal_ok), { sheet = false }, Modifier.fillMaxWidth())
    }
    if (dialog) AppDialog(
        title = stringResource(R.string.gal_dialog_title), onDismissRequest = { dialog = false },
        confirmText = stringResource(R.string.gal_ok), onConfirm = { dialog = false },
        dismissText = stringResource(R.string.gal_cancel),
    ) { Text(stringResource(R.string.gal_dialog_body)) }
}

/** One base color: a swatch of the current value and a hex field; a valid hex is applied at once. */
@Composable
private fun ColorRoleRow(themeId: String, role: String, override: String?, onChange: (String?) -> Unit) {
    val p = AppTheme.palette
    val current = p.colorOf(role)
    val currentHex = String.format("#%06X", current.toArgb() and 0xFFFFFF)
    var text by remember(themeId, role, override) { mutableStateOf(override ?: currentHex) }
    val label = stringResource(
        when (role) {
            "bg" -> R.string.color_bg
            "panel" -> R.string.color_panel
            "bar" -> R.string.color_bar
            "ink" -> R.string.color_ink
            else -> R.string.color_accent
        },
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(44.dp)
                .background(current, androidx.compose.foundation.shape.CircleShape)
                .border(1.dp, p.stroke, androidx.compose.foundation.shape.CircleShape),
        )
        AppField(
            value = text,
            onValueChange = {
                text = it
                val color = parseHexColor(it)
                if (color != null) onChange(String.format("#%06X", color.toArgb() and 0xFFFFFF))
            },
            label = label,
            modifier = Modifier.weight(1f),
            isError = parseHexColor(text) == null,
            supportingText = stringResource(R.string.gal_colors_format),
        )
    }
}
