package xyz.cocuylabs.nonno.help

import android.content.Context
import androidx.core.content.edit
import xyz.cocuylabs.nonno.apps.AttemptGate

/** Wrong tries for one kind of code. Kept apart from the PIN record, which is cleared on every save. */
interface PinAttemptStore {
    fun read(): AttemptGate

    fun write(gate: AttemptGate)
}

internal class SharedPrefsPinAttemptStore(
    context: Context,
    prefsName: String,
) : PinAttemptStore {
    private val prefs = context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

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

    companion object {
        const val PIN_PREFS = "nonno_pin_attempts"

        // CRITICAL rule 7: a PIN lockout must never block the way out, so the recovery code counts apart.
        const val RECOVERY_PREFS = "nonno_recovery_attempts"
        private const val KEY_FAILURES = "failures"
        private const val KEY_LOCKED_UNTIL = "locked_until"
        private const val KEY_LOCKOUTS = "lockouts"
    }
}
