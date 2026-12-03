package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.home.StoredHomeTiles

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

/** Basic is the two-column home. Classic is a list with the name beside the icon. */
enum class HomeMode { BASIC, CLASSIC }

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
    private val _homeTiles = MutableStateFlow(readHomeTiles())
    private val _homeMode = MutableStateFlow(readHomeMode())

    val theme: StateFlow<ThemeChoice> = _theme.asStateFlow()
    val silenceRisky: StateFlow<Boolean> = _silenceRisky.asStateFlow()
    val silencedNumbers: StateFlow<List<String>> = _silencedNumbers.asStateFlow()
    val deliveryStart: StateFlow<DeliveryStart> = _deliveryStart.asStateFlow()
    val homeTiles: StateFlow<StoredHomeTiles> = _homeTiles.asStateFlow()
    val homeMode: StateFlow<HomeMode> = _homeMode.asStateFlow()

    fun setTheme(choice: ThemeChoice) {
        prefs.edit { putString(KEY_THEME, choice.name) }
        _theme.value = choice
    }

    fun setHomeMode(mode: HomeMode) {
        prefs.edit { putString(KEY_HOME_MODE, mode.name) }
        _homeMode.value = mode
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

    fun moveHomeTile(
        id: String,
        up: Boolean,
        extraPackages: Set<String>,
    ) {
        editHomeTiles(extraPackages) { layout -> layout.copy(order = HomeTiles.move(layout.order, id, up)) }
    }

    fun hideHomeTile(
        id: String,
        extraPackages: Set<String>,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.hide(layout, id) }
    }

    fun showHomeTile(
        id: String,
        extraPackages: Set<String>,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.show(layout, id) }
    }

    /** Drops a tile the helper turned off, so allowing it again puts it back on the home screen. */
    fun dropHomeTile(
        id: String,
        extraPackages: Set<String>,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.drop(layout, id) }
    }

    private fun writeNumbers(numbers: Set<String>) {
        prefs.edit { putStringSet(KEY_NUMBERS, numbers.toSet()) }
        _silencedNumbers.value = numbers.toList().sorted()
    }

    private fun readDeliveryStart(): DeliveryStart =
        runCatching { DeliveryStart.valueOf(prefs.getString(KEY_DELIVERY, null) ?: DeliveryStart.HOME.name) }
            .getOrDefault(DeliveryStart.HOME)

    private fun readHomeMode(): HomeMode =
        runCatching { HomeMode.valueOf(prefs.getString(KEY_HOME_MODE, null) ?: HomeMode.BASIC.name) }
            .getOrDefault(HomeMode.BASIC)

    private fun readTheme(): ThemeChoice =
        runCatching { ThemeChoice.valueOf(prefs.getString(KEY_THEME, null) ?: ThemeChoice.SYSTEM.name) }
            .getOrDefault(ThemeChoice.SYSTEM)

    private fun readNumbers(): List<String> =
        prefs
            .getStringSet(KEY_NUMBERS, emptySet())
            .orEmpty()
            .toList()
            .sorted()

    private fun readHomeTiles(): StoredHomeTiles {
        val order =
            prefs
                .getString(KEY_TILE_ORDER, null)
                ?.split('\n')
                ?.filter { it.isNotBlank() }
                .orEmpty()
        val hidden = prefs.getStringSet(KEY_TILE_HIDDEN, emptySet()).orEmpty().toSet()
        return StoredHomeTiles(order, hidden)
    }

    private fun editHomeTiles(
        extraPackages: Set<String>,
        transform: (StoredHomeTiles) -> StoredHomeTiles,
    ) {
        val current = HomeTiles.reconcile(_homeTiles.value, extraPackages)
        val next = transform(current)
        prefs.edit {
            putString(KEY_TILE_ORDER, next.order.joinToString("\n"))
            putStringSet(KEY_TILE_HIDDEN, next.hidden.toSet())
        }
        _homeTiles.value = next
    }

    companion object {
        const val PREFS = "nonno_family"
        const val KEY_SILENCE = "silence_risky"
        const val KEY_NUMBERS = "silenced_numbers"
        private const val KEY_THEME = "theme"
        private const val KEY_HOME_MODE = "home_mode"
        private const val KEY_DELIVERY = "delivery_start"
        private const val KEY_TILE_ORDER = "home_tile_order"
        private const val KEY_TILE_HIDDEN = "home_tile_hidden"
    }
}

internal class PrefsCallPolicy(
    context: Context,
) : CallPolicy {
    private val prefs = context.applicationContext.getSharedPreferences(FamilySettings.PREFS, Context.MODE_PRIVATE)

    override fun silenceRiskyLevels(): Boolean = prefs.getBoolean(FamilySettings.KEY_SILENCE, false)

    override fun silencedNumbers(): Set<String> = prefs.getStringSet(FamilySettings.KEY_NUMBERS, emptySet()).orEmpty()
}
