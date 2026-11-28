package com.owlex.devmanager.ui.screens.pos

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.journeyapps.barcodescanner.ScanContract
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.Product
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.fadingEdges
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.screens.suppliers.CartBar
import com.owlex.devmanager.ui.components.AppAccordion
import com.owlex.devmanager.ui.components.StatusChip
import com.owlex.devmanager.ui.components.StatusType
import com.owlex.devmanager.ui.components.AppOutlinedButton
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppCard
import com.owlex.devmanager.ui.components.AppField
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextAlign
import com.owlex.devmanager.ui.screens.suppliers.TotalRow
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.screens.inventory.Chip
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.components.EmptyState
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.Reveal
import com.owlex.devmanager.ui.components.LocalImage
import com.owlex.devmanager.ui.components.marquee
import com.owlex.devmanager.ui.components.pressScale
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity
import com.owlex.devmanager.ui.parseCents
import com.owlex.devmanager.ui.plainMoney
import com.owlex.devmanager.ui.portraitScanOptions
import com.owlex.devmanager.ui.screens.inventory.unitShortRes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Point of sale. The page opens black and eases to dark ([background] is animated by the shell). Products are
 * picked from the grid; swiping the handle up opens the cart as a full page.
 */
@Composable
fun PosScreen(
    modifier: Modifier = Modifier,
    vm: PosViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsState()
    val inset = LocalBottomBarInset.current
    val sp = AppTheme.spacing
    var showCart by rememberSaveable { mutableStateOf(false) }
    // A weighed product waiting for the price the buyer pays.
    var weighing by remember { mutableStateOf<Product?>(null) }
    var showHeld by rememberSaveable { mutableStateOf(false) }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val cartOpen = state.lines.isNotEmpty()
    val scanPrompt = stringResource(R.string.pf_scan_prompt)
    val scanner = rememberLauncherForActivityResult(ScanContract()) { r -> r.contents?.let(vm::scanned) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Reveal(entered, 0) {
                SearchBar(
                    query = state.query, onQuery = vm::setQuery,
                    onScan = { scanner.launch(portraitScanOptions(scanPrompt)) },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                )
            }
            Reveal(entered, 90) {
                LazyRow(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "all") { Chip(stringResource(R.string.cat_all), state.selectedCategoryId == null, onClick = { vm.selectCategory(null) }, onLongClick = {}) }
                    items(state.categories, key = { it.id }) { c ->
                        Chip(c.name, state.selectedCategoryId == c.id, onClick = { vm.selectCategory(c.id) }, onLongClick = {})
                    }
                }
            }
            if (state.products.isEmpty()) {
                EmptyState(
                    icon = R.drawable.ix_linear_search_normal_1,
                    title = stringResource(R.string.pos_empty_title),
                    modifier = Modifier.fillMaxSize(),
                    message = stringResource(R.string.pos_empty_message),
                )
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(2),
                    Modifier.fillMaxSize().fadingEdges(bottom = inset),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 26.dp, bottom = inset + if (cartOpen) 88.dp else sp.md),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(state.products, key = { _, p -> p.id }) { index, product ->
                        Reveal(entered, 180 + (index.coerceAtMost(8)) * 55) {
                            ProductCard(
                                product, state.inCart(product.id),
                                onAdd = { if (product.unit == SaleUnit.UNIT) vm.add(product) else weighing = product },
                                onRemove = { if (product.unit == SaleUnit.UNIT) vm.remove(product) else vm.drop(product) },
                            )
                        }
                    }
                }
            }
        }
        // Held carts: a floating button like the add-product one, with the number of carts waiting.
        AnimatedVisibility(
            visible = state.heldCarts.isNotEmpty(),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = sp.md, bottom = inset + if (cartOpen) 88.dp else sp.md),
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = fadeOut(),
        ) {
            HeldFab(state.heldCarts.size, onClick = { showHeld = true })
        }
        // Same black cart bar as the purchase cart; tapping it opens the cart sheet.
        if (cartOpen) {
            CartBar(
                count = state.itemCount, totalCents = state.totalCents,
                onClick = { showCart = true },
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = sp.md).padding(bottom = inset + 4.dp),
            )
        }
    }
    if (showCart && cartOpen) {
        PosCartSheet(
            state, vm, onWeigh = { weighing = it }, onDismiss = { showCart = false },
            onScan = { scanner.launch(portraitScanOptions(scanPrompt)) },
        )
    } else if (showCart) {
        showCart = false
    }
    if (showHeld && state.heldCarts.isNotEmpty()) {
        HeldSheet(state.heldCarts, vm, onDismiss = { showHeld = false })
    } else if (showHeld) {
        showHeld = false
    }
    weighing?.let { product ->
        WeighDialog(product, onDismiss = { weighing = null }, onConfirm = { cents -> vm.addByPrice(product, cents); weighing = null })
    }
}

