package xyz.cocuylabs.nonno.family

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class OptionsUiState(
    val record: PairingRecord?,
    val silenceRisky: Boolean,
    val theme: ThemeChoice,
    val homeMode: HomeMode,
    val deliveryStart: DeliveryStart,
    val numbers: List<String>,
    val generation: Int = 0,
)

internal class OptionsViewModel(
    private val settings: FamilySettings,
    private val pairing: PairingStore,
) : ViewModel() {
    private val _state = MutableStateFlow(read(0))
    val state: StateFlow<OptionsUiState> = _state.asStateFlow()

    fun refresh() {
        _state.value = read(_state.value.generation + 1)
    }

    fun setTheme(choice: ThemeChoice) {
        settings.setTheme(choice)
        refresh()
    }

    fun setHomeMode(mode: HomeMode) {
        settings.setHomeMode(mode)
        refresh()
    }

    fun setDeliveryStart(start: DeliveryStart) {
        settings.setDeliveryStart(start)
        refresh()
    }

    fun toggleSilence() {
        settings.setSilenceRisky(!settings.silenceRisky.value)
        refresh()
    }

    fun addNumber(e164: String) {
        settings.addSilenced(e164)
        refresh()
    }

    fun removeNumber(e164: String) {
        settings.removeSilenced(e164)
        refresh()
    }

    fun clearPairing() {
        pairing.clear()
        refresh()
    }

    override fun toString(): String = "OptionsViewModel"

    private fun read(generation: Int): OptionsUiState =
        OptionsUiState(
            record = pairing.record(),
            silenceRisky = settings.silenceRisky.value,
            theme = settings.theme.value,
            homeMode = settings.homeMode.value,
            deliveryStart = settings.deliveryStart.value,
            numbers = settings.silencedNumbers.value,
            generation = generation,
        )
}
