package com.owlex.devmanager.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

/** "1,250.50" from whole minor units. */
fun formatMoney(cents: Long): String = String.format(Locale.US, "%,.2f", cents / 100.0)

/** "1250.50" (no grouping) from whole minor units, for editing in a text field. */
fun plainMoney(cents: Long): String = String.format(Locale.US, "%.2f", cents / 100.0)

/** Parses a decimal text ("12.5" or "12,5") into whole minor units; null when blank or invalid. */
fun parseCents(text: String): Long? {
    val value = text.trim().replace(',', '.').toBigDecimalOrNull() ?: return null
    if (value.signum() < 0) return null
    return value.multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP).toLong()
}

/** Parses a non-negative decimal; blank counts as 0 when [blankAsZero] is true, otherwise null. */
fun parseAmount(text: String, blankAsZero: Boolean = false): Double? {
    if (text.isBlank()) return if (blankAsZero) 0.0 else null
    return text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 }
}

/** "12" for whole values, "12.5" otherwise. */
fun formatQuantity(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.3f", value).trimEnd('0').trimEnd('.')

/** "2026-11-24" from epoch millis (UTC). */
fun formatDate(millis: Long): String = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

/** "1 product" / "5 products", for supplier pickers. */
@androidx.compose.runtime.Composable
fun productCountText(count: Int): String =
    androidx.compose.ui.platform.LocalContext.current.resources.getQuantityString(com.owlex.devmanager.R.plurals.sup_products_count, count, count)

/** "25/12 14:30" in the device time zone. */
fun formatDayTime(millis: Long): String =
    java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.US)
        .format(Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()))
