package com.owlex.devmanager.domain.repository

import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorHistoryRecord
import kotlinx.coroutines.flow.Flow

interface InvestorRepository {
    fun observeAccounts(): Flow<List<InvestorAccount>>
    suspend fun add(name: String, phone: String?): Long
    suspend fun update(id: Long, name: String, phone: String?)
    /** Deletes the investor and their payments; their products stay and simply lose the investor. */
    suspend fun delete(id: Long)
    /** The shop pays the investor part of the sales money held for them. */
    suspend fun pay(id: Long, amountCents: Long)
    /** The investor repays the shop for purchases it paid on their behalf. */
    suspend fun repay(id: Long, amountCents: Long)
    /** Payouts, purchase debts and repayments mixed together, newest first. */
    suspend fun history(id: Long): List<InvestorHistoryRecord>
}
