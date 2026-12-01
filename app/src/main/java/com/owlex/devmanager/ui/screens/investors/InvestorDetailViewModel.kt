package com.owlex.devmanager.ui.screens.investors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.repository.InvestorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class InvestorDetailViewModel @Inject constructor(private val repo: InvestorRepository) : ViewModel() {
    /** The live account of one investor; null once they are deleted. */
    fun account(id: Long): Flow<InvestorAccount?> = repo.observeAccounts().map { list -> list.firstOrNull { it.investor.id == id } }

    fun pay(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.pay(id, cents) }
    }

    fun repay(id: Long, cents: Long) {
        if (cents > 0) viewModelScope.launch { repo.repay(id, cents) }
    }

    suspend fun history(id: Long) = repo.history(id)
}
