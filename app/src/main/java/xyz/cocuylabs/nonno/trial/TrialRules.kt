package xyz.cocuylabs.nonno.trial

/**
 * The free trial and one-time purchase (plan 020), as pure rules. When the trial ends, what protects the
 * person never turns off (D3): only changing settings asks for the purchase. In any doubt the phone counts
 * as purchased (CRITICAL rules 3 and 6): a missing date, a clock set before the start, or a stored value that
 * makes no sense never lock anything.
 */
internal data class TrialState(
    val startedAtMillis: Long?,
    val purchased: Boolean,
    val lastBannerMillis: Long? = null,
)

internal object TrialRules {
    const val TRIAL_DAYS = 7
    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    /** The band shows daily from 3 days before the end until 2 weeks after it, then weekly (D7). */
    const val DAILY_FROM_DAYS_LEFT = 3
    const val DAILY_UNTIL_DAYS_AFTER = 14

    /** Whole days left, counted in calendar days of trial time; never below 0, never above [TRIAL_DAYS]. */
    fun daysLeft(
        state: TrialState,
        nowMillis: Long,
    ): Int {
        val start = state.startedAtMillis ?: return TRIAL_DAYS
        val used = elapsedMillis(start, nowMillis)
        val left = TRIAL_DAYS - (used / DAY_MILLIS).toInt()
        return left.coerceIn(0, TRIAL_DAYS)
    }

    /** Changing settings asks for the purchase only when the trial surely ran out and nothing was bought. */
    fun settingsLocked(
        state: TrialState,
        nowMillis: Long,
    ): Boolean {
        if (state.purchased) return false
        val start = state.startedAtMillis ?: return false
        return elapsedMillis(start, nowMillis) >= TRIAL_DAYS * DAY_MILLIS
    }

    /** Whether the home band «Tu familiar tiene que activar Nonno» may show now (D7). */
    fun bannerDue(
        state: TrialState,
        nowMillis: Long,
    ): Boolean {
        if (state.purchased) return false
        val start = state.startedAtMillis ?: return false
        val elapsed = elapsedMillis(start, nowMillis)
        val end = TRIAL_DAYS * DAY_MILLIS
        if (elapsed < end - DAILY_FROM_DAYS_LEFT * DAY_MILLIS) return false
        val every = if (elapsed < end + DAILY_UNTIL_DAYS_AFTER * DAY_MILLIS) DAY_MILLIS else 7 * DAY_MILLIS
        val last = state.lastBannerMillis ?: return true
        // A clock moved back makes the last showing look like the future: show it again, it is only a band.
        if (nowMillis < last) return true
        return nowMillis - last >= every
    }

    /** A clock set before the start counts as no time used, so it can never end the trial early. */
    private fun elapsedMillis(
        startMillis: Long,
        nowMillis: Long,
    ): Long = (nowMillis - startMillis).coerceAtLeast(0)
}
