package com.owlex.devmanager.domain.repository

import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorPaymentRecord
import kotlinx.coroutines.flow.Flow

interface InvestorRepository {
    fun observeAccounts(): Flow<List<InvestorAccount>>
    suspend fun add(name: String, phone: String?): Long
    suspend fun update(id: Long, name: String, phone: String?)
    /** Deletes the investor and their payments; their products stay and simply lose the investor. */
    suspend fun delete(id: Long)
    suspend fun pay(id: Long, amountCents: Long)
    suspend fun payments(id: Long): List<InvestorPaymentRecord>
}
