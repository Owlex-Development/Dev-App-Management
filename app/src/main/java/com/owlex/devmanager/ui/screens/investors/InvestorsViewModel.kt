package com.owlex.devmanager.ui.screens.investors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.repository.InvestorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvestorsUiState(
    /** Every investor with their linked products and money, narrowed by the search text. */
    val accounts: List<InvestorAccount> = emptyList(),
    val hasInvestors: Boolean = false,
)

@HiltViewModel
class InvestorsViewModel @Inject constructor(private val repo: InvestorRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<InvestorsUiState> = combine(repo.observeAccounts(), query) { all, q ->
        val text = q.trim()
        InvestorsUiState(
            accounts = if (text.isEmpty()) all else all.filter {
                it.investor.name.contains(text, ignoreCase = true) || it.investor.phone?.contains(text) == true ||
                    it.products.any { p -> p.name.contains(text, ignoreCase = true) }
            },
            hasInvestors = all.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InvestorsUiState())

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

    fun pay(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.pay(id, cents) }
    }

    fun repay(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.repay(id, cents) }
    }

    suspend fun history(id: Long) = repo.history(id)
}
