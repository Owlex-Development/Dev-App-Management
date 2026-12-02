package com.owlex.devmanager.ui.screens

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import com.owlex.devmanager.ui.components.Reveal
import com.owlex.devmanager.ui.screens.suppliers.CountryCodeKey
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.MaterialTheme
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.BuildConfig
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDivider
import com.owlex.devmanager.ui.components.AppListItem
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.update.UpdateState
import com.owlex.devmanager.update.UpdateViewModel

@Composable
fun SettingsScreen(
    updateVm: UpdateViewModel,
    onOpenDesignSystem: () -> Unit,
    onOpenLogs: () -> Unit,
    modifier: Modifier = Modifier,
    demoVm: DemoViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
) {
    val demoState by demoVm.state.collectAsState()
    val clearState by demoVm.clearState.collectAsState()
    var showDeleteDemo by rememberSaveable { mutableStateOf(false) }
    var showLanguage by rememberSaveable { mutableStateOf(false) }
    val language = com.owlex.devmanager.LocaleHelper.saved(androidx.compose.ui.platform.LocalContext.current)
    val sp = AppTheme.spacing
    val state by updateVm.state.collectAsState()
    val status = when (val s = state) {
        UpdateState.Idle -> stringResource(R.string.update_check_sub)
        UpdateState.Checking -> stringResource(R.string.update_checking)
        UpdateState.UpToDate -> stringResource(R.string.update_uptodate)
        is UpdateState.Available -> stringResource(R.string.update_available_msg, s.info.versionName)
        is UpdateState.Downloading -> stringResource(R.string.update_downloading)
        is UpdateState.Ready -> stringResource(R.string.update_ready)
        is UpdateState.Error -> stringResource(R.string.update_error, s.message)
    }
    var showNotes by rememberSaveable { mutableStateOf(false) }
    var showCountry by rememberSaveable { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE) }
    var countryCode by remember { mutableStateOf(prefs.getString(CountryCodeKey, "").orEmpty()) }
    val notes by updateVm.notes.collectAsState()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    Reveal(entered, 0, modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        SettingsSection(stringResource(R.string.settings_section_general)) {
            AppListItem(
                stringResource(R.string.settings_language),
                subtitle = stringResource(
                    when (language) { "en" -> R.string.language_en; "ar" -> R.string.language_ar; else -> R.string.language_system },
                ),
                leadingIcon = R.drawable.ix_linear_global,
                onClick = { showLanguage = true },
            )
            AppDivider()
            AppListItem(
                stringResource(R.string.settings_country_code),
                subtitle = countryCode.ifEmpty { stringResource(R.string.settings_country_code_sub) },
                leadingIcon = R.drawable.ix_linear_message,
                onClick = { showCountry = true },
            )
        }
        SettingsSection(stringResource(R.string.settings_section_appearance)) {
            AppListItem(
                stringResource(R.string.settings_design_system),
                subtitle = stringResource(R.string.settings_design_system_sub),
                leadingIcon = R.drawable.ix_linear_color_swatch,
                onClick = onOpenDesignSystem,
            )
        }
        SettingsSection(stringResource(R.string.settings_section_diagnostics)) {
            AppListItem(
                stringResource(R.string.page_logs),
                subtitle = stringResource(R.string.settings_logs_sub),
                leadingIcon = R.drawable.ix_linear_document_text,
                onClick = onOpenLogs,
            )
        }
        SettingsSection(stringResource(R.string.settings_section_updates)) {
            AppListItem(
                stringResource(R.string.update_check),
                subtitle = status,
                leadingIcon = R.drawable.ix_linear_arrow_up,
                onClick = { updateVm.check() },
            )
            AppDivider()
            AppListItem(
                stringResource(R.string.settings_version),
                subtitle = BuildConfig.VERSION_NAME,
                leadingIcon = R.drawable.ix_linear_receipt_text,
                onClick = { showNotes = true; updateVm.loadNotes() },
            )
        }
        SettingsSection(stringResource(R.string.settings_section_data)) {
            AppListItem(
                stringResource(R.string.settings_demo),
                subtitle = stringResource(
                    when (demoState) {
                        DemoState.IDLE -> R.string.settings_demo_sub
                        DemoState.LOADING -> R.string.settings_demo_loading
                        DemoState.DONE -> R.string.settings_demo_done
                        DemoState.ALREADY -> R.string.settings_demo_already
                    },
                ),
                leadingIcon = R.drawable.ix_linear_receipt_2,
                onClick = { demoVm.load() },
            )
            AppDivider()
            AppListItem(
                stringResource(R.string.settings_demo_delete),
                subtitle = stringResource(
                    when (clearState) {
                        DemoClearState.IDLE -> R.string.settings_demo_delete_sub
                        DemoClearState.CLEARING -> R.string.settings_demo_deleting
                        DemoClearState.CLEARED -> R.string.settings_demo_deleted
                    },
                ),
                leadingIcon = R.drawable.ix_linear_trash,
                onClick = { showDeleteDemo = true },
            )
        }
    }
    }
    if (showLanguage) {
        val codes = listOf("", "en", "ar")
        var choice by remember { mutableStateOf(codes.indexOf(language).coerceAtLeast(0)) }
        val ctx = androidx.compose.ui.platform.LocalContext.current
        AppDialog(
            title = stringResource(R.string.settings_language_title),
            onDismissRequest = { showLanguage = false },
            confirmText = stringResource(R.string.common_ok),
            onConfirm = { showLanguage = false; com.owlex.devmanager.LocaleHelper.apply(ctx, codes[choice]) },
            dismissText = stringResource(R.string.common_cancel),
        ) {
            com.owlex.devmanager.ui.components.AppSegmented(
                listOf(stringResource(R.string.language_system), stringResource(R.string.language_en), stringResource(R.string.language_ar)),
                choice, { choice = it },
            )
        }
    }
    if (showDeleteDemo) {
        AppDialog(
            title = stringResource(R.string.settings_demo_delete_title),
            onDismissRequest = { showDeleteDemo = false },
            confirmText = stringResource(R.string.sup_delete),
            onConfirm = { demoVm.clear(); showDeleteDemo = false },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.settings_demo_delete_message)) }
    }
    if (showCountry) {
        var draft by remember { mutableStateOf(countryCode) }
        AppDialog(
            title = stringResource(R.string.settings_country_code),
            onDismissRequest = { showCountry = false },
            confirmText = stringResource(R.string.common_ok),
            onConfirm = {
                countryCode = draft.filter { it.isDigit() }
                prefs.edit().putString(CountryCodeKey, countryCode).apply()
                showCountry = false
            },
            dismissText = stringResource(R.string.common_cancel),
        ) {
            com.owlex.devmanager.ui.components.AppField(
                draft, { draft = it }, stringResource(R.string.settings_country_code_field),
                supportingText = stringResource(R.string.settings_country_code_hint),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
            )
        }
    }
    if (showNotes) {
        AppDialog(
            title = stringResource(R.string.update_whats_new),
            onDismissRequest = { showNotes = false },
            confirmText = stringResource(R.string.common_ok),
            onConfirm = { showNotes = false },
        ) {
            Text(
                when {
                    notes == null -> stringResource(R.string.notes_loading)
                    notes.isNullOrBlank() -> stringResource(R.string.notes_none)
                    else -> notes.orEmpty().trim()
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** A titled group of settings rows inside one card. */
@Composable
private fun SettingsSection(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    androidx.compose.foundation.layout.Column {
        androidx.compose.material3.Text(
            title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = AppTheme.palette.muted,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        AppCard(Modifier.fillMaxWidth(), content = content)
    }
}
