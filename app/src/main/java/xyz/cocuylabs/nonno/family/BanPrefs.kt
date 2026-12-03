package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit

/** Bans, the always-ring list, and the quieted-call log. The call service reads this fresh from disk. */
internal class BanPrefs(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(FamilySettings.PREFS, Context.MODE_PRIVATE)

    fun silenceRisky(): Boolean = prefs.getBoolean(FamilySettings.KEY_SILENCE, false)

    fun bans(): List<NumberBan> {
        if (!prefs.contains(KEY_BANS)) {
            val migrated =
                BanList.migrate(
                    prefs.getStringSet(FamilySettings.KEY_NUMBERS, emptySet()).orEmpty(),
                )
            saveBans(migrated)
            return migrated
        }
        return prefs
            .getStringSet(KEY_BANS, emptySet())
            .orEmpty()
            .mapNotNull(BanList::decode)
            .sortedBy { it.e164 }
    }

    fun whitelist(): Set<String> = prefs.getStringSet(KEY_ALLOW, emptySet()).orEmpty()

    fun log(): List<SilencedCall> =
        prefs
            .getString(KEY_LOG, null)
            ?.lineSequence()
            ?.mapNotNull(BanList::decodeLog)
            ?.toList()
            .orEmpty()

    fun addBan(
        e164: String,
        span: BanSpan,
        now: Long,
    ) {
        val ban =
            NumberBan(
                e164 = e164,
                bannedAtMillis = now,
                untilMillis = BanList.untilMillis(now, span),
                silencedCount = 0,
            )
        saveBans(BanList.without(bans(), e164) + ban)
        saveAllow(whitelist().filterNot { HelperNumbers.sameDigits(it, e164) }.toSet())
    }

    fun removeBan(e164: String) {
        saveBans(BanList.without(bans(), e164))
    }

    fun addAllow(e164: String) {
        saveAllow(whitelist() + e164)
        saveBans(BanList.without(bans(), e164))
    }

    fun removeAllow(e164: String) {
        saveAllow(whitelist().filterNot { HelperNumbers.sameDigits(it, e164) }.toSet())
    }

    /** Called only after a ban actually quieted the call. */
    fun recordBanSilence(
        digits: String,
        level: String,
        now: Long,
    ) {
        val (next, matched) = BanList.noteSilence(bans(), digits, now)
        val e164 = matched ?: return
        saveBans(next)
        val call = SilencedCall(e164, now, level)
        val lines = BanList.prependLog(log(), call).map(BanList::encodeLog)
        prefs.edit { putString(KEY_LOG, lines.joinToString("\n")) }
    }

    private fun saveBans(bans: List<NumberBan>) {
        prefs.edit { putStringSet(KEY_BANS, bans.map(BanList::encode).toSet()) }
    }

    private fun saveAllow(numbers: Set<String>) {
        prefs.edit { putStringSet(KEY_ALLOW, numbers.toSet()) }
    }

    private companion object {
        const val KEY_BANS = "number_bans"
        const val KEY_ALLOW = "always_ring"
        const val KEY_LOG = "quieted_log"
    }
}
