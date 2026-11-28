package com.owlex.devmanager.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlex.devmanager.domain.model.ExpiryStatus
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.domain.repository.ProductRepository
import com.owlex.devmanager.domain.repository.PurchaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class AlertKind { EXPIRED, OUT_OF_STOCK, LOW_STOCK, EXPIRING, DEBT }

/** One alert, derived from the current data: nothing is stored, so it disappears when the problem is fixed. */
data class AppNotification(
    val kind: AlertKind,
    val name: String,
    val quantity: Double = 0.0,
    val unit: SaleUnit = SaleUnit.UNIT,
    val cents: Long = 0,
    val dateMillis: Long = 0,
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    products: ProductRepository,
    purchases: PurchaseRepository,
) : ViewModel() {

    val notifications: StateFlow<List<AppNotification>> = combine(
        products.observeAll(), purchases.observeAccounts(),
    ) { all, accounts ->
        buildList {
            all.filter { it.expiryStatus() == ExpiryStatus.EXPIRED }
                .forEach { add(AppNotification(AlertKind.EXPIRED, it.name, dateMillis = it.expiryDate ?: 0)) }
            all.filter { it.quantity <= 0 && it.lowStockAlert > 0 }
                .forEach { add(AppNotification(AlertKind.OUT_OF_STOCK, it.name)) }
            all.filter { it.isLowStock && it.quantity > 0 }
                .forEach { add(AppNotification(AlertKind.LOW_STOCK, it.name, it.quantity, it.unit)) }
            all.filter { it.expiryStatus() == ExpiryStatus.SOON }
                .forEach { add(AppNotification(AlertKind.EXPIRING, it.name, dateMillis = it.expiryDate ?: 0)) }
            accounts.filter { it.debtCents > 0 }
                .forEach { add(AppNotification(AlertKind.DEBT, it.supplier.name, cents = it.debtCents)) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
