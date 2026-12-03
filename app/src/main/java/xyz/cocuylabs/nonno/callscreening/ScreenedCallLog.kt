package xyz.cocuylabs.nonno.callscreening

import android.content.Context
import androidx.core.content.edit

/**
 * Numbers this app has already screened, plus "this is a delivery person" marks.
 * Nothing here is the system call log, and nothing is sent off the phone.
 */
internal class ScreenedCallLog(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun observe(
        digits: String,
        atMillis: Long,
    ): Pair<Boolean, Boolean> {
        val previous = readSeen().filter { atMillis - it.atMillis <= CallRepetition.PREFIX_WINDOW_MILLIS }
        val repeated = CallRepetition.repeated(digits, atMillis, previous)
        val cluster = CallRepetition.prefixCluster(digits, atMillis, previous)
        val kept = (previous + SeenCall(digits, atMillis)).takeLast(MAX_SEEN)
        prefs.edit { putStringSet(KEY_SEEN, kept.map { "${it.digits}|${it.atMillis}" }.toSet()) }
        return repeated to cluster
    }

    fun isMarkedDelivery(
        digits: String,
        atMillis: Long,
    ): Boolean = readMarks().any { it.digits == digits && it.atMillis > atMillis }

    fun markDelivery(
        digits: String,
        atMillis: Long,
    ) {
        if (digits.isEmpty()) return
        val expiry = atMillis + DELIVERY_MARK_MILLIS
        val kept = readMarks().filter { it.atMillis > atMillis && it.digits != digits } + SeenCall(digits, expiry)
        prefs.edit { putStringSet(KEY_DELIVERY, kept.map { "${it.digits}|${it.atMillis}" }.toSet()) }
    }

    private fun readSeen(): List<SeenCall> = read(KEY_SEEN)

    private fun readMarks(): List<SeenCall> = read(KEY_DELIVERY)

    private fun read(key: String): List<SeenCall> =
        prefs.getStringSet(key, emptySet()).orEmpty().mapNotNull { entry ->
            val parts = entry.split('|')
            val digits = parts.getOrNull(0)?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val at = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
            SeenCall(digits, at)
        }

    private companion object {
        const val PREFS = "nonno_calls"
        const val KEY_SEEN = "seen"
        const val KEY_DELIVERY = "delivery"
        const val MAX_SEEN = 100
        const val DELIVERY_MARK_MILLIS = 24L * 60L * 60L * 1000L
    }
}
