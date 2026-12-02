package com.owlex.devmanager.ui.screens.logs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.theme.AppTheme

/** The log page: one selectable text with the device summary, the app log and the system log. */
@Composable
fun LogsScreen(modifier: Modifier = Modifier, vm: LogsViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current
    val sp = AppTheme.spacing
    val p = AppTheme.palette
    val inset = LocalBottomBarInset.current
    val scroll = rememberScrollState()
    val tooLarge = stringResource(R.string.logs_too_large)
    val truncated = stringResource(R.string.logs_truncated, LogShownChars / 1000)
    val loading = stringResource(R.string.logs_loading)

    val shown = when {
        state.loading -> loading
        state.report.length > LogShownChars -> truncated + state.report.takeLast(LogShownChars)
        else -> state.report
    }
    // Like a terminal: open at the newest line.
    LaunchedEffect(shown) { scroll.scrollTo(scroll.maxValue) }

    fun copyAll() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val report = state.report
        try {
            clipboard.setPrimaryClip(ClipData.newPlainText("Owlex Manager log", report))
            Toast.makeText(context, context.getString(R.string.logs_copied_lines, report.count { it == '\n' }), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // The clipboard has a size limit.
            clipboard.setPrimaryClip(ClipData.newPlainText("Owlex Manager log", report.takeLast(LogFallbackChars)))
            Toast.makeText(context, tooLarge, Toast.LENGTH_LONG).show()
        }
    }

    Column(modifier.fillMaxSize().padding(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.md)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            AppButton(stringResource(R.string.logs_copy_all), onClick = ::copyAll, modifier = Modifier.weight(1f), enabled = !state.loading)
            AppOutlinedButton(stringResource(R.string.logs_refresh), onClick = vm::load, modifier = Modifier.weight(1f))
            AppOutlinedButton(stringResource(R.string.logs_clear), onClick = vm::clear, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(sp.md))
        SelectionContainer(Modifier.weight(1f).fillMaxWidth().clip(MaterialTheme.shapes.medium).background(p.panel)) {
            Text(
                shown,
                modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(10.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                color = p.ink,
            )
        }
    }
}
