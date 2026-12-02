package com.owlex.devmanager.ui.screens.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.data.local.AppLogEntity
import com.owlex.devmanager.data.local.LogDao
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Level filter; [level] is null for "all". */
enum class LogFilter(val level: String?) { ALL(null), INFO("INFO"), WARN("WARN"), ERROR("ERROR") }

data class LogsUiState(
    val filter: LogFilter = LogFilter.ALL,
    val logs: List<AppLogEntity> = emptyList(),
    val total: Int = 0,
)

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US)

/** "2026-12-02 10:44:21 [ERROR] Tag: message" - the text that is copied. */
fun formatLogLine(log: AppLogEntity): String =
    "${TimeFormat.format(Instant.ofEpochMilli(log.createdAt).atZone(ZoneId.systemDefault()))} [${log.level}] ${log.tag}: ${log.message}"

@HiltViewModel
class LogsViewModel @Inject constructor(private val dao: LogDao) : ViewModel() {
    private val filter = MutableStateFlow(LogFilter.ALL)

    val uiState: StateFlow<LogsUiState> = combine(filter, dao.observeAll()) { f, all ->
        LogsUiState(f, all.filter { f.level == null || it.level == f.level }, all.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LogsUiState())

    fun setFilter(value: LogFilter) { filter.value = value }

    fun delete(id: Long) { viewModelScope.launch { dao.delete(id) } }

    fun clear() { viewModelScope.launch { dao.clear() } }
}
