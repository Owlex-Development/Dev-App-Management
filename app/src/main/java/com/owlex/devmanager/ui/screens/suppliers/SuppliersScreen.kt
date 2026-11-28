package com.owlex.devmanager.ui.screens.suppliers

import com.owlex.devmanager.ui.components.Reveal
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedVisibility
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.domain.model.HistoryEntry
import com.owlex.devmanager.domain.model.Supplier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import com.owlex.devmanager.ui.productCountText
import androidx.compose.material3.rememberModalBottomSheetState
import com.owlex.devmanager.ui.components.AppListItem
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.owlex.devmanager.ui.components.LocalImage
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SupplierAccount
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.components.AddFab
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppAccordion
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.AppDropdown
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppTabs
import com.owlex.devmanager.ui.components.AvatarIcon
import com.owlex.devmanager.ui.components.marquee
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.fadingEdges
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import com.owlex.devmanager.ui.screens.inventory.unitShortRes
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersScreen(query: String, modifier: Modifier = Modifier, vm: SuppliersViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(query) { vm.setQuery(query) }
    // Tab ids: 0 Purchase, 1 Suppliers, 2 Accounts; the default order opens on Suppliers. The user can reorder them with a long press.
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    var order by remember { mutableStateOf(loadTabOrder(prefs.getString(TabOrderKey, null))) }
    var movingPos by remember { mutableStateOf<Int?>(null) }
    // The page always opens on the first tab of the saved order.
    var tab by rememberSaveable { mutableStateOf(order[0]) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Supplier?>(null) }
    var deleting by remember { mutableStateOf<Supplier?>(null) }
    val inset = LocalBottomBarInset.current
    val sp = AppTheme.spacing
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(modifier.fillMaxSize()) {
        val tabNames = listOf(
            stringResource(R.string.tab_purchase), stringResource(R.string.tab_suppliers),
            stringResource(R.string.tab_accounts),
        )
        Reveal(entered, 0) {
        AppTabs(
            titles = order.map { tabNames[it] },
            selected = order.indexOf(tab),
            onSelect = { tab = order[it] },
            onLongPress = { movingPos = it },
        )
        }
        Reveal(entered, 90, Modifier.weight(1f).fillMaxWidth()) {
        Box(Modifier.fillMaxSize()) {
            when (tab) {
                0 -> PurchaseTab(state, vm, inset)
                1 -> SuppliersTab(
                    state, inset = inset, onAdd = { showAdd = true },
                    onEdit = { editing = it }, onDelete = { deleting = it },
                )
                else -> AccountsTab(state, vm, inset)
            }
            if (tab == 1) {
                AddFab(
                    onClick = { showAdd = true },
                    description = stringResource(R.string.a11y_add_supplier),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = inset + 16.dp),
                )
            }
        }
        }
    }
    movingPos?.let { from ->
        val names = listOf(
            stringResource(R.string.tab_purchase), stringResource(R.string.tab_suppliers),
            stringResource(R.string.tab_accounts),
        )
        AppBottomSheet(
            onDismissRequest = { movingPos = null },
            title = stringResource(R.string.tab_move_title, names[order[from]]),
        ) {
            order.forEachIndexed { to, id ->
                if (to != from) {
                    AppListItem(
                        names[id],
                        onClick = {
                            order = order.toMutableList().also { it[from] = order[to]; it[to] = order[from] }
                            prefs.edit().putString(TabOrderKey, order.joinToString(",")).apply()
                            movingPos = null
                        },
                    )
                }
            }
        }
    }
    if (showAdd || editing != null) {
        val target = editing
        AddSupplierSheet(
            initial = target,
            onDismiss = { showAdd = false; editing = null },
            onSave = { name, phone ->
                if (target != null) vm.updateSupplier(target.id, name, phone) else vm.addSupplier(name, phone)
                showAdd = false
                editing = null
            },
        )
    }
    deleting?.let { supplier ->
        AppDialog(
            title = stringResource(R.string.sup_delete_title),
            onDismissRequest = { deleting = null },
            confirmText = stringResource(R.string.sup_delete),
            onConfirm = { vm.deleteSupplier(supplier.id); deleting = null },
            dismissText = stringResource(R.string.common_cancel),
        ) { Text(stringResource(R.string.sup_delete_message, supplier.name)) }
    }
}

