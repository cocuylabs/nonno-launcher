package xyz.cocuylabs.nonno.trial

import android.content.Context
import androidx.core.content.edit

/**
 * Where the trial lives: the start date, whether Nonno was bought, and when the band last showed. Private
 * preferences, nothing leaves the phone. A corrupt value reads as purchased (rule 6).
 */
internal class TrialStore(
    context: Context,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun state(): TrialState =
        runCatching {
            TrialState(
                startedAtMillis = prefs.getLong(KEY_STARTED, MISSING).takeIf { it != MISSING },
                purchased = prefs.getBoolean(KEY_PURCHASED, false),
                lastBannerMillis = prefs.getLong(KEY_LAST_BANNER, MISSING).takeIf { it != MISSING },
            )
        }.getOrElse { TrialState(startedAtMillis = null, purchased = true) }

    /** The trial starts the first time Nonno opens. Later calls keep the first date. */
    fun startIfNeeded() {
        if (!prefs.contains(KEY_STARTED)) prefs.edit { putLong(KEY_STARTED, now()) }
    }

    /**
     * Plan 020, step 1: while Nonno is paid upfront in Play, every install already paid. This bridge version
     * marks it, so switching the listing to free later never asks these families to pay again (rule 13).
     */
    fun markPurchasedWhilePaidUpfront(paidUpfront: Boolean) {
        if (paidUpfront && !prefs.getBoolean(KEY_PURCHASED, false)) prefs.edit { putBoolean(KEY_PURCHASED, true) }
    }

    fun bannerShown() {
        prefs.edit { putLong(KEY_LAST_BANNER, now()) }
    }

    companion object {
        const val PREFS = "nonno_trial"
        private const val KEY_STARTED = "started_at"
        private const val KEY_PURCHASED = "purchased"
        private const val KEY_LAST_BANNER = "last_banner"
        private const val MISSING = Long.MIN_VALUE
    }
}
