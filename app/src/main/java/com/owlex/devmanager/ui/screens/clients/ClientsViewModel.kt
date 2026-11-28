package com.owlex.devmanager.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.ClientAccount
import com.owlex.devmanager.domain.model.ClientHistoryEntry
import com.owlex.devmanager.domain.repository.ClientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClientsUiState(
    /** Every client with the money they owe, narrowed by the search text. */
    val accounts: List<ClientAccount> = emptyList(),
    val hasClients: Boolean = false,
)

@HiltViewModel
class ClientsViewModel @Inject constructor(private val repo: ClientRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<ClientsUiState> = combine(repo.observeAccounts(), query) { all, q ->
        val text = q.trim()
        ClientsUiState(
            accounts = if (text.isEmpty()) all else all.filter {
                it.client.name.contains(text, ignoreCase = true) || it.client.phone?.contains(text) == true
            },
            hasClients = all.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClientsUiState())

    fun setQuery(text: String) = query.update { text }

    fun add(name: String, phone: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { repo.add(clean, phone.trim().ifEmpty { null }) }
    }

    fun update(id: Long, name: String, phone: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch { repo.update(id, clean, phone.trim().ifEmpty { null }) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repo.delete(id) }
    }

    fun receivePayment(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.receivePayment(id, cents) }
    }

    fun addDebt(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.addDebt(id, cents) }
    }

    suspend fun statement(id: Long) = repo.statement(id)

    /** Sales and account entries of one client mixed together, newest first. */
    suspend fun history(id: Long): List<ClientHistoryEntry> {
        val all = repo.statement(id, limit = 1000)
        return (all.sales.map { ClientHistoryEntry.Sale(it) } + all.entries.map { ClientHistoryEntry.Entry(it) })
            .sortedByDescending { it.dateMillis }
    }
}