private const val TabOrderKey = "suppliers_tab_order_v2"

/** Reads a saved permutation of the tab ids; anything invalid falls back to the default order. */
private fun loadTabOrder(saved: String?): List<Int> {
    val parsed = saved?.split(",")?.mapNotNull { it.toIntOrNull() }
    return if (parsed != null && parsed.sorted() == listOf(0, 1, 2)) parsed else listOf(1, 0, 2)
}

@Composable
private fun SuppliersTab(
    state: SuppliersUiState, inset: androidx.compose.ui.unit.Dp, onAdd: () -> Unit,
    onEdit: (Supplier) -> Unit, onDelete: (Supplier) -> Unit,
) {
    val sp = AppTheme.spacing
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    if (state.suppliers.isEmpty()) {
        EmptyState(
            icon = R.drawable.ix_linear_truck,
            title = stringResource(R.string.sup_empty_title),
            modifier = Modifier.fillMaxSize(),
            message = stringResource(R.string.sup_empty_message),
            actionText = stringResource(R.string.sup_save),
            onAction = onAdd,
        )
        return
    }
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + 88.dp),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(state.visibleSuppliers, key = { it.id }) { supplier ->
            val context = LocalContext.current
            AppCard(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { expandedId = if (expandedId == supplier.id) null else supplier.id },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarIcon(R.drawable.ix_bold_shop)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            supplier.name, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.ink,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            supplier.phone ?: stringResource(R.string.sup_no_phone),
                            style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (supplier.phone != null) {
                        GreenButton(R.drawable.ix_linear_message, stringResource(R.string.a11y_whatsapp)) {
                            openWhatsAppChat(context, supplier.phone)
                        }
                        Spacer(Modifier.width(8.dp))
                        GreenButton(R.drawable.ix_linear_call, stringResource(R.string.a11y_call)) { dial(context, supplier.phone) }
                    }
                }
                // Tapping the card slides the actions open.
                AnimatedVisibility(visible = expandedId == supplier.id) {
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardAction(R.drawable.ix_linear_edit_2, stringResource(R.string.sup_edit), AppTheme.palette.ink, Modifier.weight(1f)) {
                            onEdit(supplier)
                        }
                        CardAction(R.drawable.ix_linear_trash, stringResource(R.string.sup_delete), MaterialTheme.colorScheme.error, Modifier.weight(1f)) {
                            onDelete(supplier)
                        }
                    }
                }
            }
        }
    }
}

/** Labeled action inside an expanded supplier card. */
@Composable
internal fun CardAction(icon: Int, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .heightIn(min = MinTouch)
            .clip(AppShape.tile)
            .border(1.dp, AppTheme.palette.panelBorder, AppShape.tile)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(icon), null, tint = color, modifier = Modifier.size(IconSize.md))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
internal fun GreenButton(icon: Int, description: String, onClick: () -> Unit) {
    val green = AppTheme.extra.success
    Box(
        Modifier
            .size(MinTouch)
            .clip(CircleShape)
            .background(green, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon), description,
            tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(IconSize.md),
        )
    }
}

/** Opens the phone app with the number filled in; the user still presses call. */
internal fun dial(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No dialer installed; nothing to do.
    }
}

