package com.owlex.devmanager.ui.screens.inventory

import androidx.compose.foundation.lazy.itemsIndexed
import com.owlex.devmanager.ui.components.Reveal
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import com.owlex.devmanager.domain.model.Category
import com.owlex.devmanager.domain.model.ExpiryStatus
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppField
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.LocalImage
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.marquee
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.components.AddFab
import com.owlex.devmanager.ui.components.pressScale
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize

@Composable
fun InventoryScreen(query: String, modifier: Modifier = Modifier, vm: InventoryViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(query) { vm.setQuery(query) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }
    var writingOff by remember { mutableStateOf<Product?>(null) }
    val inset = LocalBottomBarInset.current
    // Each opening of the sheet gets a fresh form view model.
    var formId by rememberSaveable { mutableIntStateOf(0) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showNewCategory by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    val sp = AppTheme.spacing
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    Column(modifier.fillMaxSize()) {
        Reveal(entered, 0) {
        CategoryStrip(
            categories = state.categories,
            selectedId = state.selectedCategoryId,
            editing = state.editingCategories,
            onSelect = vm::selectCategory,
            onLongPress = vm::startEditingCategories,
            onDelete = { deleting = it },
            onAdd = { showNewCategory = true },
            onDone = vm::stopEditingCategories,
            filterActive = state.filter != StockFilter.ALL,
            onFilterClick = { showFilters = true },
            modifier = Modifier.padding(vertical = sp.sm),
        )
        }
        if (showFilters) {
            AppDialog(
                title = stringResource(R.string.filter_title),
                onDismissRequest = { showFilters = false },
                confirmText = stringResource(R.string.common_ok),
                onConfirm = { showFilters = false },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StockFilter.entries.forEach { f ->
                        Chip(
                            label = stringResource(
                                when (f) {
                                    StockFilter.ALL -> R.string.filter_all
                                    StockFilter.LOW -> R.string.filter_low
                                    StockFilter.OUT -> R.string.filter_out
                                    StockFilter.SOON -> R.string.filter_soon
                                    StockFilter.EXPIRED -> R.string.filter_expired
                                },
                            ),
                            selected = f == state.filter,
                            onClick = { vm.selectFilter(f) },
                            onLongClick = {},
                        )
                    }
                }
            }
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) {
        Box(Modifier.fillMaxSize()) {
            when {
                !state.loaded -> Unit
                state.products.isEmpty() -> EmptyState(
                    icon = R.drawable.ix_linear_box,
                    title = stringResource(R.string.inv_empty_title),
                    message = stringResource(R.string.inv_empty_msg),
                    modifier = Modifier.fillMaxSize().padding(bottom = inset),
                )
                else -> LazyColumn(
                    Modifier.fillMaxSize().fadingEdges(bottom = inset),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = sp.md, end = sp.md, top = 26.dp, bottom = inset + 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(sp.sm),
                ) {
                    itemsIndexed(state.products, key = { _, p -> p.id }) { index, product ->
                        Reveal(entered, 180 + index.coerceAtMost(8) * 55) {
                            ProductRow(
                                product,
                                ownerName = product.investorId?.let { state.investorNames[it] },
                                onEdit = { formId++; editingId = product.id; showForm = true },
                                onDelete = { deletingProduct = product },
                                onWriteOff = { writingOff = product },
                            )
                        }
                    }
                }
            }
            AddFab(
                onClick = { formId++; editingId = null; showForm = true },
                description = stringResource(R.string.a11y_add_product),
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = inset + 16.dp),
            )
        }
        }
    }
    deletingProduct?.let { product ->
        AppDialog(
            title = stringResource(R.string.prod_delete_title),
            onDismissRequest = { deletingProduct = null },
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { vm.deleteProduct(product.id); deletingProduct = null },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.prod_delete_msg, product.name)) }
    }
    writingOff?.let { product ->
        var qty by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf(0) }
        val amount = com.owlex.devmanager.ui.parseAmount(qty)
        val valid = amount != null && amount > 0 && amount <= product.quantity
        val owner = product.investorId?.let { state.investorNames[it] }
        AppDialog(
            title = stringResource(R.string.writeoff_title, product.name),
            onDismissRequest = { writingOff = null },
            confirmText = stringResource(R.string.writeoff_confirm),
            onConfirm = {
                if (valid) {
                    vm.writeOff(product.id, amount!!, com.owlex.devmanager.domain.model.WriteOffReason.entries[reason])
                    writingOff = null
                }
            },
            dismissText = stringResource(R.string.common_cancel),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppField(
                    qty, { qty = it }, stringResource(R.string.writeoff_quantity, formatQuantity(product.quantity)),
                    isError = qty.isNotEmpty() && !valid,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                )
                com.owlex.devmanager.ui.components.AppSegmented(
                    listOf(stringResource(R.string.writeoff_expired), stringResource(R.string.writeoff_damaged), stringResource(R.string.writeoff_lost)),
                    reason, { reason = it },
                )
                Text(
                    if (owner != null) stringResource(R.string.writeoff_bears_investor, owner) else stringResource(R.string.writeoff_bears_shop),
                    style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                )
            }
        }
    }
    if (showNewCategory) {
        var name by remember { mutableStateOf("") }
        AppDialog(
            title = stringResource(R.string.cat_add_title),
            onDismissRequest = { showNewCategory = false },
            confirmText = stringResource(R.string.common_add),
            onConfirm = { vm.addCategory(name); showNewCategory = false },
            dismissText = stringResource(R.string.common_cancel),
        ) { AppField(name, { name = it }, stringResource(R.string.cat_name)) }
    }
    deleting?.let { category ->
        AppDialog(
            title = stringResource(R.string.cat_delete_title),
            onDismissRequest = { deleting = null },
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { vm.deleteCategory(category.id); deleting = null },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.cat_delete_msg, category.name)) }
    }
    if (showForm) {
        ProductFormSheet(
            productId = editingId,
            onDismiss = { showForm = false },
            vm = hiltViewModel(key = "product_form_$formId"),
        )
    }
}

