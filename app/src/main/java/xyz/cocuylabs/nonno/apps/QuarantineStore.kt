package xyz.cocuylabs.nonno.apps

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Local list of new apps. Nothing here is sent off the phone. */
class QuarantineStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _watch = MutableStateFlow(readState())
    val watch: StateFlow<AppWatchState> = _watch.asStateFlow()
    private val _pending =
        MutableStateFlow(
            _watch.value.pending
                .toList()
                .sorted(),
        )
    val pending: StateFlow<List<String>> = _pending.asStateFlow()

    fun state(): AppWatchState = _watch.value

    fun apply(next: AppWatchState) {
        prefs.edit {
            putBoolean(KEY_SEEDED, next.seeded)
            putStringSet(KEY_KNOWN, next.known.toSet())
            putStringSet(KEY_PENDING, next.pending.toSet())
            putStringSet(KEY_APPROVED, next.approved.toSet())
        }
        _watch.value = next
        _pending.value = next.pending.toList().sorted()
    }

    fun setAllowed(
        packageName: String,
        allowed: Boolean,
    ) {
        apply(allowApp(state(), packageName, allowed))
    }

    fun approve(packageName: String) {
        setAllowed(packageName, allowed = true)
    }

    fun gate(): AttemptGate =
        AttemptGate(
            failures = prefs.getInt(KEY_FAILURES, 0),
            lockedUntilMillis = prefs.getLong(KEY_LOCKED_UNTIL, 0),
            lockouts = prefs.getInt(KEY_LOCKOUTS, 0),
        )

    fun saveGate(gate: AttemptGate) {
        prefs.edit {
            putInt(KEY_FAILURES, gate.failures)
            putLong(KEY_LOCKED_UNTIL, gate.lockedUntilMillis)
            putInt(KEY_LOCKOUTS, gate.lockouts)
        }
    }

    private fun readState(): AppWatchState =
        AppWatchState(
            seeded = prefs.getBoolean(KEY_SEEDED, false),
            known = prefs.getStringSet(KEY_KNOWN, emptySet()).orEmpty(),
            pending = prefs.getStringSet(KEY_PENDING, emptySet()).orEmpty(),
            approved = prefs.getStringSet(KEY_APPROVED, emptySet()).orEmpty(),
        )

    private companion object {
        const val PREFS = "nonno_apps"

        // Up to 0.3.0 Nonno saw only some apps, so the old "seeded" list misses most of the phone.
        // A new key seeds again once, instead of announcing every installed app as new.
        const val KEY_SEEDED = "seeded_all_apps"
        const val KEY_KNOWN = "known"
        const val KEY_PENDING = "pending"
        const val KEY_APPROVED = "approved"
        const val KEY_FAILURES = "approval_failures"
        const val KEY_LOCKED_UNTIL = "approval_locked_until"
        const val KEY_LOCKOUTS = "approval_lockouts"
    }
}
