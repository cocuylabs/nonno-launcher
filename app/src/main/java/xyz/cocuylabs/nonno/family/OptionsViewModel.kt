package xyz.cocuylabs.nonno.family

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.home.FixedLayout
import xyz.cocuylabs.nonno.home.PageColumns
import xyz.cocuylabs.nonno.home.PhoneNoticeToggles
import xyz.cocuylabs.nonno.ui.theme.NonnoPalette
import xyz.cocuylabs.nonno.ui.theme.TextSize

internal data class OptionsUiState(
    val record: PairingRecord?,
    val silenceRisky: Boolean,
    val reportedNumbers: Boolean,
    val theme: ThemeChoice,
    val homeMode: HomeMode,
    val classicDragLocked: Boolean,
    val cleanLook: Boolean,
    val fixedLayout: FixedLayout,
    val pageLayout: PageColumns,
    val textSize: TextSize,
    val palette: NonnoPalette,
    val phoneNotices: PhoneNoticeToggles,
    val deliveryStart: DeliveryStart,
    val bans: List<NumberBan>,
    val alwaysRing: List<String>,
    val quieted: List<SilencedCall>,
    val generation: Int = 0,
)

internal class OptionsViewModel(
    private val settings: FamilySettings,
    private val pairing: PairingStore,
) : ViewModel() {
    private val _state = MutableStateFlow(read(0))
    val state: StateFlow<OptionsUiState> = _state.asStateFlow()

    private val _openSection = MutableStateFlow<String?>(null)
    val openSection: StateFlow<String?> = _openSection.asStateFlow()

    fun toggleSection(id: String) {
        _openSection.value = if (_openSection.value == id) null else id
    }

    fun rememberSection(id: String) {
        _openSection.value = id
    }

    fun refresh() {
        settings.reloadBans()
        _state.value = read(_state.value.generation + 1)
    }

    fun setTheme(choice: ThemeChoice) {
        settings.setTheme(choice)
        refresh()
    }

    fun setPhoneNotices(toggles: PhoneNoticeToggles) {
        settings.setPhoneNotices(toggles)
        refresh()
    }

    fun setPalette(palette: NonnoPalette) {
        settings.setPalette(palette)
        refresh()
    }

    fun setTextSize(size: TextSize) {
        settings.setTextSize(size)
        refresh()
    }

    fun setHomeMode(mode: HomeMode) {
        settings.setHomeMode(mode)
        refresh()
    }

    fun setClassicDragLocked(locked: Boolean) {
        settings.setClassicDragLocked(locked)
        refresh()
    }

    fun setCleanLook(on: Boolean) {
        settings.setCleanLook(on)
        refresh()
    }

    fun setPageLayout(columns: PageColumns) {
        settings.setPageLayout(columns)
        refresh()
    }

    fun setFixedLayout(
        layout: FixedLayout,
        extras: Set<String>,
    ) {
        settings.setFixedLayout(layout, extras)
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

    fun setReportedNumbers(enabled: Boolean) {
        settings.setReportedNumbers(enabled)
        refresh()
    }

    fun addBan(
        e164: String,
        span: BanSpan,
        action: BanAction,
        note: String,
    ) {
        settings.addBan(e164, span, action, note)
        refresh()
    }

    fun removeBan(e164: String) {
        settings.removeBan(e164)
        refresh()
    }

    fun addAlwaysRing(e164: String) {
        settings.addAlwaysRing(e164)
        refresh()
    }

    fun removeAlwaysRing(e164: String) {
        settings.removeAlwaysRing(e164)
        refresh()
    }

    fun clearPairing() {
        pairing.clear()
        refresh()
    }

    override fun toString(): String = "OptionsViewModel"

    companion object {
        const val SECTION_HOME = "home"
        const val SECTION_APPS = "apps"
        const val SECTION_CALLS = "calls"
        const val SECTION_DELIVERY = "delivery"
        const val SECTION_FAMILY = "family"
        const val SECTION_STATUS = "status"
        const val SECTION_SAFETY = "safety"
        const val SECTION_TOOLS = "tools"
        const val SECTION_ABOUT = "about"
    }

    private fun read(generation: Int): OptionsUiState =
        OptionsUiState(
            record = pairing.record(),
            silenceRisky = settings.silenceRisky.value,
            reportedNumbers = settings.reportedNumbers.value,
            theme = settings.theme.value,
            homeMode = settings.homeMode.value,
            classicDragLocked = settings.classicDragLocked.value,
            cleanLook = settings.cleanLook.value,
            fixedLayout = settings.fixedLayout.value,
            pageLayout = settings.pageLayout.value,
            textSize = settings.textSize.value,
            palette = settings.palette.value,
            phoneNotices = settings.phoneNotices.value,
            deliveryStart = settings.deliveryStart.value,
            bans = settings.bans.value,
            alwaysRing = settings.alwaysRing.value,
            quieted = settings.quieted.value,
            generation = generation,
        )
}
