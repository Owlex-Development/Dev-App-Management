package com.owlex.devmanager.data.repository

import com.owlex.devmanager.data.local.InvestorDao
import com.owlex.devmanager.data.local.InvestorEntity
import com.owlex.devmanager.data.local.InvestorPaymentEntity
import com.owlex.devmanager.data.local.ProductDao
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorPaymentRecord
import com.owlex.devmanager.domain.model.InvestorProductStat
import com.owlex.devmanager.domain.repository.InvestorRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

@Singleton
class InvestorRepositoryImpl @Inject constructor(
    private val investors: InvestorDao,
    private val products: ProductDao,
) : InvestorRepository {

    override fun observeAccounts(): Flow<List<InvestorAccount>> = combine(
        investors.observeAll(), products.observeAll(), investors.observeProductSales(), investors.observePaymentTotals(),
    ) { people, allProducts, sales, payments ->
        val salesByProduct = sales.associateBy { it.productId }
        people.map { person ->
            val stats = allProducts.filter { it.investorId == person.id }.map { p ->
                val rate = p.investorRatePercent ?: 0.0
                val sold = salesByProduct[p.id]
                InvestorProductStat(
                    productId = p.id, name = p.name, quantity = p.quantity, unit = p.unit, costCents = p.costCents,
                    ratePercent = rate, soldQuantity = sold?.soldQuantity ?: 0.0,
                    profitCents = Math.round((sold?.grossProfitCents ?: 0.0) * rate / 100.0),
                )
            }
            InvestorAccount(
                investor = Investor(person.id, person.name, person.phone),
                products = stats.sortedByDescending { it.profitCents },
                paidCents = payments.firstOrNull { it.investorId == person.id }?.amountCents ?: 0,
            )
        }
    }

    override suspend fun add(name: String, phone: String?): Long = investors.insert(InvestorEntity(name = name, phone = phone))

    override suspend fun update(id: Long, name: String, phone: String?) {
        val old = investors.observeAll().first().firstOrNull { it.id == id } ?: return
        investors.update(old.copy(name = name, phone = phone))
    }

    override suspend fun delete(id: Long) {
        val old = investors.observeAll().first().firstOrNull { it.id == id } ?: return
        investors.deletePayments(id)
        investors.delete(old)
    }

    override suspend fun pay(id: Long, amountCents: Long) {
        investors.insertPayment(InvestorPaymentEntity(investorId = id, amountCents = amountCents))
    }

    override suspend fun payments(id: Long): List<InvestorPaymentRecord> =
        investors.paymentsOf(id).map { InvestorPaymentRecord(it.createdAt, it.amountCents) }
}
