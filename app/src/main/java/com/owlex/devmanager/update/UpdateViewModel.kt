package com.owlex.devmanager.update

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val progress: Float) : UpdateState
    data class Ready(val file: File) : UpdateState
    data class Error(val message: String) : UpdateState
}

@HiltViewModel
class UpdateViewModel @Inject constructor(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    init {
        check(silent = true)
    }

    fun check(silent: Boolean = false) {
        viewModelScope.launch {
            _state.value = if (silent) UpdateState.Idle else UpdateState.Checking
            try {
                val info = UpdateRepository.fetchLatest()
                _state.value = if (info != null && info.versionCode > BuildConfig.VERSION_CODE) {
                    SystemNotifier.notifyUpdate(getApplication(), info.versionName, info.versionCode)
                    UpdateState.Available(info)
                } else if (silent) UpdateState.Idle else UpdateState.UpToDate
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = if (silent) UpdateState.Idle else UpdateState.Error(e.message ?: "error")
            }
        }
    }

    fun download(info: UpdateInfo) {
        viewModelScope.launch {
            _state.value = UpdateState.Downloading(0f)
            try {
                val file = UpdateRepository.download(getApplication(), info) {
                    _state.value = UpdateState.Downloading(it)
                }
                _state.value = UpdateState.Ready(file)
                UpdateRepository.install(getApplication(), file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = UpdateState.Error(e.message ?: "error")
            }
        }
    }

    fun install(file: File) = UpdateRepository.install(getApplication(), file)

    /** Release notes of the latest published update: null while loading, empty when there are none. */
    private val _notes = MutableStateFlow<String?>(null)
    val notes: StateFlow<String?> = _notes.asStateFlow()

    fun loadNotes() {
        _notes.value = null
        viewModelScope.launch {
            _notes.value = try {
                UpdateRepository.fetchLatest()?.notes.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ""
            }
        }
    }

    fun dismiss() {
        _state.value = UpdateState.Idle
    }
}
