package com.owlex.devmanager.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** All money values are stored as whole minor units (cents) to avoid floating point errors. */

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "buyers")
data class BuyerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Money moved on a client account: positive when the client paid, negative when a debt was added. */
@Entity(
    tableName = "buyer_payments",
    foreignKeys = [
        ForeignKey(
            entity = BuyerEntity::class,
            parentColumns = ["id"], childColumns = ["buyerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("buyerId")],
)
data class BuyerPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val amountCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "investors")
data class InvestorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Stock taken out because it was damaged, expired or lost. The cost is copied at that moment; [investorId] is the owner
 * at that moment (null: the shop's own stock, so the shop bears the loss).
 */
@Entity(tableName = "stock_writeoffs", indices = [Index("investorId")])
data class StockWriteOffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long? = null,
    val productName: String,
    val quantity: Double,
    val unitCostCents: Long,
    val investorId: Long? = null,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * The investor's purchase account with the shop: a positive amount is a debt (the shop paid a supplier for the
 * investor's products), a negative amount is a repayment from the investor to the shop.
 */
@Entity(tableName = "investor_entries", indices = [Index("investorId")])
data class InvestorEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val investorId: Long,
    val amountCents: Long,
    /** Product name for a purchase debt. */
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Money paid out to an investor from the profit share they earned. */
@Entity(tableName = "investor_payments", indices = [Index("investorId")])
data class InvestorPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val investorId: Long,
    val amountCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["id"], childColumns = ["supplierId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = InvestorEntity::class,
            parentColumns = ["id"], childColumns = ["investorId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("supplierId"), Index("investorId"), Index("categoryId"), Index(value = ["barcode"], unique = true)],
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val costCents: Long = 0,
    val priceCents: Long = 0,
    /** Stock on hand, in [unit]; decimal because kilograms and liters can be fractional. */
    val quantity: Double = 0.0,
    /** One of UNIT, KILOGRAM, LITER. */
    val unit: String = "UNIT",
    /** Alert when [quantity] falls to this value or below; 0 means no alert. */
    val lowStockAlert: Double = 0.0,
    /** Expiry day as epoch millis (UTC midnight), null when the product does not expire. */
    val expiryDate: Long? = null,
    val supplierId: Long? = null,
    val investorId: Long? = null,
    /** Optional category; cleared by [CategoryDao.deleteAndUnassign] when the category is deleted. */
    val categoryId: Long? = null,
    /** Share of the profit that goes to the investor, in percent. */
    val investorRatePercent: Double? = null,
    /** Units (or kg / liters) in one pack; 0 means the product has no pack size. */
    val packSize: Double = 0.0,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = BuyerEntity::class,
            parentColumns = ["id"], childColumns = ["buyerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("buyerId"), Index("createdAt")],
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long? = null,
    val totalCents: Long,
    val paidCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

/** One line of a sale. Name and prices are copied so reports stay correct when a product changes. */
@Entity(
    tableName = "sale_items",
    foreignKeys = [
        ForeignKey(
            entity = SaleEntity::class,
            parentColumns = ["id"], childColumns = ["saleId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"], childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("saleId"), Index("productId")],
)
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long = 0,
    val productId: Long? = null,
    val productName: String,
    val quantity: Double,
    val unitPriceCents: Long,
    val unitCostCents: Long,
)

/** One stock purchase from a supplier; [paidCents] is what was paid at purchase time, the rest is debt. */
@Entity(tableName = "purchases", indices = [Index("supplierId")])
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val totalCents: Long,
    val paidCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

/** A later payment toward a supplier debt. */
@Entity(tableName = "supplier_payments", indices = [Index("supplierId")])
data class SupplierPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val amountCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

/** One product line of a purchase; the name is copied so the statement survives later renames or deletions. */
@Entity(tableName = "purchase_items", indices = [Index("purchaseId")])
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val productName: String,
    val quantity: Double,
    val unitCostCents: Long,
)

/** One line of the in-app log: level is INFO, WARN or ERROR. */
@Entity(tableName = "app_logs", indices = [Index("createdAt")])
data class AppLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: String,
    val tag: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis(),
)