@Composable
private fun PurchaseTab(state: SuppliersUiState, vm: SuppliersViewModel, inset: androidx.compose.ui.unit.Dp) {
    val sp = AppTheme.spacing
    var showCart by rememberSaveable { mutableStateOf(false) }
    if (state.suppliers.isEmpty()) {
        EmptyState(
            icon = R.drawable.ix_linear_truck,
            title = stringResource(R.string.sup_pick_empty),
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    val cartOpen = state.cart.isNotEmpty()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.padding(start = sp.md, end = sp.md, top = sp.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                AppDropdown(
                    options = state.suppliers.map { it.name },
                    trailing = state.suppliers.map { productCountText(it.productCount) },
                    selectedIndex = state.suppliers.indexOfFirst { it.id == state.selected?.id },
                    onSelect = { vm.select(state.suppliers[it].id) },
                    placeholder = stringResource(R.string.sup_pick),
                    modifier = Modifier.weight(1f),
                )
                // Puts the supplier's low stock products in the cart.
                AppOutlinedButton(
                    stringResource(R.string.sup_reorder, state.lowStockProducts.size),
                    onClick = vm::reorderLowStock,
                    enabled = state.lowStockProducts.isNotEmpty(),
                )
            }
            if (state.products.isEmpty()) {
                EmptyState(
                    icon = R.drawable.ix_linear_box,
                    title = stringResource(R.string.sup_products_empty),
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth().fadingEdges(bottom = inset),
                    contentPadding = PaddingValues(
                        start = sp.md, end = sp.md, top = 26.dp, bottom = inset + if (cartOpen) 88.dp else sp.md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(sp.sm),
                ) {
                    items(state.products, key = { it.id }) { product ->
                        ProductLine(product, state.inCart(product.id), onAdd = { vm.addToCart(product) })
                    }
                }
            }
        }
        if (cartOpen) {
            CartBar(
                count = state.cart.size, totalCents = state.cartTotalCents,
                onClick = { showCart = true },
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = sp.md).padding(bottom = inset + 4.dp),
            )
        }
    }
    if (showCart && cartOpen) {
        CartSheet(state, vm, onDismiss = { showCart = false })
    } else if (showCart) {
        showCart = false
    }
}

@Composable
internal fun CartBar(count: Int, totalCents: Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(p.ink, AppShape.card)
            .clip(AppShape.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ix_linear_shopping_cart), null, tint = p.onInk, modifier = Modifier.size(IconSize.md))
        Spacer(Modifier.width(12.dp))
        Text(
            stringResource(R.string.cart_bar_items, count),
            style = MaterialTheme.typography.titleMedium, color = p.onInk, modifier = Modifier.weight(1f),
        )
        Text(formatMoney(totalCents), style = MaterialTheme.typography.titleMedium, color = p.onInk)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartSheet(state: SuppliersUiState, vm: SuppliersViewModel, onDismiss: () -> Unit) {
    val total = state.cartTotalCents
    var paidText by remember(total) { mutableStateOf(plainMoney(total)) }
    val paid = parseCents(paidText)
    val green = AppTheme.extra.success
    val muted = AppTheme.palette.muted
    val sp = AppTheme.spacing
    // Opens like the add-product sheet; only the product list scrolls, the totals and the buy button stay in place.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.cart_title), sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().imePadding().heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.8f),
            verticalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            Text(
                stringResource(R.string.cart_clear),
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button) { vm.clearCart(); onDismiss() }
                    .padding(vertical = 10.dp),
            )
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                state.cart.forEach { line -> CartLineCard(line, vm) }
            }
            TotalRow(stringResource(R.string.cart_total), formatMoney(total), AppTheme.palette.ink)
            TotalRow(stringResource(R.string.cart_total_profit), formatMoney(state.cartProfitCents), green)
            AppField(
                paidText, { paidText = it }, stringResource(R.string.cart_paid), Modifier.fillMaxWidth(),
                isError = paid == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            // The balance is always shown: a debt is red, extra paid money (the supplier owes the shop) is green.
            val previous = state.previousBalanceCents
            val after = previous + total - (paid ?: total)
            TotalRow(
                stringResource(if (previous >= 0) R.string.cart_previous_debt else R.string.cart_previous_credit),
                formatMoney(kotlin.math.abs(previous)), balanceColor(previous, green),
            )
            TotalRow(
                stringResource(if (after >= 0) R.string.cart_owed_after else R.string.cart_credit_after),
                formatMoney(kotlin.math.abs(after)), balanceColor(after, green),
            )
            AppButton(
                stringResource(R.string.cart_buy),
                onClick = { vm.buy(paid ?: total); onDismiss() },
                enabled = paid != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CartLineCard(line: CartLine, vm: SuppliersViewModel) {
    val product = line.product
    val unit = stringResource(unitShortRes(product.unit))
    val muted = AppTheme.palette.muted
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalImage(product.imagePath, Modifier.size(56.dp).clip(AppShape.tile))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = AppTheme.palette.ink,
                )
                Text(
                    stringResource(
                        R.string.cart_line_calc, formatQuantity(line.quantity), unit,
                        formatMoney(product.costCents), formatMoney(line.costCents),
                    ),
                    style = MaterialTheme.typography.bodyMedium, color = muted,
                )
                line.packs?.let {
                    Text(
                        stringResource(R.string.cart_packs, formatQuantity(it)),
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                }
                Text(
                    stringResource(R.string.cart_line_profit, formatMoney(line.profitCents)),
                    style = MaterialTheme.typography.bodyMedium, color = AppTheme.extra.success,
                )
            }
            FieldIconButton(R.drawable.ix_linear_minus, stringResource(R.string.a11y_remove_from_cart)) {
                vm.removeFromCart(product)
            }
            Text(
                formatQuantity(line.quantity),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = AppTheme.palette.ink, textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 36.dp),
            )
            FieldIconButton(R.drawable.ix_linear_add, stringResource(R.string.a11y_add_to_cart)) {
                vm.addToCart(product)
            }
        }
    }
}

