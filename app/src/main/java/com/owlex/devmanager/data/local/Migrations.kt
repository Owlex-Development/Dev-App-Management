package com.owlex.devmanager.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds product categories. Existing products are kept and start without a category. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("ALTER TABLE `products` ADD COLUMN `categoryId` INTEGER")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_categoryId` ON `products` (`categoryId`)")
    }
}

/** Adds the pack size to products; existing products start without one. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `products` ADD COLUMN `packSize` REAL NOT NULL DEFAULT 0")
    }
}

/** Adds purchases and supplier payments so supplier debts can be tracked. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `purchases` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`supplierId` INTEGER NOT NULL, `totalCents` INTEGER NOT NULL, `paidCents` INTEGER NOT NULL, " +
                "`createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchases_supplierId` ON `purchases` (`supplierId`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `supplier_payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`supplierId` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplier_payments_supplierId` ON `supplier_payments` (`supplierId`)")
    }
}

/** Keeps the product lines of every purchase so statements can list what was bought. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `purchase_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`purchaseId` INTEGER NOT NULL, `productName` TEXT NOT NULL, `quantity` REAL NOT NULL, " +
                "`unitCostCents` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_items_purchaseId` ON `purchase_items` (`purchaseId`)")
    }
}

/** Adds client account entries (payments received and debts added by hand). */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `buyer_payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`buyerId` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`buyerId`) REFERENCES `buyers`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_buyer_payments_buyerId` ON `buyer_payments` (`buyerId`)")
    }
}

/** Adds the payments made to investors out of their profit share. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `investor_payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`investorId` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_investor_payments_investorId` ON `investor_payments` (`investorId`)")
    }
}

/**
 * Investors now own the stock they fund: the shop only keeps a commission. Adds the investor purchase account and
 * turns the stored rate from "investor share" into "shop commission" (the complement), so existing links keep their money split.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `investor_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`investorId` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `note` TEXT, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_investor_entries_investorId` ON `investor_entries` (`investorId`)")
        db.execSQL(
            "UPDATE products SET investorRatePercent = 100.0 - investorRatePercent " +
                "WHERE investorId IS NOT NULL AND investorRatePercent IS NOT NULL",
        )
    }
}

/** Adds stock write-offs (damaged, expired or lost stock). */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `stock_writeoffs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER, " +
                "`productName` TEXT NOT NULL, `quantity` REAL NOT NULL, `unitCostCents` INTEGER NOT NULL, `investorId` INTEGER, " +
                "`reason` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_writeoffs_investorId` ON `stock_writeoffs` (`investorId`)")
    }
}

/** Adds the in-app log. */
val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `app_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `level` TEXT NOT NULL, " +
                "`tag` TEXT NOT NULL, `message` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_app_logs_createdAt` ON `app_logs` (`createdAt`)")
    }
}

/** The in-app log moved from the database to a file, so its table is dropped. */
val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `app_logs`")
    }
}
