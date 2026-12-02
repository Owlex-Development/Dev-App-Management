package com.owlex.devmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/** Local store database: suppliers, buyers, investors, products, sales and their lines. */
@Database(
    entities = [
        SupplierEntity::class,
        BuyerEntity::class,
        InvestorEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class,
        SupplierPaymentEntity::class,
        BuyerPaymentEntity::class,
        InvestorPaymentEntity::class,
        InvestorEntryEntity::class,
        StockWriteOffEntity::class,
        AppLogEntity::class,
    ],
    version = 11,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun supplierDao(): SupplierDao
    abstract fun buyerDao(): BuyerDao
    abstract fun investorDao(): InvestorDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun demoDao(): DemoDao
    abstract fun writeOffDao(): WriteOffDao
    abstract fun logDao(): LogDao
}
