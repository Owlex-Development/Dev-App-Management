package com.owlex.devmanager.data.repository

import com.owlex.devmanager.data.local.BuyerDao
import com.owlex.devmanager.data.local.BuyerEntity
import com.owlex.devmanager.data.local.BuyerPaymentEntity
import com.owlex.devmanager.domain.model.Client
import com.owlex.devmanager.domain.model.ClientAccount
import com.owlex.devmanager.domain.model.ClientEntryRecord
import com.owlex.devmanager.domain.model.ClientSaleItem
import com.owlex.devmanager.domain.model.ClientSaleRecord
import com.owlex.devmanager.domain.model.ClientStatement
import com.owlex.devmanager.domain.repository.ClientRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

@Singleton
class ClientRepositoryImpl @Inject constructor(private val buyers: BuyerDao) : ClientRepository {

    override fun observeAccounts(): Flow<List<ClientAccount>> = combine(
        buyers.observeAll(), buyers.observeSaleTotals(), buyers.observeEntryTotals(),
    ) { list, sales, entries ->
        list.map { b ->
            val s = sales.firstOrNull { it.buyerId == b.id }
            val e = entries.firstOrNull { it.buyerId == b.id }
            ClientAccount(
                client = Client(b.id, b.name, b.phone),
                totalCents = (s?.totalCents ?: 0) + (e?.addedCents ?: 0),
                paidCents = (s?.paidCents ?: 0) + (e?.receivedCents ?: 0),
            )
        }
    }

    override suspend fun add(name: String, phone: String?) {
        buyers.insert(BuyerEntity(name = name, phone = phone))
    }

    override suspend fun update(id: Long, name: String, phone: String?) {
        val old = buyers.observeAll().first().firstOrNull { it.id == id } ?: return
        buyers.update(old.copy(name = name, phone = phone))
    }

    override suspend fun delete(id: Long) = buyers.deleteById(id)

    override suspend fun receivePayment(id: Long, amountCents: Long) {
        buyers.insertPayment(BuyerPaymentEntity(buyerId = id, amountCents = amountCents))
    }

    override suspend fun addDebt(id: Long, amountCents: Long) {
        buyers.insertPayment(BuyerPaymentEntity(buyerId = id, amountCents = -amountCents))
    }

    override suspend fun statement(id: Long, limit: Int): ClientStatement {
        val sales = buyers.salesOf(id, limit)
        val items = if (sales.isEmpty()) emptyList() else buyers.itemsOfSales(sales.map { it.id })
        return ClientStatement(
            sales = sales.map { sale ->
                ClientSaleRecord(
                    sale.createdAt, sale.totalCents, sale.paidCents,
                    items.filter { it.saleId == sale.id }.map { ClientSaleItem(it.productName, it.quantity, it.unitPriceCents) },
                )
            },
            entries = buyers.entriesOf(id, limit).map { ClientEntryRecord(it.createdAt, it.amountCents) },
        )
    }
}
