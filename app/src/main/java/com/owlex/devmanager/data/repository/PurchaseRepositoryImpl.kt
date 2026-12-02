package com.owlex.devmanager.data.repository

import com.owlex.devmanager.domain.model.PurchaseLine
import com.owlex.devmanager.domain.model.PurchaseItemRecord
import com.owlex.devmanager.data.local.PurchaseItemEntity
import com.owlex.devmanager.domain.model.SupplierStatement
import com.owlex.devmanager.domain.model.PurchaseRecord
import com.owlex.devmanager.domain.model.PaymentRecord
import com.owlex.devmanager.data.local.PurchaseDao
import com.owlex.devmanager.data.local.PurchaseEntity
import com.owlex.devmanager.data.local.SupplierDao
import com.owlex.devmanager.data.local.SupplierPaymentEntity
import com.owlex.devmanager.domain.model.Supplier
import com.owlex.devmanager.domain.model.SupplierAccount
import com.owlex.devmanager.domain.repository.PurchaseRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Singleton
class PurchaseRepositoryImpl @Inject constructor(
    private val purchases: PurchaseDao,
    private val suppliers: SupplierDao,
    private val products: com.owlex.devmanager.data.local.ProductDao,
    private val investors: com.owlex.devmanager.data.local.InvestorDao,
    private val log: com.owlex.devmanager.data.log.AppLogger,
) : PurchaseRepository {

    override fun observeAccounts(): Flow<List<SupplierAccount>> = combine(
        suppliers.observeAll(), purchases.observePurchaseTotals(),
        purchases.observePaymentTotals(), purchases.observeSalesTotals(),
    ) { list, bought, payments, sales ->
        list.map { s ->
            val b = bought.firstOrNull { it.supplierId == s.id }
            SupplierAccount(
                supplier = Supplier(s.id, s.name, s.phone),
                purchasedCents = b?.purchasedCents ?: 0,
                paidCents = (b?.paidCents ?: 0) + (payments.firstOrNull { it.supplierId == s.id }?.amountCents ?: 0),
                salesCents = sales.firstOrNull { it.supplierId == s.id }?.salesCents ?: 0,
            )
        }
    }

    override suspend fun buy(supplierId: Long, lines: List<PurchaseLine>, totalCents: Long, paidCents: Long) {
        purchases.recordPurchase(
            PurchaseEntity(supplierId = supplierId, totalCents = totalCents, paidCents = paidCents),
            stock = lines.associate { it.productId to it.quantity },
            items = lines.map { PurchaseItemEntity(purchaseId = 0, productName = it.name, quantity = it.quantity, unitCostCents = it.unitCostCents) },
        )
        log.info("Purchase", "Recorded: supplier=$supplierId items=${lines.size} total=$totalCents paid=$paidCents (cents)")
        // Stock that belongs to an investor is paid by the shop first, so the cost becomes the investor's debt.
        lines.forEach { line ->
            val owner = products.getById(line.productId)?.investorId ?: return@forEach
            val cost = Math.round(line.quantity * line.unitCostCents)
            if (cost > 0) {
                investors.insertEntry(com.owlex.devmanager.data.local.InvestorEntryEntity(investorId = owner, amountCents = cost, note = line.name))
            }
        }
    }

    override suspend fun statement(supplierId: Long, limit: Int): SupplierStatement {
        val latest = purchases.lastPurchases(supplierId, limit)
        val items = purchases.itemsOf(latest.map { it.id }).groupBy { it.purchaseId }
        return SupplierStatement(
            purchases = latest.map { p ->
                PurchaseRecord(
                    p.createdAt, p.totalCents, p.paidCents,
                    items[p.id].orEmpty().map { PurchaseItemRecord(it.productName, it.quantity, it.unitCostCents) },
                )
            },
            payments = purchases.lastPayments(supplierId, limit).map { PaymentRecord(it.createdAt, it.amountCents) },
        )
    }

    override suspend fun deleteSupplier(id: Long) = purchases.deleteSupplier(id)

    override suspend fun payDebt(supplierId: Long, amountCents: Long) {
        purchases.insertPayment(SupplierPaymentEntity(supplierId = supplierId, amountCents = amountCents))
    }
}
