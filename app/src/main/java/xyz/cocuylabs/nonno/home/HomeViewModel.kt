package xyz.cocuylabs.nonno.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import xyz.cocuylabs.nonno.apps.AppLauncher
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.clock.ClockSource
import java.time.LocalDateTime

enum class HomeDialog { MISSING_APP, FAMILY_PLACEHOLDER }

data class HomeUiState(
    val now: LocalDateTime? = null,
    val dialog: HomeDialog? = null,
)

class HomeViewModel(
    clockSource: ClockSource,
    private val appLauncher: AppLauncher,
) : ViewModel() {
    private val dialog = MutableStateFlow<HomeDialog?>(null)

    val state: StateFlow<HomeUiState> =
        combine(clockSource.minuteTicks(), dialog) { now, dialog -> HomeUiState(now, dialog) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    fun onAppTile(app: HomeApp) {
        if (!appLauncher.launch(app)) dialog.update { HomeDialog.MISSING_APP }
    }

    fun onFamilyTile() {
        dialog.update { HomeDialog.FAMILY_PLACEHOLDER }
    }

    fun onDialogDismissed() {
        dialog.update { null }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