@Composable
private fun ProductRow(product: Product, ownerName: String?, onEdit: () -> Unit, onDelete: () -> Unit, onWriteOff: () -> Unit) {
    val p = AppTheme.palette
    val cs = MaterialTheme.colorScheme
    val qty = formatQuantity(product.quantity)
    val unit = stringResource(unitShortRes(product.unit))
    val status = product.expiryStatus()
    val expiryColor = when (status) {
        ExpiryStatus.EXPIRED -> cs.error
        ExpiryStatus.SOON -> AppTheme.extra.warning
        else -> p.muted
    }
    // Red card for expired or sold out products, yellow for low stock or expiring soon (design system colors).
    val danger = status == ExpiryStatus.EXPIRED || product.quantity <= 0
    val warn = !danger && (product.isLowStock || status == ExpiryStatus.SOON)
    val cardBg = when { danger -> cs.errorContainer; warn -> AppTheme.extra.warningContainer; else -> cs.surface }
    val cardBorder = when {
        danger -> cs.error.copy(alpha = 0.45f)
        warn -> AppTheme.extra.warning.copy(alpha = 0.45f)
        else -> p.panelBorder
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(cardBg, AppShape.card)
            .border(1.dp, cardBorder, AppShape.card)
            .padding(10.dp)
            .height(if (ownerName != null) 136.dp else 118.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LocalImage(product.imagePath, Modifier.fillMaxHeight().width(120.dp).clip(AppShape.tile))
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Text(
                    product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                    modifier = Modifier.weight(1f).marquee(),
                )
                when {
                    status == ExpiryStatus.EXPIRED -> StatusChip(stringResource(R.string.inv_expired), StatusType.Error)
                    product.isLowStock -> StatusChip(stringResource(R.string.inv_low_stock_chip, qty, unit), StatusType.Warning)
                    else -> StatusChip(stringResource(R.string.inv_in_stock_chip, qty, unit), StatusType.Success)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                product.expiryDate?.let {
                    Text(
                        stringResource(R.string.inv_expires, formatDate(it)),
                        style = MaterialTheme.typography.bodySmall, color = expiryColor, maxLines = 1,
                    )
                }
                Text(
                    stringResource(R.string.inv_cost, formatMoney(product.costCents)),
                    style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1,
                )
                Text(
                    stringResource(
                        R.string.inv_total_profit,
                        // Owned stock earns the shop only its commission share of the profit.
                        formatMoney(
                            if (product.investorId != null) Math.round(product.stockProfitCents * (product.investorRatePercent ?: 0.0) / 100.0)
                            else product.stockProfitCents,
                        ),
                    ),
                    style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1,
                )
                // Stock funded by an investor belongs to them; the shop only earns its commission.
                ownerName?.let {
                    Text(
                        stringResource(R.string.inv_owner, it),
                        style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = cs.primary, maxLines = 1,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatMoney(product.priceCents), style = MaterialTheme.typography.titleLarge,
                    color = cs.primary, maxLines = 1, modifier = Modifier.weight(1f),
                )
                WriteOffButton(onWriteOff)
                Spacer(Modifier.width(8.dp))
                DeleteButton(onDelete)
                Spacer(Modifier.width(8.dp))
                EditButton(onEdit)
            }
        }
    }
}

@Composable
private fun DeleteButton(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.9f)
            .size(36.dp)
            .border(1.dp, cs.error, CircleShape)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ix_linear_trash), stringResource(R.string.a11y_delete_product),
            tint = cs.error, modifier = Modifier.size(IconSize.md),
        )
    }
}

@Composable
private fun WriteOffButton(onClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.9f)
            .size(36.dp)
            .border(1.dp, p.ink, CircleShape)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ix_linear_box_remove), stringResource(R.string.a11y_write_off),
            tint = p.ink, modifier = Modifier.size(IconSize.md),
        )
    }
}

@Composable
private fun EditButton(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.9f)
            .size(36.dp)
            .background(cs.primary, CircleShape)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ix_linear_edit_2), stringResource(R.string.a11y_edit_product),
            tint = cs.onPrimary, modifier = Modifier.size(IconSize.md),
        )
    }
}

fun unitShortRes(unit: SaleUnit): Int = when (unit) {
    SaleUnit.UNIT -> R.string.unit_unit_short
    SaleUnit.KILOGRAM -> R.string.unit_kg_short
    SaleUnit.LITER -> R.string.unit_liter_short
}
