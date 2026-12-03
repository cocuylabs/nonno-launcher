package xyz.cocuylabs.nonno.family

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import androidx.core.content.ContextCompat

internal sealed interface ContactMatch {
    data object Unknown : ContactMatch

    data object None : ContactMatch

    data class Named(
        val name: String,
    ) : ContactMatch
}

/** Looks up one number. Unknown means Nonno must not quiet the call. */
internal object ContactBook {
    fun lookup(
        context: Context,
        number: String,
    ): ContactMatch {
        if (number.isEmpty()) return ContactMatch.None
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) return ContactMatch.Unknown
        return runCatching {
            val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            context.contentResolver
                .query(uri, arrayOf(PhoneLookup.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (!cursor.moveToFirst()) {
                        ContactMatch.None
                    } else {
                        val name = cursor.getString(0)?.takeIf { it.isNotBlank() }
                        if (name == null) ContactMatch.None else ContactMatch.Named(name)
                    }
                } ?: ContactMatch.Unknown
        }.getOrDefault(ContactMatch.Unknown)
    }
}
