package com.owlex.devmanager.domain.model

/** How a product is sold and counted. */
enum class SaleUnit { UNIT, KILOGRAM, LITER }

data class Supplier(val id: Long, val name: String, val phone: String? = null, val productCount: Int = 0)

data class Investor(val id: Long, val name: String, val phone: String? = null)

/** One product owned by an investor, with what the shop earned from it as commission. */
data class InvestorProductStat(
    val productId: Long,
    val name: String,
    val quantity: Double,
    val unit: String,
    val costCents: Long,
    /** The shop's cut of the profit, in percent. */
    val commissionPercent: Double,
    val soldQuantity: Double,
    val revenueCents: Long,
    val commissionCents: Long,
    /** Quantity and cost value of this product that was written off; the investor bears it. */
    val writtenOffQuantity: Double = 0.0,
    val lossCents: Long = 0,
) {
    val stockValueCents: Long get() = Math.round(quantity * costCents)
}

/**
 * An investor owns the stock they fund; the shop keeps only a commission on the profit and carries no loss.
 * Two separate ledgers: what the shop owes the investor from sales, and what the investor owes the shop for purchases.
 */
data class InvestorAccount(
    val investor: Investor,
    val products: List<InvestorProductStat>,
    val payoutCents: Long,
    val debtCents: Long,
    val repaidCents: Long,
    /** Cost of the investor's stock written off (damaged, expired, lost): their loss, never the shop's. */
    val lossCents: Long = 0,
) {
    val stockValueCents: Long get() = products.sumOf { it.stockValueCents }
    val revenueCents: Long get() = products.sumOf { it.revenueCents }
    val commissionCents: Long get() = products.sumOf { it.commissionCents }
    /** Sales money that belongs to the investor: everything sold except the shop's commission. */
    val dueCents: Long get() = revenueCents - commissionCents
    /** Positive: the shop owes the investor; negative: the investor was paid in advance. */
    val owedToInvestorCents: Long get() = dueCents - payoutCents
    /** Positive: the investor owes the shop for purchases it paid; negative: repaid more than owed. */
    val owesShopCents: Long get() = debtCents - repaidCents
}

enum class InvestorHistoryKind { PAYOUT, DEBT, REPAYMENT }

data class InvestorHistoryRecord(val dateMillis: Long, val amountCents: Long, val kind: InvestorHistoryKind, val note: String? = null)

data class Category(val id: Long, val name: String)

enum class ExpiryStatus { NONE, NORMAL, SOON, EXPIRED }

data class Product(
    val id: Long = 0,
    val name: String,
    val imagePath: String? = null,
    val costCents: Long,
    val priceCents: Long,
    val barcode: String? = null,
    /** Expiry day as epoch millis (UTC midnight). */
    val expiryDate: Long? = null,
    val supplierId: Long? = null,
    val investorId: Long? = null,
    val categoryId: Long? = null,
    val investorRatePercent: Double? = null,
    val quantity: Double = 0.0,
    val unit: SaleUnit = SaleUnit.UNIT,
    val lowStockAlert: Double = 0.0,
    /** Units in one pack; 0 when the product is not bought in packs. */
    val packSize: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val profitCents: Long get() = priceCents - costCents

    /** Profit of the whole stock if all of it sells: quantity times the profit per unit. */
    val stockProfitCents: Long get() = Math.round(quantity * profitCents)

    /** What the whole stock cost to buy: quantity times the purchase price. */
    val stockCostCents: Long get() = Math.round(quantity * costCents)
    /** Profit of one pack if all of it sells. */
    val packProfitCents: Long get() = Math.round(packSize * profitCents)

    val hasPack: Boolean get() = packSize > 0

    /** What one pack costs to buy: pack size times the purchase price. */
    val packCostCents: Long get() = Math.round(packSize * costCents)

    /** What one pack sells for: pack size times the selling price. */
    val packPriceCents: Long get() = Math.round(packSize * priceCents)
    val isLowStock: Boolean get() = lowStockAlert > 0 && quantity <= lowStockAlert
    fun isExpired(now: Long = System.currentTimeMillis()): Boolean = expiryDate != null && expiryDate < now - DAY_MS

    /** Normal, SOON when it expires within [SOON_DAYS] days, EXPIRED once the expiry day has passed. */
    fun expiryStatus(now: Long = System.currentTimeMillis()): ExpiryStatus = when {
        expiryDate == null -> ExpiryStatus.NONE
        isExpired(now) -> ExpiryStatus.EXPIRED
        expiryDate - now <= SOON_DAYS * DAY_MS -> ExpiryStatus.SOON
        else -> ExpiryStatus.NORMAL
    }

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
        const val SOON_DAYS = 30L
    }
}

