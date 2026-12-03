package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

/** Options the family helper sets behind the PIN. Silence stays off until they turn it on. */
class FamilySettings(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _theme = MutableStateFlow(readTheme())
    private val _silenceRisky = MutableStateFlow(prefs.getBoolean(KEY_SILENCE, false))
    private val _silencedNumbers = MutableStateFlow(readNumbers())

    val theme: StateFlow<ThemeChoice> = _theme.asStateFlow()
    val silenceRisky: StateFlow<Boolean> = _silenceRisky.asStateFlow()
    val silencedNumbers: StateFlow<List<String>> = _silencedNumbers.asStateFlow()

    fun setTheme(choice: ThemeChoice) {
        prefs.edit { putString(KEY_THEME, choice.name) }
        _theme.value = choice
    }

    fun setSilenceRisky(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SILENCE, enabled) }
        _silenceRisky.value = enabled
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
    }
}

internal class PrefsCallPolicy(
    context: Context,
) : CallPolicy {
    private val prefs = context.applicationContext.getSharedPreferences(FamilySettings.PREFS, Context.MODE_PRIVATE)

    override fun silenceRiskyLevels(): Boolean = prefs.getBoolean(FamilySettings.KEY_SILENCE, false)

    override fun silencedNumbers(): Set<String> = prefs.getStringSet(FamilySettings.KEY_NUMBERS, emptySet()).orEmpty()
}