/** Round floating button that opens the held carts; the badge shows how many are waiting. */
@Composable
private fun HeldFab(count: Int, onClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    Box {
        Box(
            Modifier.pressScale(source, 0.92f).size(56.dp).background(p.ink, CircleShape).clip(CircleShape)
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ix_linear_task_square), stringResource(R.string.pos_held_fab), tint = p.onInk, modifier = Modifier.size(24.dp))
        }
        Box(
            Modifier.align(Alignment.TopEnd).size(22.dp).background(MaterialTheme.colorScheme.error, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(count.toString(), color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SearchBar(query: String, onQuery: (String) -> Unit, onScan: () -> Unit, modifier: Modifier = Modifier) {
    AppField(
        value = query,
        onValueChange = onQuery,
        label = stringResource(R.string.pos_search_hint),
        modifier = modifier.fillMaxWidth(),
        leadingIcon = R.drawable.ix_linear_search_normal_1,
        trailing = {
            Row {
                if (query.isNotEmpty()) {
                    FieldIconButton(R.drawable.ix_linear_close_circle, stringResource(R.string.a11y_clear)) { onQuery("") }
                }
                FieldIconButton(R.drawable.ix_linear_scan_barcode, stringResource(R.string.pf_scan), onClick = onScan)
            }
        },
    )
}

@Composable
private fun RoundIcon(icon: Int, description: String, size: Dp, tint: Color, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier.size(size).pressScale(source, 0.88f).clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), description, tint = tint, modifier = Modifier.size(size * 0.58f)) }
}

@Composable
private fun ProductCard(product: Product, inCart: Double, onAdd: () -> Unit, onRemove: () -> Unit) {
    val p = AppTheme.palette
    val cs = MaterialTheme.colorScheme
    val out = product.quantity <= 0
    val source = remember { MutableInteractionSource() }
    val shape = AppShape.card
    val stockColor = when {
        out -> cs.error
        product.isLowStock -> AppTheme.extra.warning
        else -> p.muted
    }
    Column(
        Modifier.fillMaxWidth().graphicsLayer { alpha = if (out) 0.5f else 1f }
            .pressScale(source, 0.97f).clip(shape).background(cs.surface, shape)
            .border(if (inCart > 0) 2.dp else 1.dp, if (inCart > 0) p.ink else p.panelBorder, shape)
            .clickable(interactionSource = source, indication = null, enabled = !out, role = Role.Button, onClick = onAdd),
    ) {
        Box {
            LocalImage(product.imagePath, Modifier.fillMaxWidth().height(104.dp))
            androidx.compose.animation.AnimatedVisibility(
                visible = inCart > 0, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                enter = scaleIn(spring(0.5f)) + fadeIn(), exit = fadeOut(),
            ) {
                Box(Modifier.defaultMinSize36().background(p.ink, CircleShape), contentAlignment = Alignment.Center) {
                    Text(formatQuantity(inCart), color = p.onInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                product.name, color = p.ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
            )
            Text(formatMoney(product.priceCents), color = p.ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (out) stringResource(R.string.pos_out)
                    else stringResource(R.string.pos_stock, formatQuantity(product.quantity), stringResource(unitShortRes(product.unit))),
                    color = stockColor, style = MaterialTheme.typography.bodySmall, maxLines = 1, softWrap = false,
                    modifier = Modifier.weight(1f).marquee(),
                )
                if (inCart > 0) {
                    RoundIcon(R.drawable.ix_linear_minus, stringResource(R.string.pos_a11y_decrease), 32.dp, p.ink, onRemove)
                }
            }
        }
    }
}

private fun Modifier.defaultMinSize36(): Modifier = this.size(width = 32.dp, height = 32.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PosCartSheet(state: PosUiState, vm: PosViewModel, onWeigh: (Product) -> Unit, onDismiss: () -> Unit, onScan: () -> Unit) {
    val sp = AppTheme.spacing
    // Opens like the purchase cart: only the list scrolls, the totals and the sell button stay in place.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.pos_cart), sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().imePadding().heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.8f),
            verticalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            Text(
                stringResource(R.string.pos_clear),
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.heightIn(min = 44.dp).clickable(role = Role.Button) { vm.clear(); onDismiss() }.padding(vertical = 10.dp),
            )
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                QuickAdd(state, vm, onWeigh, onScan)
                state.lines.forEach { line -> PosLineCard(line, vm, onWeigh) }
                DiscountCard(state, vm, Modifier)
                ClientCard(state, vm, Modifier)
            }
            TotalRow(stringResource(R.string.pos_subtotal), formatMoney(state.subtotalCents), AppTheme.palette.ink)
            if (state.discountCents > 0) {
                TotalRow(stringResource(R.string.pos_discount), "- " + formatMoney(state.discountCents), AppTheme.extra.success)
            }
            TotalRow(stringResource(R.string.pos_total), formatMoney(state.totalCents), AppTheme.palette.ink)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Parks this cart so another customer can be served; it comes back from the "Held" chip.
                AppOutlinedButton(stringResource(R.string.pos_hold), onClick = { vm.hold(); onDismiss() }, modifier = Modifier.weight(1f))
                AppButton(
                    stringResource(R.string.pos_charge, formatMoney(state.totalCents)),
                    onClick = { vm.checkout { onDismiss() } },
                    modifier = Modifier.weight(2f),
                )
            }
        }
    }
}

