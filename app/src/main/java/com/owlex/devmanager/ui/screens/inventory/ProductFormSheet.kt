package com.owlex.devmanager.ui.screens.inventory

import com.owlex.devmanager.ui.productCountText
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import kotlinx.coroutines.launch
import com.journeyapps.barcodescanner.ScanContract
import com.owlex.devmanager.ui.portraitScanOptions
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.SaleUnit
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.AppButton
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppDropdown
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.AppSegmented
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.components.LocalImage
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.theme.AppShape
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize

private val Decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormSheet(productId: Long?, onDismiss: () -> Unit, vm: ProductFormViewModel) {
    val s by vm.uiState.collectAsState()
    val p = AppTheme.palette
    val sp = AppTheme.spacing
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val required = stringResource(R.string.err_required)
    val invalid = stringResource(R.string.err_number)
    val scanPrompt = stringResource(R.string.pf_scan_prompt)
    var showDate by remember { mutableStateOf(false) }

    fun close() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    LaunchedEffect(productId) { if (productId != null) vm.load(productId) }
    LaunchedEffect(s.saved) { if (s.saved) close() }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.onImagePicked(it.toString()) }
    }
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        result.contents?.let(vm::onBarcode)
    }

    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(if (productId != null) R.string.pf_edit_title else R.string.page_product_new),
        sheetState = sheetState,
        scrollable = true,
    ) {
        // --- Product: cover photo, name, barcode
        SectionTitle(stringResource(R.string.pf_section_basic))
        CoverPhoto(
            path = s.imagePath,
            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        )
        AppField(
            s.name, vm::onName, stringResource(R.string.pf_name),
            isError = s.nameError, supportingText = if (s.nameError) required else null,
        )
        val noCategory = stringResource(R.string.category_none)
        AppDropdown(
            options = listOf(noCategory) + s.categories.map { it.name },
            selectedIndex = s.categories.indexOfFirst { it.id == s.categoryId }.let { if (it < 0) 0 else it + 1 },
            onSelect = { i -> vm.onCategory(if (i == 0) null else s.categories[i - 1].id) },
            placeholder = stringResource(R.string.pf_category),
        )
        AppField(
            s.barcode, vm::onBarcode, stringResource(R.string.pf_barcode),
            isError = s.barcodeUsed, supportingText = if (s.barcodeUsed) stringResource(R.string.err_barcode_used) else null,
            trailing = {
                FieldIconButton(R.drawable.ix_linear_scan_barcode, stringResource(R.string.pf_scan)) {
                    scanner.launch(portraitScanOptions(scanPrompt))
                }
            },
        )

        // --- Pricing: cost, selling price, automatic profit
        SectionTitle(stringResource(R.string.pf_section_pricing))
        Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            AppField(
                s.cost, vm::onCost, stringResource(R.string.pf_cost), Modifier.weight(1f),
                isError = s.costError, supportingText = if (s.costError) invalid else null, keyboardOptions = Decimal,
            )
            AppField(
                s.price, vm::onPrice, stringResource(R.string.pf_price), Modifier.weight(1f),
                isError = s.priceError, supportingText = if (s.priceError) invalid else null, keyboardOptions = Decimal,
            )
        }
        val profit = s.profitCents
        ReadOnlyBar(
            label = stringResource(R.string.pf_profit),
            value = if (profit == null) "—" else buildString {
                append(formatMoney(profit))
                s.profitPercent?.let { append(String.format(java.util.Locale.US, "  (%.1f%%)", it)) }
            },
        )

        AppField(
            s.packSize, vm::onPackSize, stringResource(R.string.pf_pack_size), Modifier.fillMaxWidth(),
            isError = s.packSizeError,
            supportingText = if (s.packSizeError) invalid else stringResource(R.string.pf_pack_size_hint),
            keyboardOptions = Decimal,
        )
        s.packCostCents?.let { ReadOnlyBar(stringResource(R.string.pf_pack_cost), formatMoney(it)) }
        s.packPriceCents?.let { ReadOnlyBar(stringResource(R.string.pf_pack_price), formatMoney(it)) }

        // --- Stock: sold-by unit, quantity, low-stock alert, expiry
        SectionTitle(stringResource(R.string.pf_section_stock))
        AppSegmented(
            options = listOf(
                stringResource(R.string.unit_unit), stringResource(R.string.unit_kg), stringResource(R.string.unit_liter),
            ),
            selected = s.unit.ordinal,
            onSelect = { vm.onUnit(SaleUnit.entries[it]) },
        )
        val suffix = stringResource(unitShortRes(s.unit))
        Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            AppField(
                s.quantity, vm::onQuantity, stringResource(R.string.pf_quantity), Modifier.weight(1f),
                isError = s.quantityError, supportingText = if (s.quantityError) invalid else null,
                keyboardOptions = Decimal, trailing = { Text(suffix, color = p.muted) },
            )
            AppField(
                s.lowStock, vm::onLowStock, stringResource(R.string.pf_low_stock), Modifier.weight(1f),
                isError = s.lowStockError,
                supportingText = if (s.lowStockError) invalid else stringResource(R.string.pf_low_stock_hint),
                keyboardOptions = Decimal, trailing = { Text(suffix, color = p.muted) },
            )
        }
        PickerBar(
            text = s.expiryMillis?.let { formatDate(it) },
            placeholder = stringResource(R.string.pf_expiry),
            icon = R.drawable.ix_linear_calendar_1,
            onClick = { showDate = true },
            onClear = if (s.expiryMillis != null) ({ vm.onExpiry(null) }) else null,
        )

        // --- Supply and investment: supplier, investor, investor rate
        SectionTitle(stringResource(R.string.pf_section_sourcing))
        val noSupplier = stringResource(R.string.supplier_none)
        AppDropdown(
            options = listOf(noSupplier) + s.suppliers.map { it.name },
            trailing = listOf<String?>(null) + s.suppliers.map { productCountText(it.productCount) },
            selectedIndex = s.suppliers.indexOfFirst { it.id == s.supplierId }.let { if (it < 0) 0 else it + 1 },
            onSelect = { i ->
                when {
                    i == 0 -> vm.onSupplier(null)
                    else -> vm.onSupplier(s.suppliers[i - 1].id)
                }
            },
            placeholder = stringResource(R.string.pf_supplier),
        )
        val noInvestor = stringResource(R.string.investor_none)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AppDropdown(
                options = listOf(noInvestor) + s.investors.map { it.name },
                selectedIndex = s.investors.indexOfFirst { it.id == s.investorId }.let { if (it < 0) 0 else it + 1 },
                onSelect = { i -> vm.onInvestor(if (i == 0) null else s.investors[i - 1].id) },
                placeholder = stringResource(R.string.pf_investor),
                enabled = s.investorEnabled,
            )
            if (!s.investorEnabled) {
                Text(
                    stringResource(R.string.pf_investor_hint), style = MaterialTheme.typography.labelMedium,
                    color = p.muted, modifier = Modifier.padding(start = 16.dp),
                )
            }
        }
        AppField(
            s.rate, vm::onRate, stringResource(R.string.pf_rate),
            enabled = s.rateEnabled, isError = s.rateError,
            supportingText = if (s.rateError) invalid else null, keyboardOptions = Decimal,
        )

        AppButton(
            stringResource(R.string.pf_save), onClick = vm::save,
            modifier = Modifier.fillMaxWidth(), enabled = !s.saving,
        )
    }

    if (showDate) {
        ExpiryDialog(
            initial = s.expiryMillis,
            onConfirm = { vm.onExpiry(it); showDate = false },
            onDismiss = { showDate = false },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = AppTheme.palette.ink, modifier = Modifier.padding(top = 4.dp))
}

