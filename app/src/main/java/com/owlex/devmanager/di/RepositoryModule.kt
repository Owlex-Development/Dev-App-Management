package com.owlex.devmanager.di

import com.owlex.devmanager.data.repository.CatalogRepositoryImpl
import com.owlex.devmanager.data.repository.ProductRepositoryImpl
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindProducts(impl: ProductRepositoryImpl): ProductRepository
    @Binds abstract fun bindCatalog(impl: CatalogRepositoryImpl): CatalogRepository
    @Binds abstract fun bindClients(impl: com.owlex.devmanager.data.repository.ClientRepositoryImpl): com.owlex.devmanager.domain.repository.ClientRepository
    @Binds abstract fun bindSales(impl: com.owlex.devmanager.data.repository.SaleRepositoryImpl): com.owlex.devmanager.domain.repository.SaleRepository
    @Binds abstract fun bindInvestors(impl: com.owlex.devmanager.data.repository.InvestorRepositoryImpl): com.owlex.devmanager.domain.repository.InvestorRepository
    @Binds abstract fun bindPurchases(impl: com.owlex.devmanager.data.repository.PurchaseRepositoryImpl): com.owlex.devmanager.domain.repository.PurchaseRepository
}
