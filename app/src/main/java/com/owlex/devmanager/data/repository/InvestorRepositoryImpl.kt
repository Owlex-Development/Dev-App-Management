package com.owlex.devmanager.data.repository

import com.owlex.devmanager.data.local.InvestorDao
import com.owlex.devmanager.data.local.InvestorEntity
import com.owlex.devmanager.data.local.InvestorEntryEntity
import com.owlex.devmanager.data.local.InvestorPaymentEntity
import com.owlex.devmanager.data.local.ProductDao
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.InvestorAccount
import com.owlex.devmanager.domain.model.InvestorHistoryKind
import com.owlex.devmanager.domain.model.InvestorHistoryRecord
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
    private val writeOffs: com.owlex.devmanager.data.local.WriteOffDao,
) : InvestorRepository {

    override fun observeAccounts(): Flow<List<InvestorAccount>> = combine(
        investors.observeAll(), products.observeAll(), investors.observeProductSales(), investors.observePaymentTotals(),
        investors.observeEntryTotals(), writeOffs.observeInvestorLosses(),
    ) { values ->
        @Suppress("UNCHECKED_CAST") val people = values[0] as List<com.owlex.devmanager.data.local.InvestorEntity>
        @Suppress("UNCHECKED_CAST") val allProducts = values[1] as List<com.owlex.devmanager.data.local.ProductEntity>
        @Suppress("UNCHECKED_CAST") val sales = values[2] as List<com.owlex.devmanager.data.local.InvestorProductSales>
        @Suppress("UNCHECKED_CAST") val payments = values[3] as List<com.owlex.devmanager.data.local.InvestorPaymentTotals>
        @Suppress("UNCHECKED_CAST") val entries = values[4] as List<com.owlex.devmanager.data.local.InvestorEntryTotals>
        @Suppress("UNCHECKED_CAST") val losses = values[5] as List<com.owlex.devmanager.data.local.InvestorLossRow>
        val salesByProduct = sales.associateBy { it.productId }
        people.map { person ->
            val stats = allProducts.filter { it.investorId == person.id }.map { p ->
                val rate = p.investorRatePercent ?: 0.0
                val sold = salesByProduct[p.id]
                val lost = losses.firstOrNull { it.investorId == person.id && it.productId == p.id }
                InvestorProductStat(
                    productId = p.id, name = p.name, quantity = p.quantity, unit = p.unit, costCents = p.costCents,
                    commissionPercent = rate, soldQuantity = sold?.soldQuantity ?: 0.0,
                    revenueCents = Math.round(sold?.revenueCents ?: 0.0),
                    // A product sold at a loss earns the shop nothing: the loss is the investor's.
                    commissionCents = Math.round(maxOf(0.0, (sold?.grossProfitCents ?: 0.0) * rate / 100.0)),
                    writtenOffQuantity = lost?.quantity ?: 0.0,
                    lossCents = Math.round(lost?.valueCents ?: 0.0),
                )
            }
            val entry = entries.firstOrNull { it.investorId == person.id }
            InvestorAccount(
                investor = Investor(person.id, person.name, person.phone),
                products = stats.sortedByDescending { it.commissionCents },
                payoutCents = payments.firstOrNull { it.investorId == person.id }?.amountCents ?: 0,
                debtCents = entry?.debtCents ?: 0,
                repaidCents = entry?.repaidCents ?: 0,
                lossCents = Math.round(losses.filter { it.investorId == person.id }.sumOf { it.valueCents }),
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
        investors.deleteEntries(id)
        writeOffs.deleteOfInvestor(id)
        investors.delete(old)
    }

    override suspend fun pay(id: Long, amountCents: Long) {
        investors.insertPayment(InvestorPaymentEntity(investorId = id, amountCents = amountCents))
    }

    override suspend fun repay(id: Long, amountCents: Long) {
        investors.insertEntry(InvestorEntryEntity(investorId = id, amountCents = -amountCents))
    }

    override suspend fun history(id: Long): List<InvestorHistoryRecord> =
        (
            investors.paymentsOf(id).map { InvestorHistoryRecord(it.createdAt, it.amountCents, InvestorHistoryKind.PAYOUT) } +
                investors.entriesOf(id).map {
                    if (it.amountCents > 0) InvestorHistoryRecord(it.createdAt, it.amountCents, InvestorHistoryKind.DEBT, it.note)
                    else InvestorHistoryRecord(it.createdAt, -it.amountCents, InvestorHistoryKind.REPAYMENT)
                }
            ).sortedByDescending { it.dateMillis }
}