/** Wide cover-style photo area, like a Facebook cover. */
@Composable
private fun CoverPhoto(path: String?, onClick: () -> Unit) {
    val p = AppTheme.palette
    Box(
        Modifier.fillMaxWidth().height(160.dp).clip(AppShape.card)
            .border(1.dp, p.panelBorder, AppShape.card).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (path != null) {
            LocalImage(path, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.BottomEnd).padding(10.dp).size(36.dp).background(p.panel, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.ix_linear_gallery_add), null, tint = p.ink, modifier = Modifier.size(IconSize.md)) }
        } else {
            Column(
                Modifier.fillMaxSize().background(p.line),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(painterResource(R.drawable.ix_linear_gallery_add), null, tint = p.muted, modifier = Modifier.size(IconSize.lg))
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.pf_photo), style = MaterialTheme.typography.labelLarge, color = p.muted)
            }
        }
    }
}

@Composable
private fun ReadOnlyBar(label: String, value: String) {
    val p = AppTheme.palette
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).background(p.panel, AppShape.field)
            .border(1.dp, p.panelBorder, AppShape.field).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = p.muted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = p.ink)
    }
}

@Composable
private fun PickerBar(text: String?, placeholder: String, @DrawableRes icon: Int, onClick: () -> Unit, onClear: (() -> Unit)?) {
    val p = AppTheme.palette
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).background(p.pill, AppShape.field)
            .border(1.dp, p.panelBorder, AppShape.field).clip(AppShape.field).clickable(onClick = onClick)
            .padding(start = 16.dp, end = if (onClear != null) 4.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icon), null, tint = p.muted, modifier = Modifier.size(IconSize.sm))
        Text(
            text ?: placeholder, style = MaterialTheme.typography.bodyLarge,
            color = if (text != null) p.ink else p.muted, modifier = Modifier.weight(1f),
        )
        if (onClear != null) {
            FieldIconButton(R.drawable.ix_linear_close_circle, stringResource(R.string.pf_clear), onClick = onClear)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpiryDialog(initial: Long?, onConfirm: (Long?) -> Unit, onDismiss: () -> Unit) {
    val p = AppTheme.palette
    val state = rememberDatePickerState(initialSelectedDateMillis = initial)
    val colors = DatePickerDefaults.colors(
        containerColor = p.panel,
        selectedDayContainerColor = p.ink, selectedDayContentColor = p.onInk,
        todayContentColor = p.ink, todayDateBorderColor = p.ink,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            AppButton(stringResource(R.string.common_ok), onClick = { onConfirm(state.selectedDateMillis) }, modifier = Modifier.padding(8.dp))
        },
        colors = colors,
    ) { DatePicker(state = state, colors = colors) }
}
