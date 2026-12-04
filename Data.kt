package com.tim.clcontacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.PhoneNumberUtils
import androidx.core.content.ContextCompat
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Phone

data class Contact(
    val id: Long,
    val lookup: String?,
    val name: String,
    val number: String,
    val label: String?,
)

fun hasPerm(ctx: Context, p: String): Boolean =
    ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED

fun pretty(n: String): String {
    if (n.isEmpty() || n.any { it == '*' || it == '#' }) return n
    return try {
        PhoneNumberUtils.formatNumber(n, "RU") ?: n
    } catch (_: Exception) {
        n
    }
}

fun digitsOf(s: String): String = s.filter { it.isDigit() }

object Repo {
    /** Один контакт — одна строка (первый номер). */
    fun loadContacts(ctx: Context): List<Contact> {
        if (!hasPerm(ctx, Manifest.permission.READ_CONTACTS)) return emptyList()
        val out = LinkedHashMap<Long, Contact>()
        val cols = arrayOf(
            Phone.CONTACT_ID,
            Phone.LOOKUP_KEY,
            Phone.DISPLAY_NAME_PRIMARY,
            Phone.NUMBER,
            Phone.TYPE,
            Phone.LABEL,
        )
        try {
            ctx.contentResolver.query(Phone.CONTENT_URI, cols, null, null, Phone.SORT_KEY_PRIMARY)
                ?.use { c ->
                    while (c.moveToNext()) {
                        val id = c.getLong(0)
                        if (out.containsKey(id)) continue
                        val number = c.getString(3) ?: continue
                        val label = Phone.getTypeLabel(ctx.resources, c.getInt(4), c.getString(5)).toString()
                        out[id] = Contact(id, c.getString(1), c.getString(2) ?: number, number, label)
                    }
                }
        } catch (_: SecurityException) {
        }
        return out.values.toList()
    }

    fun lookupUri(ct: Contact) =
        ct.lookup?.let { ContactsContract.Contacts.getLookupUri(ct.id, it) }
}