@Composable
private fun balanceColor(balance: Long, credit: Color): Color = when {
    balance > 0 -> MaterialTheme.colorScheme.error
    balance < 0 -> credit
    else -> AppTheme.palette.ink
}

@Composable
internal fun TotalRow(label: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun ProductLine(product: Product, inCart: Double, onAdd: () -> Unit) {
    val muted = AppTheme.palette.muted
    val unit = stringResource(unitShortRes(product.unit))
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalImage(product.imagePath, Modifier.size(84.dp).clip(AppShape.tile))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = AppTheme.palette.ink,
                )
                Text(
                    stringResource(R.string.sup_stock, formatQuantity(product.quantity), unit),
                    style = MaterialTheme.typography.bodyMedium, color = muted,
                )
                Text(
                    stringResource(R.string.sup_cost_price, formatMoney(product.costCents), formatMoney(product.priceCents)),
                    style = MaterialTheme.typography.bodyMedium, color = muted,
                )
                if (product.hasPack) {
                    Text(
                        stringResource(
                            R.string.sup_pack_line, formatQuantity(product.packSize),
                            formatMoney(product.packCostCents), formatMoney(product.packPriceCents),
                        ),
                        style = MaterialTheme.typography.bodyMedium, color = muted,
                    )
                }
                Text(
                    if (product.hasPack) {
                        stringResource(R.string.sup_pack_profit, formatMoney(product.packProfitCents))
                    } else {
                        stringResource(R.string.sup_unit_profit, formatMoney(product.profitCents))
                    },
                    style = MaterialTheme.typography.bodyMedium, color = AppTheme.extra.success,
                )
                if (inCart > 0) {
                    Text(
                        stringResource(R.string.sup_in_cart, formatQuantity(inCart), unit),
                        style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.ink,
                    )
                }
            }
            FieldIconButton(R.drawable.ix_linear_add, stringResource(R.string.a11y_add_to_cart), onClick = onAdd)
        }
    }
}