/** Search inside the cart: type a name or a barcode (or scan) and add products without leaving the sheet. */
@Composable
private fun QuickAdd(state: PosUiState, vm: PosViewModel, onWeigh: (Product) -> Unit, onScan: () -> Unit) {
    val p = AppTheme.palette
    var text by remember { mutableStateOf("") }
    val q = text.trim()
    fun pick(product: Product) {
        if (product.unit == SaleUnit.UNIT) vm.add(product) else onWeigh(product)
        text = ""
    }
    // A barcode typed or pasted in full adds its product right away.
    LaunchedEffect(q) {
        if (q.length >= 4) state.catalog.firstOrNull { it.barcode == q && it.quantity > 0 }?.let { pick(it) }
    }
    val matches = if (q.isEmpty()) emptyList() else state.catalog.filter {
        it.quantity > 0 && (it.name.contains(q, ignoreCase = true) || it.barcode == q)
    }.take(4)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppField(
            text, { text = it }, stringResource(R.string.pos_quick_add), Modifier.fillMaxWidth(),
            leadingIcon = R.drawable.ix_linear_search_normal_1,
            trailing = { FieldIconButton(R.drawable.ix_linear_scan_barcode, stringResource(R.string.pf_scan), onClick = onScan) },
        )
        matches.forEach { product ->
            AppCard(Modifier.fillMaxWidth().clickable(role = Role.Button) { pick(product) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LocalImage(product.imagePath, Modifier.size(40.dp).clip(AppShape.tile))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            product.name, style = MaterialTheme.typography.titleMedium, color = p.ink,
                            maxLines = 1, softWrap = false, modifier = Modifier.marquee(),
                        )
                        Text(
                            formatMoney(product.priceCents) + " · " +
                                stringResource(R.string.pos_stock, formatQuantity(product.quantity), stringResource(unitShortRes(product.unit))),
                            style = MaterialTheme.typography.bodyMedium, color = p.muted, maxLines = 1, softWrap = false,
                        )
                    }
                    Icon(painterResource(R.drawable.ix_linear_add), null, tint = p.ink, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeldSheet(held: List<HeldSummary>, vm: PosViewModel, onDismiss: () -> Unit) {
    val p = AppTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val time = remember { java.text.SimpleDateFormat("HH:mm", java.util.Locale.US) }
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.pos_held_title), sheetState = sheetState, scrollable = true) {
        held.forEach { h ->
            AppCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            h.clientName ?: stringResource(R.string.pos_walk_in),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = p.ink,
                        )
                        Text(
                            stringResource(R.string.pos_held_line, time.format(java.util.Date(h.createdAt)), h.itemCount, formatMoney(h.totalCents)),
                            style = MaterialTheme.typography.bodyMedium, color = p.muted,
                        )
                    }
                    FieldIconButton(R.drawable.ix_linear_trash, stringResource(R.string.pos_a11y_delete_held)) { vm.deleteHeld(h.id) }
                }
                Spacer(Modifier.height(8.dp))
                AppButton(stringResource(R.string.pos_restore), onClick = { vm.restore(h.id); onDismiss() }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PosLineCard(line: PosLine, vm: PosViewModel, onWeigh: (Product) -> Unit) {
    val p = AppTheme.palette
    val product = line.product
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalImage(product.imagePath, Modifier.size(56.dp).clip(AppShape.tile))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = p.ink)
                Text(
                    stringResource(
                        R.string.pos_line_calc, formatQuantity(line.quantity),
                        stringResource(unitShortRes(product.unit)), formatMoney(product.priceCents),
                    ) + " = " + formatMoney(line.totalCents),
                    style = MaterialTheme.typography.bodyMedium, color = p.muted,
                )
            }
            FieldIconButton(R.drawable.ix_linear_minus, stringResource(R.string.pos_a11y_decrease)) { if (product.unit == SaleUnit.UNIT) vm.remove(product) else vm.drop(product) }
            Text(
                formatQuantity(line.quantity), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = p.ink, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 36.dp),
            )
            FieldIconButton(R.drawable.ix_linear_add, stringResource(R.string.pos_a11y_increase)) {
                if (product.unit == SaleUnit.UNIT) vm.add(product) else onWeigh(product)
            }
        }
    }
}

