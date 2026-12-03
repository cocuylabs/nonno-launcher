package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit

enum class PhoneRole { HOME, HELPER }

data class PairingRecord(
    val role: PhoneRole,
    val secret: String,
    val helperE164: String?,
) {
    override fun toString(): String = "PairingRecord(role=$role, hasHelper=${helperE164 != null})"
}

interface PairingStore {
    fun record(): PairingRecord?

    fun save(record: PairingRecord)

    fun clear()
}

internal class SharedPrefsPairingStore(
    context: Context,
) : PairingStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override fun record(): PairingRecord? {
        val roleName = prefs.getString(KEY_ROLE, null) ?: return null
        val secret = prefs.getString(KEY_SECRET, null) ?: return null
        val role = runCatching { PhoneRole.valueOf(roleName) }.getOrNull() ?: return null
        if (PairingPayload.parse(secret) == null) return null
        return PairingRecord(role, secret, prefs.getString(KEY_HELPER, null))
    }

    override fun save(record: PairingRecord) {
        prefs.edit {
            putString(KEY_ROLE, record.role.name)
            putString(KEY_SECRET, record.secret)
            if (record.helperE164 == null) remove(KEY_HELPER) else putString(KEY_HELPER, record.helperE164)
        }
    }

    override fun clear() {
        prefs.edit { clear() }
    }

    private companion object {
        const val PREFS = "nonno_pairing"
        const val KEY_ROLE = "role"
        const val KEY_SECRET = "secret"
        const val KEY_HELPER = "helper_e164"
    }
}
