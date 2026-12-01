package com.owlex.devmanager.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WriteOffDao {
    @Insert
    suspend fun insert(writeOff: StockWriteOffEntity)

    /** What each investor lost per product; the shop's own write-offs (no investor) are not part of this. */
    @Query(
        "SELECT investorId, productId, SUM(quantity) AS quantity, SUM(quantity * unitCostCents) AS valueCents " +
            "FROM stock_writeoffs WHERE investorId IS NOT NULL GROUP BY investorId, productId",
    )
    fun observeInvestorLosses(): Flow<List<InvestorLossRow>>

    @Query("DELETE FROM stock_writeoffs WHERE investorId = :id")
    suspend fun deleteOfInvestor(id: Long)

    @Query("SELECT COALESCE(SUM(quantity * unitCostCents), 0) FROM stock_writeoffs WHERE investorId IS NULL")
    fun observeShopLossCents(): Flow<Double>
}

data class InvestorLossRow(val investorId: Long, val productId: Long?, val quantity: Double, val valueCents: Double)
