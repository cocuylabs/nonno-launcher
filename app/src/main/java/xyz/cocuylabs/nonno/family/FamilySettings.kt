package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

/** Who may start a delivery window from the home screen. A signed helper link still works unless it is off. */
enum class DeliveryStart { HOME, PIN, OFF }

/** Options the family helper sets behind the PIN. Silence stays off until they turn it on. */
class FamilySettings(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _theme = MutableStateFlow(readTheme())
    private val _silenceRisky = MutableStateFlow(prefs.getBoolean(KEY_SILENCE, false))
    private val _silencedNumbers = MutableStateFlow(readNumbers())
    private val _deliveryStart = MutableStateFlow(readDeliveryStart())

    val theme: StateFlow<ThemeChoice> = _theme.asStateFlow()
    val silenceRisky: StateFlow<Boolean> = _silenceRisky.asStateFlow()
    val silencedNumbers: StateFlow<List<String>> = _silencedNumbers.asStateFlow()
    val deliveryStart: StateFlow<DeliveryStart> = _deliveryStart.asStateFlow()

    fun setTheme(choice: ThemeChoice) {
        prefs.edit { putString(KEY_THEME, choice.name) }
        _theme.value = choice
    }

    fun setSilenceRisky(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SILENCE, enabled) }
        _silenceRisky.value = enabled
    }

    fun setDeliveryStart(start: DeliveryStart) {
        prefs.edit { putString(KEY_DELIVERY, start.name) }
        _deliveryStart.value = start
    }

    fun addSilenced(e164: String) {
        writeNumbers(_silencedNumbers.value.toSet() + e164)
    }

    fun removeSilenced(e164: String) {
        writeNumbers(_silencedNumbers.value.toSet() - e164)
    }

    private fun writeNumbers(numbers: Set<String>) {
        prefs.edit { putStringSet(KEY_NUMBERS, numbers.toSet()) }
        _silencedNumbers.value = numbers.toList().sorted()
    }

    private fun readDeliveryStart(): DeliveryStart =
        runCatching { DeliveryStart.valueOf(prefs.getString(KEY_DELIVERY, null) ?: DeliveryStart.HOME.name) }
            .getOrDefault(DeliveryStart.HOME)

    private fun readTheme(): ThemeChoice =
        runCatching { ThemeChoice.valueOf(prefs.getString(KEY_THEME, null) ?: ThemeChoice.SYSTEM.name) }
            .getOrDefault(ThemeChoice.SYSTEM)

    private fun readNumbers(): List<String> =
        prefs
            .getStringSet(KEY_NUMBERS, emptySet())
            .orEmpty()
            .toList()
            .sorted()

    companion object {
        const val PREFS = "nonno_family"
        const val KEY_SILENCE = "silence_risky"
        const val KEY_NUMBERS = "silenced_numbers"
        private const val KEY_THEME = "theme"
        private const val KEY_DELIVERY = "delivery_start"
    }
}

internal class PrefsCallPolicy(
    context: Context,
) : CallPolicy {
    private val prefs = context.applicationContext.getSharedPreferences(FamilySettings.PREFS, Context.MODE_PRIVATE)

    override fun silenceRiskyLevels(): Boolean = prefs.getBoolean(FamilySettings.KEY_SILENCE, false)

    override fun silencedNumbers(): Set<String> = prefs.getStringSet(FamilySettings.KEY_NUMBERS, emptySet()).orEmpty()
}
