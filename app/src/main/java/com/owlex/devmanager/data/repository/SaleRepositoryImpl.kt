package com.owlex.devmanager.data.repository

import com.owlex.devmanager.data.local.SaleDao
import com.owlex.devmanager.data.local.SaleEntity
import com.owlex.devmanager.data.local.SaleItemEntity
import com.owlex.devmanager.domain.model.SaleLine
import com.owlex.devmanager.domain.repository.SaleRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepositoryImpl @Inject constructor(
    private val sales: SaleDao,
    private val log: com.owlex.devmanager.data.log.AppLogger,
) : SaleRepository {
    override suspend fun sell(lines: List<SaleLine>, totalCents: Long, paidCents: Long, buyerId: Long?) {
        sales.recordSale(
            SaleEntity(buyerId = buyerId, totalCents = totalCents, paidCents = paidCents),
            lines.map {
                SaleItemEntity(
                    productId = it.productId, productName = it.productName, quantity = it.quantity,
                    unitPriceCents = it.unitPriceCents, unitCostCents = it.unitCostCents,
                )
            },
        )
        log.info("Sale", "Recorded: items=${lines.size} total=$totalCents paid=$paidCents buyer=${buyerId ?: "-"} (cents)")
    }
}