/** What one supplier means for the shop: money spent, money earned from their products, and what is still owed. */
data class SupplierAccount(
    val supplier: Supplier,
    val purchasedCents: Long,
    val paidCents: Long,
    val salesCents: Long,
) {
    /** Positive: the shop owes the supplier. Negative: the shop paid extra and the supplier owes the shop. */
    val balanceCents: Long get() = purchasedCents - paidCents

    /** Still owed to the supplier; never negative. */
    val debtCents: Long get() = balanceCents.coerceAtLeast(0)

    /** Extra money the shop paid, which the supplier owes back; never negative. */
    val creditCents: Long get() = (-balanceCents).coerceAtLeast(0)
}

data class PurchaseItemRecord(val name: String, val quantity: Double, val unitCostCents: Long)

data class PurchaseRecord(
    val dateMillis: Long,
    val totalCents: Long,
    val paidCents: Long,
    val items: List<PurchaseItemRecord> = emptyList(),
)

/** One product bought in a purchase. */
data class PurchaseLine(val productId: Long, val name: String, val quantity: Double, val unitCostCents: Long)

data class PaymentRecord(val dateMillis: Long, val amountCents: Long)

/** Latest purchases and debt payments of one supplier, newest first; used for the printed statement. */
data class SupplierStatement(val purchases: List<PurchaseRecord>, val payments: List<PaymentRecord>)

/** One line of a supplier's history: a purchase or a debt payment. */
sealed interface HistoryEntry {
    val dateMillis: Long

    data class Purchase(val record: PurchaseRecord) : HistoryEntry {
        override val dateMillis: Long get() = record.dateMillis
    }

    data class Payment(val record: PaymentRecord) : HistoryEntry {
        override val dateMillis: Long get() = record.dateMillis
    }
}

data class Client(val id: Long, val name: String, val phone: String? = null)

/** What one client owes: [totalCents] bought (sales and debts added by hand) minus [paidCents] paid so far. */
data class ClientAccount(val client: Client, val totalCents: Long, val paidCents: Long) {
    /** Positive: the client owes the shop. Negative: the client paid extra and the shop owes them. */
    val balanceCents: Long get() = totalCents - paidCents
    val debtCents: Long get() = balanceCents.coerceAtLeast(0)
    val creditCents: Long get() = (-balanceCents).coerceAtLeast(0)
}

/** One line of a sale being built: [quantity] of [productName] at [unitPriceCents]. */
data class SaleLine(val productId: Long, val productName: String, val quantity: Double, val unitPriceCents: Long, val unitCostCents: Long)

data class ClientSaleItem(val name: String, val quantity: Double, val unitPriceCents: Long)

/** One sale to a client; [paidCents] is what was paid at the time, the rest became debt. */
data class ClientSaleRecord(val dateMillis: Long, val totalCents: Long, val paidCents: Long, val items: List<ClientSaleItem> = emptyList())

/** Money moved on a client account by hand: [amountCents] is positive for a payment received, negative for a debt added. */
data class ClientEntryRecord(val dateMillis: Long, val amountCents: Long)

/** Latest sales and account entries of one client, newest first; used for the PDF statement. */
data class ClientStatement(val sales: List<ClientSaleRecord>, val entries: List<ClientEntryRecord>)

/** One line of a client history: a sale or a payment / debt entry. */
sealed interface ClientHistoryEntry {
    val dateMillis: Long

    data class Sale(val record: ClientSaleRecord) : ClientHistoryEntry {
        override val dateMillis: Long get() = record.dateMillis
    }

    data class Entry(val record: ClientEntryRecord) : ClientHistoryEntry {
        override val dateMillis: Long get() = record.dateMillis
    }
}

enum class WriteOffReason { EXPIRED, DAMAGED, LOST }
