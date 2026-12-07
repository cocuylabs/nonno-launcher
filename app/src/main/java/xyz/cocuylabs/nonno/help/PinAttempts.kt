package xyz.cocuylabs.nonno.help

import android.content.Context
import androidx.core.content.edit
import xyz.cocuylabs.nonno.apps.AttemptGate

/** Wrong PIN and recovery tries. Kept apart from the PIN record, which is cleared on every save. */
interface PinAttemptStore {
    fun read(): AttemptGate

    fun write(gate: AttemptGate)
}

internal class SharedPrefsPinAttemptStore(
    context: Context,
) : PinAttemptStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // A corrupt value must not lock the person out of Help: it reads as no failures.
    override fun read(): AttemptGate =
        runCatching {
            AttemptGate(
                failures = prefs.getInt(KEY_FAILURES, 0),
                lockedUntilMillis = prefs.getLong(KEY_LOCKED_UNTIL, 0),
                lockouts = prefs.getInt(KEY_LOCKOUTS, 0),
            )
        }.getOrDefault(AttemptGate())

    override fun write(gate: AttemptGate) {
        prefs.edit {
            putInt(KEY_FAILURES, gate.failures)
            putLong(KEY_LOCKED_UNTIL, gate.lockedUntilMillis)
            putInt(KEY_LOCKOUTS, gate.lockouts)
        }
    }

    private companion object {
        const val PREFS_NAME = "nonno_pin_attempts"
        const val KEY_FAILURES = "failures"
        const val KEY_LOCKED_UNTIL = "locked_until"
        const val KEY_LOCKOUTS = "lockouts"
    }
}
