package xyz.cocuylabs.nonno.phone

import android.content.Context
import android.util.Log
import androidx.core.content.edit

/** What one ringing call says about the call screen, a few seconds after it arrived. */
internal enum class ScreenCheck {
    /** Nonno's screen was in front: the phone lets it open by itself. */
    OPENED,

    /** Still ringing and the screen never came up: something on this phone blocked it. */
    BLOCKED,

    /** Answered, ended or no longer ringing: says nothing either way. */
    UNKNOWN,
}

/**
 * Some phones block the call screen from opening by itself (MIUI, and by reports vivo, Oppo, Huawei and others),
 * and only some can be read ([XiaomiCallAccess]). This notices it on any phone: a call that is still ringing a few
 * seconds in with Nonno's screen not in front. The person can still answer from the notification; the helper sees
 * a note in Settings → Calls. A later call whose screen opens by itself clears it (plan 003).
 */
internal object CallScreenWatch {
    const val CHECK_AFTER_MILLIS = 3_000L
    private const val TAG = "NonnoInCall"
    private const val PREFS = "call_screen_watch"
    private const val KEY_BLOCKED_AT = "blocked_at"
    private const val KEY_OPENED_AT = "opened_at"

    fun check(
        ringing: Boolean,
        screenShown: Boolean,
    ): ScreenCheck =
        when {
            !ringing -> ScreenCheck.UNKNOWN
            screenShown -> ScreenCheck.OPENED
            else -> ScreenCheck.BLOCKED
        }

    /** True when the last call that said anything found the screen blocked. */
    fun needsHelp(
        blockedAt: Long,
        openedAt: Long,
    ): Boolean = blockedAt > 0L && blockedAt > openedAt

    fun record(
        context: Context,
        result: ScreenCheck,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        val key =
            when (result) {
                ScreenCheck.OPENED -> KEY_OPENED_AT
                ScreenCheck.BLOCKED -> KEY_BLOCKED_AT
                ScreenCheck.UNKNOWN -> return
            }
        val saved = runCatching { prefs(context).edit { putLong(key, nowMillis) } }
        if (saved.isFailure) Log.i(TAG, "call screen check not saved")
    }

    fun blocked(context: Context): Boolean =
        runCatching {
            val prefs = prefs(context)
            needsHelp(prefs.getLong(KEY_BLOCKED_AT, 0L), prefs.getLong(KEY_OPENED_AT, 0L))
        }.getOrDefault(false)

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
