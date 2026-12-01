package com.owlex.devmanager.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

/** Removes the sample data added from Settings, found by the sample names; anything else the user created stays. */
@Dao
abstract class DemoDao {
    @Query(
        "DELETE FROM sales WHERE id IN (SELECT saleId FROM sale_items WHERE productId IN " +
            "(SELECT id FROM products WHERE name IN (:products)))",
    )
    protected abstract suspend fun deleteSales(products: List<String>)

    @Query(
        "DELETE FROM purchase_items WHERE purchaseId IN (SELECT id FROM purchases WHERE supplierId IN " +
            "(SELECT id FROM suppliers WHERE name IN (:suppliers)))",
    )
    protected abstract suspend fun deletePurchaseItems(suppliers: List<String>)

    @Query("DELETE FROM purchases WHERE supplierId IN (SELECT id FROM suppliers WHERE name IN (:suppliers))")
    protected abstract suspend fun deletePurchases(suppliers: List<String>)

    @Query("DELETE FROM supplier_payments WHERE supplierId IN (SELECT id FROM suppliers WHERE name IN (:suppliers))")
    protected abstract suspend fun deleteSupplierPayments(suppliers: List<String>)

    @Query("DELETE FROM investor_entries WHERE investorId IN (SELECT id FROM investors WHERE name IN (:investors))")
    protected abstract suspend fun deleteInvestorEntries(investors: List<String>)

    @Query("DELETE FROM investor_payments WHERE investorId IN (SELECT id FROM investors WHERE name IN (:investors))")
    protected abstract suspend fun deleteInvestorPayments(investors: List<String>)

    @Query("DELETE FROM stock_writeoffs WHERE productName IN (:products)")
    protected abstract suspend fun deleteWriteOffs(products: List<String>)

    @Query("DELETE FROM investors WHERE name IN (:investors)")
    protected abstract suspend fun deleteInvestors(investors: List<String>)

    @Query("DELETE FROM products WHERE name IN (:products)")
    protected abstract suspend fun deleteProducts(products: List<String>)

    @Query("DELETE FROM buyers WHERE name IN (:clients)")
    protected abstract suspend fun deleteClients(clients: List<String>)

    @Query("DELETE FROM suppliers WHERE name IN (:suppliers)")
    protected abstract suspend fun deleteSuppliers(suppliers: List<String>)

    @Query("DELETE FROM categories WHERE name IN (:categories)")
    protected abstract suspend fun deleteCategories(categories: List<String>)

    /** Sales first (their items go with them), then the people and stock they pointed at. */
    @Transaction
    open suspend fun clear(
        products: List<String>, suppliers: List<String>, clients: List<String>,
        categories: List<String>, investors: List<String>,
    ) {
        deleteSales(products)
        deletePurchaseItems(suppliers)
        deletePurchases(suppliers)
        deleteSupplierPayments(suppliers)
        deleteInvestorEntries(investors)
        deleteInvestorPayments(investors)
        deleteWriteOffs(products)
        deleteInvestors(investors)
        deleteProducts(products)
        deleteClients(clients)
        deleteSuppliers(suppliers)
        deleteCategories(categories)
    }
}
