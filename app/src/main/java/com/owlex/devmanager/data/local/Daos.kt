package com.owlex.devmanager.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class SupplierWithCount(
    @androidx.room.Embedded val supplier: SupplierEntity,
    val productCount: Int,
)

@Dao
interface SupplierDao {
    @Query("SELECT s.*, (SELECT COUNT(*) FROM products p WHERE p.supplierId = s.id) AS productCount FROM suppliers s ORDER BY s.name COLLATE NOCASE")
    fun observeWithCount(): Flow<List<SupplierWithCount>>

    @Query("UPDATE suppliers SET name = :name, phone = :phone WHERE id = :id")
    suspend fun updateDetails(id: Long, name: String, phone: String?)

    @Query("SELECT * FROM suppliers ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<SupplierEntity>>

    @Insert
    suspend fun insert(supplier: SupplierEntity): Long

    @Update
    suspend fun update(supplier: SupplierEntity)

    @Delete
    suspend fun delete(supplier: SupplierEntity)
}

@Dao
abstract class CategoryDao {
    @Query("SELECT * FROM categories ORDER BY createdAt")
    abstract fun observeAll(): Flow<List<CategoryEntity>>

    @Insert
    abstract suspend fun insert(category: CategoryEntity): Long

    @Query("UPDATE products SET categoryId = NULL WHERE categoryId = :id")
    protected abstract suspend fun clearProducts(id: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    protected abstract suspend fun deleteById(id: Long)

    /** Deletes the category; its products stay and simply lose the category. */
    @Transaction
    open suspend fun deleteAndUnassign(id: Long) {
        clearProducts(id)
        deleteById(id)
    }
}

@Dao
interface InvestorDao {
    @Query("SELECT * FROM investors ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<InvestorEntity>>

    @Insert
    suspend fun insert(investor: InvestorEntity): Long

    @Update
    suspend fun update(investor: InvestorEntity)

    @Delete
    suspend fun delete(investor: InvestorEntity)

    @Query("DELETE FROM investor_payments WHERE investorId = :id")
    suspend fun deletePayments(id: Long)

    @Insert
    suspend fun insertPayment(payment: InvestorPaymentEntity)

    @Query("SELECT investorId, SUM(amountCents) AS amountCents FROM investor_payments GROUP BY investorId")
    fun observePaymentTotals(): Flow<List<InvestorPaymentTotals>>

    @Insert
    suspend fun insertEntry(entry: InvestorEntryEntity)

    @Query("DELETE FROM investor_entries WHERE investorId = :id")
    suspend fun deleteEntries(id: Long)

    @Query(
        "SELECT investorId, SUM(CASE WHEN amountCents > 0 THEN amountCents ELSE 0 END) AS debtCents, " +
            "SUM(CASE WHEN amountCents < 0 THEN -amountCents ELSE 0 END) AS repaidCents " +
            "FROM investor_entries GROUP BY investorId",
    )
    fun observeEntryTotals(): Flow<List<InvestorEntryTotals>>

    @Query("SELECT * FROM investor_entries WHERE investorId = :id ORDER BY createdAt DESC")
    suspend fun entriesOf(id: Long): List<InvestorEntryEntity>

    @Query("SELECT * FROM investor_payments WHERE investorId = :id ORDER BY createdAt DESC")
    suspend fun paymentsOf(id: Long): List<InvestorPaymentEntity>

    /** What each product that has an investor sold so far, before the investor's share is applied. */
    @Query(
        "SELECT si.productId AS productId, SUM(si.quantity) AS soldQuantity, " +
            "SUM(si.quantity * si.unitPriceCents) AS revenueCents, " +
            "SUM(si.quantity * (si.unitPriceCents - si.unitCostCents)) AS grossProfitCents " +
            "FROM sale_items si INNER JOIN products p ON p.id = si.productId " +
            "WHERE p.investorId IS NOT NULL GROUP BY si.productId",
    )
    fun observeProductSales(): Flow<List<InvestorProductSales>>
}

data class InvestorEntryTotals(val investorId: Long, val debtCents: Long, val repaidCents: Long)

data class InvestorPaymentTotals(val investorId: Long, val amountCents: Long)

data class InvestorProductSales(val productId: Long, val soldQuantity: Double, val revenueCents: Double, val grossProfitCents: Double)

@Dao
interface BuyerDao {
    @Query("SELECT * FROM buyers ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<BuyerEntity>>

    @Insert
    suspend fun insert(buyer: BuyerEntity): Long

    @Update
    suspend fun update(buyer: BuyerEntity)

    @Delete
    suspend fun delete(buyer: BuyerEntity)

    @Query("DELETE FROM buyers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT buyerId, SUM(totalCents) AS totalCents, SUM(paidCents) AS paidCents FROM sales WHERE buyerId IS NOT NULL GROUP BY buyerId")
    fun observeSaleTotals(): Flow<List<BuyerSaleTotals>>

    @Query(
        "SELECT buyerId, SUM(CASE WHEN amountCents > 0 THEN amountCents ELSE 0 END) AS receivedCents, " +
            "SUM(CASE WHEN amountCents < 0 THEN -amountCents ELSE 0 END) AS addedCents FROM buyer_payments GROUP BY buyerId",
    )
    fun observeEntryTotals(): Flow<List<BuyerEntryTotals>>

    @Insert
    suspend fun insertPayment(payment: BuyerPaymentEntity): Long

    @Query("SELECT * FROM sales WHERE buyerId = :id ORDER BY createdAt DESC LIMIT :limit")
    suspend fun salesOf(id: Long, limit: Int): List<SaleEntity>

    @Query("SELECT * FROM sale_items WHERE saleId IN (:saleIds)")
    suspend fun itemsOfSales(saleIds: List<Long>): List<SaleItemEntity>

    @Query("SELECT * FROM buyer_payments WHERE buyerId = :id ORDER BY createdAt DESC LIMIT :limit")
    suspend fun entriesOf(id: Long, limit: Int): List<BuyerPaymentEntity>
}

data class BuyerSaleTotals(val buyerId: Long, val totalCents: Long, val paidCents: Long)

data class BuyerEntryTotals(val buyerId: Long, val receivedCents: Long, val addedCents: Long)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR barcode = :query ORDER BY name COLLATE NOCASE")
    fun search(query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE lowStockAlert > 0 AND quantity <= lowStockAlert ORDER BY quantity")
    fun observeLowStock(): Flow<List<ProductEntity>>

    @Insert
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Query("UPDATE products SET quantity = quantity + :delta WHERE id = :id")
    suspend fun adjustStock(id: Long, delta: Double)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Long)
}

data class SaleTotals(val revenueCents: Long, val profitCents: Long, val salesCount: Int)

/** Revenue of one local day; [day] counts days since 1970-01-01 in the device time zone. */
data class DayRevenue(val day: Long, val revenueCents: Long)

data class TopProductRow(val productName: String, val quantity: Double, val revenueCents: Long)

@Dao
abstract class SaleDao {
    @Query("SELECT * FROM sales ORDER BY createdAt DESC")
    abstract fun observeAll(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    abstract fun observeItems(saleId: Long): Flow<List<SaleItemEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(s.totalCents), 0) AS revenueCents,
               COALESCE(SUM((SELECT SUM((i.unitPriceCents - i.unitCostCents) * i.quantity)
                             FROM sale_items i WHERE i.saleId = s.id)), 0) AS profitCents,
               COUNT(*) AS salesCount
        FROM sales s WHERE s.createdAt BETWEEN :from AND :to
        """,
    )
    abstract fun observeTotals(from: Long, to: Long): Flow<SaleTotals>

    @Query("SELECT COALESCE(SUM(paidCents), 0) FROM sales WHERE createdAt BETWEEN :from AND :to")
    abstract fun observePaidCents(from: Long, to: Long): Flow<Long>

    @Query("SELECT * FROM sales ORDER BY createdAt DESC LIMIT :limit")
    abstract fun observeRecent(limit: Int): Flow<List<SaleEntity>>

    @Query(
        "SELECT ((createdAt + :offsetMs) / 86400000) AS day, SUM(totalCents) AS revenueCents " +
            "FROM sales WHERE createdAt BETWEEN :from AND :to GROUP BY day ORDER BY day",
    )
    abstract fun observeDailyRevenue(from: Long, to: Long, offsetMs: Long): Flow<List<DayRevenue>>

    @Query(
        "SELECT si.productName AS productName, SUM(si.quantity) AS quantity, " +
            "CAST(ROUND(SUM(si.quantity * si.unitPriceCents)) AS INTEGER) AS revenueCents " +
            "FROM sale_items si INNER JOIN sales s ON s.id = si.saleId " +
            "WHERE s.createdAt BETWEEN :from AND :to GROUP BY si.productName ORDER BY revenueCents DESC LIMIT :limit",
    )
    abstract fun observeTopProducts(from: Long, to: Long, limit: Int): Flow<List<TopProductRow>>

    @Insert
    protected abstract suspend fun insertSale(sale: SaleEntity): Long

    @Insert
    protected abstract suspend fun insertItems(items: List<SaleItemEntity>)

    @Query("UPDATE products SET quantity = quantity - :quantity WHERE id = :productId")
    protected abstract suspend fun decreaseStock(productId: Long, quantity: Double)

    /** Saves the sale with its lines and takes the sold quantities out of stock, all or nothing. */
    @Transaction
    open suspend fun recordSale(sale: SaleEntity, items: List<SaleItemEntity>): Long {
        val saleId = insertSale(sale)
        insertItems(items.map { it.copy(saleId = saleId) })
        items.forEach { item -> item.productId?.let { decreaseStock(it, item.quantity) } }
        return saleId
    }
}

data class SupplierPurchaseTotals(val supplierId: Long, val purchasedCents: Long, val paidCents: Long)

data class SupplierPaymentTotals(val supplierId: Long, val amountCents: Long)

data class SupplierSalesTotals(val supplierId: Long, val salesCents: Long)

@Dao
abstract class PurchaseDao {
    @Query("SELECT supplierId, SUM(totalCents) AS purchasedCents, SUM(paidCents) AS paidCents FROM purchases GROUP BY supplierId")
    abstract fun observePurchaseTotals(): Flow<List<SupplierPurchaseTotals>>

    @Query("SELECT supplierId, SUM(amountCents) AS amountCents FROM supplier_payments GROUP BY supplierId")
    abstract fun observePaymentTotals(): Flow<List<SupplierPaymentTotals>>

    /** Revenue of sold products, grouped by the supplier the product comes from. */
    @Query(
        "SELECT p.supplierId AS supplierId, CAST(ROUND(SUM(si.quantity * si.unitPriceCents)) AS INTEGER) AS salesCents " +
            "FROM sale_items si INNER JOIN products p ON p.id = si.productId " +
            "WHERE p.supplierId IS NOT NULL GROUP BY p.supplierId",
    )
    abstract fun observeSalesTotals(): Flow<List<SupplierSalesTotals>>

    @Query("SELECT * FROM purchases WHERE supplierId = :supplierId ORDER BY createdAt DESC LIMIT :limit")
    abstract suspend fun lastPurchases(supplierId: Long, limit: Int): List<PurchaseEntity>

    @Query("SELECT * FROM supplier_payments WHERE supplierId = :supplierId ORDER BY createdAt DESC LIMIT :limit")
    abstract suspend fun lastPayments(supplierId: Long, limit: Int): List<SupplierPaymentEntity>

    @Insert
    protected abstract suspend fun insertPurchase(purchase: PurchaseEntity): Long

    @Insert
    abstract suspend fun insertPayment(payment: SupplierPaymentEntity): Long

    @Query("UPDATE products SET quantity = quantity + :quantity WHERE id = :productId")
    protected abstract suspend fun increaseStock(productId: Long, quantity: Double)

    /** Saves the purchase and adds every bought quantity to the stock in one transaction. */
    @Transaction
    open suspend fun recordPurchase(purchase: PurchaseEntity, stock: Map<Long, Double>, items: List<PurchaseItemEntity>): Long {
        val id = insertPurchase(purchase)
        insertItems(items.map { it.copy(purchaseId = id) })
        stock.forEach { (productId, quantity) -> increaseStock(productId, quantity) }
        return id
    }

    /** Deletes the supplier together with its purchases and payments; its products stay, without a supplier. */
    @Transaction
    open suspend fun deleteSupplier(id: Long) {
        deleteItemsOf(id)
        deletePurchasesOf(id)
        deletePaymentsOf(id)
        deleteSupplierRow(id)
    }

    @Query("DELETE FROM purchase_items WHERE purchaseId IN (SELECT id FROM purchases WHERE supplierId = :id)")
    protected abstract suspend fun deleteItemsOf(id: Long)

    @Query("DELETE FROM purchases WHERE supplierId = :id")
    protected abstract suspend fun deletePurchasesOf(id: Long)

    @Query("DELETE FROM supplier_payments WHERE supplierId = :id")
    protected abstract suspend fun deletePaymentsOf(id: Long)

    @Query("DELETE FROM suppliers WHERE id = :id")
    protected abstract suspend fun deleteSupplierRow(id: Long)

    @Insert
    protected abstract suspend fun insertItems(items: List<PurchaseItemEntity>)

    @Query("SELECT * FROM purchase_items WHERE purchaseId IN (:purchaseIds)")
    abstract suspend fun itemsOf(purchaseIds: List<Long>): List<PurchaseItemEntity>
}
