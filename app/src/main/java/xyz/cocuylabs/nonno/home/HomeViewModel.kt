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
import xyz.cocuylabs.nonno.delivery.DeliveryWindowStore
import xyz.cocuylabs.nonno.family.DeliveryStart
import java.time.LocalDateTime

enum class HomeDialog { MISSING_APP }

data class HomeUiState(
    val now: LocalDateTime? = null,
    val dialog: HomeDialog? = null,
    val pendingApps: Int = 0,
    val deliveryUntilMillis: Long = 0,
    val deliveryStart: DeliveryStart = DeliveryStart.HOME,
)

class HomeViewModel(
    clockSource: ClockSource,
    private val appLauncher: AppLauncher,
    pending: StateFlow<List<String>>,
    private val deliveryWindows: DeliveryWindowStore,
    deliveryStart: StateFlow<DeliveryStart>,
) : ViewModel() {
    private val dialog = MutableStateFlow<HomeDialog?>(null)

    val state: StateFlow<HomeUiState> =
        combine(clockSource.minuteTicks(), dialog, pending, deliveryWindows.until, deliveryStart) {
            now,
            dialog,
            waiting,
            _,
            start,
            ->
            val until = deliveryWindows.currentUntil(System.currentTimeMillis())
            HomeUiState(now, dialog, waiting.size, until, start)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    fun onAppTile(app: HomeApp) {
        if (!appLauncher.launch(app)) dialog.update { HomeDialog.MISSING_APP }
    }

    fun onDialogDismissed() {
        dialog.update { null }
    }

    fun showMissing() {
        dialog.update { HomeDialog.MISSING_APP }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
