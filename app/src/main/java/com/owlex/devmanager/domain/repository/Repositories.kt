package com.owlex.devmanager.domain.repository

import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeAll(): Flow<List<Product>>
    suspend fun add(product: Product): Long
    suspend fun get(id: Long): Product?
    suspend fun update(product: Product)
    suspend fun delete(id: Long)
    /**
     * Takes [quantity] out of stock as a loss. The cost is taken from the product; the loss belongs to the product's
     * investor when it has one, otherwise to the shop. Returns false when the quantity is not available.
     */
    suspend fun writeOff(productId: Long, quantity: Double, reason: com.owlex.devmanager.domain.model.WriteOffReason): Boolean

    /** True when another product (not [excludeId]) already uses this barcode. */
    suspend fun barcodeExists(barcode: String, excludeId: Long = 0): Boolean

    /** Copies a picked image into app storage and returns the stored file path. */
    suspend fun saveImage(uri: String): String
}

interface CatalogRepository {
    fun observeSuppliers(): Flow<List<Supplier>>
    fun observeInvestors(): Flow<List<Investor>>
    fun observeCategories(): Flow<List<Category>>
    suspend fun addSupplier(name: String, phone: String? = null): Long
    suspend fun updateSupplier(id: Long, name: String, phone: String?)
    suspend fun addCategory(name: String): Long
    suspend fun deleteCategory(id: Long)
}

interface PurchaseRepository {
    fun observeAccounts(): Flow<List<com.owlex.devmanager.domain.model.SupplierAccount>>

    /** Records the purchase and adds every line quantity to the stock. */
    suspend fun buy(supplierId: Long, lines: List<com.owlex.devmanager.domain.model.PurchaseLine>, totalCents: Long, paidCents: Long)

    suspend fun payDebt(supplierId: Long, amountCents: Long)

    suspend fun statement(supplierId: Long, limit: Int = 20): com.owlex.devmanager.domain.model.SupplierStatement

    /** Removes the supplier with its purchases and payments; its products are kept. */
    suspend fun deleteSupplier(id: Long)
}

interface ClientRepository {
    fun observeAccounts(): Flow<List<com.owlex.devmanager.domain.model.ClientAccount>>
    suspend fun add(name: String, phone: String?)
    suspend fun update(id: Long, name: String, phone: String?)
    /** Removes the client with its account entries; their past sales stay without a client. */
    suspend fun delete(id: Long)
    /** Records money the client paid. */
    suspend fun receivePayment(id: Long, amountCents: Long)
    /** Adds a debt to the client account. */
    suspend fun addDebt(id: Long, amountCents: Long)

    /** Latest sales and account entries of a client, newest first. */
    suspend fun statement(id: Long, limit: Int = 50): com.owlex.devmanager.domain.model.ClientStatement
}

interface SaleRepository {
    /** Saves the sale and takes the quantities out of stock. [buyerId] is null for a walk-in customer; unpaid money becomes the client's debt. */
    suspend fun sell(lines: List<com.owlex.devmanager.domain.model.SaleLine>, totalCents: Long, paidCents: Long, buyerId: Long?)
}
