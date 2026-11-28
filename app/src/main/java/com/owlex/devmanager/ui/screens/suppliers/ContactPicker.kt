package com.owlex.devmanager.ui.screens.suppliers

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

/** Name and phone number of a contact chosen in the system picker; no contacts permission is needed. */
data class PickedContact(val name: String, val phone: String)

fun readPickedContact(context: Context, uri: Uri): PickedContact? {
    val columns = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER,
    )
    context.contentResolver.query(uri, columns, null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val phone = c.getString(1).orEmpty().filter { it.isDigit() || it == '+' }
            return PickedContact(c.getString(0).orEmpty(), phone)
        }
    }
    return null
}