@Composable
private fun WeighDialog(product: Product, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    var text by remember { mutableStateOf("") }
    val cents = parseCents(text)
    val quantity = if (cents != null && product.priceCents > 0) cents.toDouble() / product.priceCents else 0.0
    val tooMuch = quantity > product.quantity + 1e-9
    val unit = stringResource(unitShortRes(product.unit))
    AppDialog(
        title = stringResource(R.string.pos_weigh_title, product.name),
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.pos_weigh_add),
        onConfirm = { if (cents != null && cents > 0 && !tooMuch) onConfirm(cents) },
        dismissText = stringResource(R.string.common_cancel),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.pos_weigh_price, formatMoney(product.priceCents), unit),
                style = MaterialTheme.typography.bodyMedium, color = AppTheme.palette.muted,
            )
            AppField(
                text, { text = it }, stringResource(R.string.pos_weigh_label), Modifier.fillMaxWidth(),
                isError = tooMuch, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            Text(
                if (tooMuch) stringResource(R.string.pos_weigh_max, formatQuantity(product.quantity), unit)
                else stringResource(R.string.pos_weigh_qty, formatQuantity(Math.round(quantity * 1000) / 1000.0), unit),
                style = MaterialTheme.typography.titleMedium,
                color = if (tooMuch) MaterialTheme.colorScheme.error else AppTheme.palette.ink,
            )
        }
    }
}

@Composable
private fun DiscountCard(state: PosUiState, vm: PosViewModel, modifier: Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    // Collapsed by default so the cart stays short; a green badge shows the discount that is applied.
    AppAccordion(
        title = stringResource(R.string.pos_discount),
        expanded = expanded,
        onToggle = { expanded = !expanded },
        modifier = modifier,
        leadingIcon = R.drawable.ix_linear_discount_shape,
        badge = if (state.discountCents > 0) {
            { StatusChip("- " + formatMoney(state.discountCents), StatusType.Success) }
        } else {
            null
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(stringResource(R.string.pos_percent), state.discountMode == DiscountMode.PERCENT, onClick = { vm.setDiscountMode(DiscountMode.PERCENT) }, onLongClick = {})
            Chip(stringResource(R.string.pos_amount), state.discountMode == DiscountMode.AMOUNT, onClick = { vm.setDiscountMode(DiscountMode.AMOUNT) }, onLongClick = {})
        }
        Spacer(Modifier.height(10.dp))
        AppField(
            state.discountText, vm::setDiscount, stringResource(R.string.pos_discount_hint), Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

@Composable
private fun ClientCard(state: PosUiState, vm: PosViewModel, modifier: Modifier) {
    val p = AppTheme.palette
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(R.drawable.ix_linear_profile_circle), null, tint = p.ink, modifier = Modifier.size(22.dp))
            Text(stringResource(R.string.pos_client), color = p.ink, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "walk") { Chip(stringResource(R.string.pos_walk_in), state.clientId == null, onClick = { vm.selectClient(null) }, onLongClick = {}) }
            items(state.clients, key = { it.id }) { c -> Chip(c.name, state.clientId == c.id, onClick = { vm.selectClient(c.id) }, onLongClick = {}) }
        }
        AnimatedVisibility(
            visible = state.clientId != null,
            enter = fadeIn() + androidx.compose.animation.expandVertically(),
            exit = fadeOut() + androidx.compose.animation.shrinkVertically(),
        ) {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppField(
                    state.paidText ?: plainMoney(state.totalCents), vm::setPaid, stringResource(R.string.pos_paid_now),
                    Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (state.remainingCents > 0) {
                    Text(
                        stringResource(R.string.pos_debt_added, formatMoney(state.remainingCents)),
                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
