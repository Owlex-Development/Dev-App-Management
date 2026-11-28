package com.owlex.devmanager.ui.screens.suppliers

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

const val CountryCodeKey = "wa_country_code"

private val WhatsAppPackages = listOf("com.whatsapp", "com.whatsapp.w4b")

/** Digits for a WhatsApp link: international numbers are kept, a leading 0 is replaced by the saved country code. */
fun whatsappNumber(phone: String, countryCode: String): String {
    val raw = phone.trim()
    val digits = raw.filter { it.isDigit() }
    return when {
        raw.startsWith("+") -> digits
        digits.startsWith("00") -> digits.drop(2)
        digits.startsWith("0") && countryCode.isNotEmpty() -> countryCode + digits.drop(1)
        else -> digits
    }
}

/** Opens the WhatsApp chat of the number directly; falls back to the browser link when WhatsApp is missing. */
fun openWhatsAppChat(context: Context, phone: String) {
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val number = whatsappNumber(phone, prefs.getString(CountryCodeKey, "").orEmpty())
    val view = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startFirstAvailable(context, view)
}

/** Shares the file through WhatsApp (the user picks the chat there); any share target is used if WhatsApp is missing. */
fun shareFileViaWhatsApp(context: Context, file: File, mime: String) {
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (!startFirstAvailable(context, send, onlyWhatsApp = true)) {
        context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private fun startFirstAvailable(context: Context, intent: Intent, onlyWhatsApp: Boolean = false): Boolean {
    for (pkg in WhatsAppPackages) {
        try {
            context.startActivity(Intent(intent).setPackage(pkg))
            return true
        } catch (_: ActivityNotFoundException) {
            // Try the next WhatsApp flavor.
        }
    }
    if (onlyWhatsApp) return false
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
