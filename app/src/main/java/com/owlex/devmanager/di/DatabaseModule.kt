package com.owlex.devmanager.di

import android.content.Context
import androidx.room.Room
import com.owlex.devmanager.data.local.AppDatabase
import com.owlex.devmanager.data.local.BuyerDao
import com.owlex.devmanager.data.local.CategoryDao
import com.owlex.devmanager.data.local.MIGRATION_2_3
import com.owlex.devmanager.data.local.MIGRATION_3_4
import com.owlex.devmanager.data.local.MIGRATION_4_5
import com.owlex.devmanager.data.local.MIGRATION_5_6
import com.owlex.devmanager.data.local.MIGRATION_6_7
import com.owlex.devmanager.data.local.MIGRATION_7_8
import com.owlex.devmanager.data.local.MIGRATION_8_9
import com.owlex.devmanager.data.local.MIGRATION_9_10
import com.owlex.devmanager.data.local.MIGRATION_10_11
import com.owlex.devmanager.data.local.PurchaseDao
import com.owlex.devmanager.data.local.InvestorDao
import com.owlex.devmanager.data.local.ProductDao
import com.owlex.devmanager.data.local.SaleDao
import com.owlex.devmanager.data.local.SupplierDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "owlex-store.db")
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11)
            // Version 1 never stored any data, so it may be dropped; later versions must migrate.
            .fallbackToDestructiveMigrationFrom(1)
            .build()

    @Provides fun provideSupplierDao(db: AppDatabase): SupplierDao = db.supplierDao()
    @Provides fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideInvestorDao(db: AppDatabase): InvestorDao = db.investorDao()
    @Provides fun provideBuyerDao(db: AppDatabase): BuyerDao = db.buyerDao()
    @Provides fun provideProductDao(db: AppDatabase): ProductDao = db.productDao()
    @Provides fun provideSaleDao(db: AppDatabase): SaleDao = db.saleDao()
    @Provides fun providePurchaseDao(db: AppDatabase): PurchaseDao = db.purchaseDao()
    @Provides fun provideWriteOffDao(db: AppDatabase): com.owlex.devmanager.data.local.WriteOffDao = db.writeOffDao()
    @Provides fun provideLogDao(db: AppDatabase): com.owlex.devmanager.data.local.LogDao = db.logDao()
    @Provides fun provideDemoDao(db: AppDatabase): com.owlex.devmanager.data.local.DemoDao = db.demoDao()
}
