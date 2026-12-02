package com.owlex.devmanager.data.repository

import android.content.Context
import android.net.Uri
import com.owlex.devmanager.data.local.CategoryDao
import com.owlex.devmanager.data.local.CategoryEntity
import com.owlex.devmanager.data.local.InvestorDao
import com.owlex.devmanager.data.local.ProductDao
import com.owlex.devmanager.data.local.ProductEntity
import com.owlex.devmanager.data.local.SupplierDao
import com.owlex.devmanager.data.local.SupplierEntity
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.Investor
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.domain.model.Supplier
import com.owlex.devmanager.domain.repository.CatalogRepository
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.model.WriteOffReason
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val dao: ProductDao,
    private val investors: InvestorDao,
    private val writeOffs: com.owlex.devmanager.data.local.WriteOffDao,
    @ApplicationContext private val context: Context,
    private val log: com.owlex.devmanager.data.log.AppLogger,
) : ProductRepository {

    override fun observeAll(): Flow<List<Product>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun add(product: Product): Long {
        val id = dao.insert(product.toEntity())
        chargeStock(product)
        return id
    }

    /** Stock that becomes an investor's is charged to them at cost: the shop paid for it, they owe it back. */
    private suspend fun chargeStock(product: Product) {
        val owner = product.investorId ?: return
        val cost = Math.round(product.quantity * product.costCents)
        if (cost > 0) {
            investors.insertEntry(com.owlex.devmanager.data.local.InvestorEntryEntity(investorId = owner, amountCents = cost, note = product.name))
        }
    }

    override suspend fun get(id: Long): Product? = dao.getById(id)?.toDomain()

    override suspend fun update(product: Product) {
        val before = dao.getById(product.id)
        dao.update(product.toEntity())
        // Linking a product to an investor later charges them for the stock already on the shelf.
        if (before?.investorId != product.investorId) chargeStock(product)
    }

    override suspend fun writeOff(productId: Long, quantity: Double, reason: WriteOffReason): Boolean {
        val product = dao.getById(productId) ?: return false
        if (quantity <= 0 || quantity > product.quantity) return false
        dao.update(product.copy(quantity = product.quantity - quantity))
        writeOffs.insert(
            com.owlex.devmanager.data.local.StockWriteOffEntity(
                productId = productId, productName = product.name, quantity = quantity, unitCostCents = product.costCents,
                investorId = product.investorId, reason = reason.name,
            ),
        )
        log.warn("Stock", "Write-off: ${product.name} x$quantity reason=${reason.name}")
        return true
    }

    override suspend fun delete(id: Long) {
        val path = dao.getById(id)?.imagePath
        dao.deleteById(id)
        if (path != null) withContext(Dispatchers.IO) { runCatching { File(path).delete() } }
    }

    override suspend fun barcodeExists(barcode: String, excludeId: Long): Boolean =
        dao.findByBarcode(barcode)?.let { it.id != excludeId } ?: false

    override suspend fun saveImage(uri: String): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "products").apply { mkdirs() }
        val target = File(dir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(Uri.parse(uri))?.use { input ->
            target.outputStream().use { input.copyTo(it) }
        } ?: error("Cannot read the selected image")
        target.absolutePath
    }
}

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val suppliers: SupplierDao,
    private val investors: InvestorDao,
    private val categories: CategoryDao,
) : CatalogRepository {
    override fun observeSuppliers(): Flow<List<Supplier>> =
        suppliers.observeWithCount().map { list ->
            list.map { Supplier(it.supplier.id, it.supplier.name, it.supplier.phone, it.productCount) }
        }

    override fun observeInvestors(): Flow<List<Investor>> =
        investors.observeAll().map { list -> list.map { Investor(it.id, it.name, it.phone) } }

    override fun observeCategories(): Flow<List<Category>> =
        categories.observeAll().map { list -> list.map { Category(it.id, it.name) } }

    override suspend fun updateSupplier(id: Long, name: String, phone: String?) = suppliers.updateDetails(id, name, phone)

    override suspend fun addSupplier(name: String, phone: String?): Long =
        suppliers.insert(SupplierEntity(name = name, phone = phone))

    override suspend fun addCategory(name: String): Long = categories.insert(CategoryEntity(name = name))

    override suspend fun deleteCategory(id: Long) = categories.deleteAndUnassign(id)
}

private fun ProductEntity.toDomain() = Product(
    id = id, name = name, imagePath = imagePath, costCents = costCents, priceCents = priceCents,
    barcode = barcode, expiryDate = expiryDate, supplierId = supplierId, investorId = investorId,
    categoryId = categoryId, investorRatePercent = investorRatePercent, quantity = quantity,
    unit = runCatching { SaleUnit.valueOf(unit) }.getOrDefault(SaleUnit.UNIT),
    lowStockAlert = lowStockAlert, packSize = packSize, createdAt = createdAt,
)

private fun Product.toEntity() = ProductEntity(
    id = id, name = name, barcode = barcode, costCents = costCents, priceCents = priceCents,
    quantity = quantity, unit = unit.name, lowStockAlert = lowStockAlert, expiryDate = expiryDate,
    supplierId = supplierId, investorId = investorId, categoryId = categoryId,
    investorRatePercent = investorRatePercent, packSize = packSize,
    imagePath = imagePath, createdAt = createdAt,
)
