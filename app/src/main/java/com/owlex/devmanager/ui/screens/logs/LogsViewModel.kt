package com.owlex.devmanager.ui.screens.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.data.log.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The complete report; [loading] is true while it is being built. */
data class LogsUiState(val report: String = "", val loading: Boolean = true)

@HiltViewModel
class LogsViewModel @Inject constructor(private val logger: AppLogger) : ViewModel() {
    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState

    init { load() }

    fun load() {
        _uiState.value = _uiState.value.copy(loading = true)
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) { logger.buildReport() }
            _uiState.value = LogsUiState(report, loading = false)
        }
    }

    fun clear() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { logger.clear() }
            load()
        }
    }
}

/** How much of the report is drawn; a very long text makes the view slow, copying always takes it all. */
const val LogShownChars = 200_000

/** Used when the whole report is too large for the clipboard: the newest part matters most. */
const val LogFallbackChars = 400_000