@Composable
private fun AccountsTab(state: SuppliersUiState, vm: SuppliersViewModel, inset: androidx.compose.ui.unit.Dp) {
    val sp = AppTheme.spacing
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var paying by remember { mutableStateOf<SupplierAccount?>(null) }
    var history by remember { mutableStateOf<SupplierAccount?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    if (state.accounts.isEmpty()) {
        EmptyState(
            icon = R.drawable.ix_linear_truck,
            title = stringResource(R.string.acc_empty),
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    LazyColumn(
        Modifier.fillMaxSize().fadingEdges(bottom = inset),
        contentPadding = PaddingValues(start = sp.md, end = sp.md, top = 26.dp, bottom = inset + sp.md),
        verticalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        items(state.accounts, key = { it.supplier.id }) { acc ->
            val id = acc.supplier.id
            AppAccordion(
                title = acc.supplier.name,
                leadingIcon = R.drawable.ix_bold_shop,
                expanded = expandedId == id,
                onToggle = { expandedId = if (expandedId == id) null else id },
                badge = when {
                    acc.debtCents > 0 -> {
                        { StatusChip(stringResource(R.string.acc_debt_badge, formatMoney(acc.debtCents)), StatusType.Error) }
                    }
                    // The supplier owes the shop: shown like a debt but in green.
                    acc.creditCents > 0 -> {
                        { StatusChip(stringResource(R.string.acc_credit_badge, formatMoney(acc.creditCents)), StatusType.Success) }
                    }
                    else -> null
                },
            ) {
                TotalRow(stringResource(R.string.acc_purchases), formatMoney(acc.purchasedCents), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.acc_paid), formatMoney(acc.paidCents), AppTheme.palette.ink)
                TotalRow(stringResource(R.string.acc_sales), formatMoney(acc.salesCents), AppTheme.extra.success)
                if (acc.creditCents > 0) {
                    TotalRow(stringResource(R.string.acc_credit), formatMoney(acc.creditCents), AppTheme.extra.success)
                } else {
                    TotalRow(
                        stringResource(R.string.acc_debt), formatMoney(acc.debtCents),
                        if (acc.debtCents > 0) MaterialTheme.colorScheme.error else AppTheme.palette.ink,
                    )
                }
                Spacer(Modifier.height(sp.sm))
                if (acc.debtCents > 0) {
                    AppButton(stringResource(R.string.acc_pay), onClick = { paying = acc }, modifier = Modifier.fillMaxWidth())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FieldIconButton(R.drawable.ix_linear_receipt_text, stringResource(R.string.a11y_history)) { history = acc }
                    // Shares the statement as a PDF through WhatsApp.
                    FieldIconButton(R.drawable.ix_linear_share, stringResource(R.string.a11y_share_statement)) {
                        scope.launch {
                            val statement = vm.statement(acc.supplier.id)
                            val file = withContext(Dispatchers.IO) { StatementPdf.create(context, acc, statement) }
                            shareFileViaWhatsApp(context, file, "application/pdf")
                        }
                    }
                    // Prints the latest purchases and payments of this supplier.
                    FieldIconButton(R.drawable.ix_linear_printer, stringResource(R.string.a11y_print_statement)) {
                        scope.launch { StatementPrinter.print(context, acc, vm.statement(acc.supplier.id)) }
                    }
                }
            }
        }
    }
    history?.let { acc ->
        HistorySheet(acc, vm, onDismiss = { history = null })
    }
    paying?.let { acc ->
        var amount by remember { mutableStateOf(plainMoney(acc.debtCents)) }
        val cents = parseCents(amount)
        AppDialog(
            title = stringResource(R.string.acc_pay_title),
            onDismissRequest = { paying = null },
            confirmText = stringResource(R.string.acc_pay),
            onConfirm = {
                if (cents != null) vm.payDebt(acc.supplier.id, cents.coerceAtMost(acc.debtCents))
                paying = null
            },
            dismissText = stringResource(R.string.common_cancel),
        ) {
            AppField(
                amount, { amount = it }, stringResource(R.string.acc_pay_amount), isError = cents == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSupplierSheet(initial: Supplier?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    ContactSheet(
        title = stringResource(if (initial == null) R.string.sup_add_title else R.string.sup_edit_title),
        nameLabel = stringResource(R.string.sup_name),
        saveText = stringResource(if (initial == null) R.string.sup_save else R.string.sup_save_changes),
        initialName = initial?.name.orEmpty(), initialPhone = initial?.phone.orEmpty(),
        onDismiss = onDismiss, onSave = onSave,
    )
}

/** Name and phone form shared by the Suppliers and Clients pages; the phone can be picked from the contacts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContactSheet(
    title: String, nameLabel: String, saveText: String, initialName: String, initialPhone: String,
    onDismiss: () -> Unit, onSave: (String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var phone by rememberSaveable { mutableStateOf(initialPhone) }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.data?.let { uri ->
            readPickedContact(context, uri)?.let { contact ->
                phone = contact.phone
                if (name.isBlank()) name = contact.name
            }
        }
    }
    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = title,
    ) {
        AppField(name, { name = it }, nameLabel, Modifier.fillMaxWidth())
        AppField(
            phone, { phone = it }, stringResource(R.string.sup_phone), Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            trailing = {
                FieldIconButton(R.drawable.ix_linear_call_add, stringResource(R.string.a11y_pick_contact)) {
                    try {
                        picker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                    } catch (_: ActivityNotFoundException) {
                        // No contacts app installed; the number can still be typed.
                    }
                }
            },
        )
        AppButton(
            saveText,
            onClick = { onSave(name, phone) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistorySheet(account: SupplierAccount, vm: SuppliersViewModel, onDismiss: () -> Unit) {
    var entries by remember { mutableStateOf<List<HistoryEntry>?>(null) }
    LaunchedEffect(account.supplier.id) { entries = vm.history(account.supplier.id) }
    val muted = AppTheme.palette.muted
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.hist_title, account.supplier.name),
        sheetState = sheetState,
        scrollable = true,
    ) {
        val list = entries
        when {
            list == null -> Text(stringResource(R.string.notes_loading), color = muted)
            list.isEmpty() -> Text(stringResource(R.string.stmt_none), color = muted)
            else -> list.forEach { entry ->
                AppCard(Modifier.fillMaxWidth()) {
                    when (entry) {
                        is HistoryEntry.Purchase -> {
                            val r = entry.record
                            Text(
                                stringResource(R.string.hist_purchase, formatDate(r.dateMillis)),
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                                color = AppTheme.palette.ink,
                            )
                            r.items.forEach {
                                Text(
                                    "${it.name} × ${formatQuantity(it.quantity)} @ ${formatMoney(it.unitCostCents)}",
                                    style = MaterialTheme.typography.bodyMedium, color = muted,
                                )
                            }
                            TotalRow(stringResource(R.string.stmt_total), formatMoney(r.totalCents), AppTheme.palette.ink)
                            TotalRow(stringResource(R.string.stmt_paid), formatMoney(r.paidCents), AppTheme.palette.ink)
                            if (r.totalCents > r.paidCents) {
                                TotalRow(
                                    stringResource(R.string.acc_debt), formatMoney(r.totalCents - r.paidCents),
                                    MaterialTheme.colorScheme.error,
                                )
                            } else if (r.paidCents > r.totalCents) {
                                // Extra paid: the supplier owes the shop, shown like a debt but in green.
                                TotalRow(
                                    stringResource(R.string.acc_credit), formatMoney(r.paidCents - r.totalCents),
                                    AppTheme.extra.success,
                                )
                            }
                        }
                        is HistoryEntry.Payment -> {
                            Text(
                                stringResource(R.string.hist_payment, formatDate(entry.record.dateMillis)),
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                                color = AppTheme.palette.ink,
                            )
                            TotalRow(stringResource(R.string.stmt_amount), formatMoney(entry.record.amountCents), AppTheme.extra.success)
                        }
                    }
                }
            }
        }
    }
}
