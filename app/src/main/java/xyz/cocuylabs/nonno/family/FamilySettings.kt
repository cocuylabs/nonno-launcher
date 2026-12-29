package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.home.ClassicDrop
import xyz.cocuylabs.nonno.home.ClassicFit
import xyz.cocuylabs.nonno.home.FixedLayout
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.home.PageColumns
import xyz.cocuylabs.nonno.home.PhoneNoticeToggles
import xyz.cocuylabs.nonno.home.PhotoPlace
import xyz.cocuylabs.nonno.home.StoredHomeTiles
import xyz.cocuylabs.nonno.ui.ReadAloud
import xyz.cocuylabs.nonno.ui.TapGuard
import xyz.cocuylabs.nonno.ui.theme.NonnoPalette
import xyz.cocuylabs.nonno.ui.theme.TextSize

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

/** Basic is the two-column home. Classic is an icon grid that can have several screens. */
enum class HomeMode { BASIC, CLASSIC }

/** Who may start a delivery window from the home screen. A signed helper link still works unless it is off. */
enum class DeliveryStart { HOME, PIN, OFF }

/** Options the family helper sets behind the PIN. Silence stays off until they turn it on. */
class FamilySettings(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val banPrefs = BanPrefs(context)
    private val _theme = MutableStateFlow(readTheme())
    private val _silenceRisky = MutableStateFlow(prefs.getBoolean(KEY_SILENCE, false))
    private val _reportedNumbers = MutableStateFlow(prefs.getBoolean(KEY_REPORTED_NUMBERS, true))
    private val _newsPackage = MutableStateFlow(prefs.getString(KEY_NEWS_PACKAGE, null)?.takeIf { it.isNotBlank() })
    private val _bans = MutableStateFlow(banPrefs.bans())
    private val _alwaysRing = MutableStateFlow(banPrefs.whitelist().toList().sorted())
    private val _quieted = MutableStateFlow(banPrefs.log())
    private val _deliveryStart = MutableStateFlow(readDeliveryStart())
    private val _homeTiles = MutableStateFlow(migrateHomeTiles(context, readHomeTiles()))
    private val _homeMode = MutableStateFlow(readHomeMode())

    // Starts locked: removing or uninstalling from the home needs the helper to unlock it behind the PIN.
    private val _classicDragLocked = MutableStateFlow(prefs.getBoolean(KEY_CLASSIC_LOCK, true))
    private val _cleanLook = MutableStateFlow(prefs.getBoolean(KEY_CLEAN_LOOK, false))
    private val _fixedLayout = MutableStateFlow(readFixedLayout())
    private var screenPinLimit: Int = FixedLayout.LINE_4.capacity
    private val _classicFit = MutableStateFlow<ClassicFit?>(null)
    private val _pageLayout = MutableStateFlow(readPageColumns())
    private val _textSize = MutableStateFlow(readTextSize())
    private val _palette = MutableStateFlow(readPalette())
    private val _phoneNotices = MutableStateFlow(readPhoneNotices())
    private val _photoPlace = MutableStateFlow(PhotoPlace.CLOCK)
    private val _photoOnLockScreen = MutableStateFlow(prefs.getBoolean(KEY_PHOTO_LOCK, false))
    private val _weeklyCard = MutableStateFlow(prefs.getBoolean(KEY_WEEKLY_CARD, false))
    private val _tapGuard = MutableStateFlow(TapGuard.fromName(prefs.getString(KEY_TAP_GUARD, null)))
    private val _dayPart = MutableStateFlow(prefs.getBoolean(KEY_DAY_PART, false))
    private val _readAloud = MutableStateFlow(ReadAloud.fromName(prefs.getString(KEY_READ_ALOUD, null)))

    val theme: StateFlow<ThemeChoice> = _theme.asStateFlow()
    val silenceRisky: StateFlow<Boolean> = _silenceRisky.asStateFlow()

    /** Plan 013: warn about numbers reported to the FTC. On from the factory; only a phone in the US shows it. */
    val reportedNumbers: StateFlow<Boolean> = _reportedNumbers.asStateFlow()

    /** Plan 026, «Usarla para Noticias»: the app the helper chose; null lets Nonno pick (Brave, then the browser). */
    val newsPackage: StateFlow<String?> = _newsPackage.asStateFlow()
    val bans: StateFlow<List<NumberBan>> = _bans.asStateFlow()
    val alwaysRing: StateFlow<List<String>> = _alwaysRing.asStateFlow()
    val quieted: StateFlow<List<SilencedCall>> = _quieted.asStateFlow()
    val deliveryStart: StateFlow<DeliveryStart> = _deliveryStart.asStateFlow()
    val homeTiles: StateFlow<StoredHomeTiles> = _homeTiles.asStateFlow()
    val homeMode: StateFlow<HomeMode> = _homeMode.asStateFlow()

    /** Off until the helper turns it on. While it is on, classic icons stay where they are. */
    val classicDragLocked: StateFlow<Boolean> = _classicDragLocked.asStateFlow()

    /** Plan 025: the classic home's «Aspecto limpio». Off from the factory. */
    val cleanLook: StateFlow<Boolean> = _cleanLook.asStateFlow()
    val fixedLayout: StateFlow<FixedLayout> = _fixedLayout.asStateFlow()

    /** Null until the classic home has been drawn once. */
    val classicFit: StateFlow<ClassicFit?> = _classicFit.asStateFlow()
    val pageLayout: StateFlow<PageColumns> = _pageLayout.asStateFlow()
    val textSize: StateFlow<TextSize> = _textSize.asStateFlow()

    /** The family's main color. Petróleo until the helper picks another. */
    val palette: StateFlow<NonnoPalette> = _palette.asStateFlow()

    /** The Dynamic Header notices the helper keeps on (plan 004 and the 2026-12-28 inventory). All start on. */
    val phoneNotices: StateFlow<PhoneNoticeToggles> = _phoneNotices.asStateFlow()

    /** Plan 021: where the family photo shows. Settled once at startup by [settlePhotoPlace]. */
    val photoPlace: StateFlow<PhotoPlace> = _photoPlace.asStateFlow()

    /** Plan 021: the same photo on the phone's lock screen. Off until the helper turns it on. */
    val photoOnLockScreen: StateFlow<Boolean> = _photoOnLockScreen.asStateFlow()
    val weeklyCard: StateFlow<Boolean> = _weeklyCard.asStateFlow()
    val readAloud: StateFlow<ReadAloud> = _readAloud.asStateFlow()
    val dayPart: StateFlow<Boolean> = _dayPart.asStateFlow()
    val tapGuard: StateFlow<TapGuard> = _tapGuard.asStateFlow()

    fun setTheme(choice: ThemeChoice) {
        prefs.edit { putString(KEY_THEME, choice.name) }
        _theme.value = choice
    }

    /** Reads the stored place, or settles it once from whether a background photo was already there. */
    fun settlePhotoPlace(hadPhotoBefore: Boolean) {
        val stored = runCatching { prefs.getString(KEY_PHOTO_PLACE, null) }.getOrNull()
        val place = PhotoPlace.resolve(stored, hadPhotoBefore)
        if (stored != place.name) prefs.edit { putString(KEY_PHOTO_PLACE, place.name) }
        _photoPlace.value = place
    }

    fun setPhotoPlace(place: PhotoPlace) {
        prefs.edit { putString(KEY_PHOTO_PLACE, place.name) }
        _photoPlace.value = place
    }

    fun setPhotoOnLockScreen(on: Boolean) {
        prefs.edit { putBoolean(KEY_PHOTO_LOCK, on) }
        _photoOnLockScreen.value = on
    }

    fun setTapGuard(guard: TapGuard) {
        prefs.edit { putString(KEY_TAP_GUARD, guard.name) }
        _tapGuard.value = guard
    }

    fun setDayPart(on: Boolean) {
        prefs.edit { putBoolean(KEY_DAY_PART, on) }
        _dayPart.value = on
    }

    fun setReadAloud(mode: ReadAloud) {
        prefs.edit { putString(KEY_READ_ALOUD, mode.name) }
        _readAloud.value = mode
    }

    fun setWeeklyCard(on: Boolean) {
        prefs.edit { putBoolean(KEY_WEEKLY_CARD, on) }
        _weeklyCard.value = on
    }

    fun setPhoneNotices(toggles: PhoneNoticeToggles) {
        prefs.edit {
            putBoolean(KEY_NOTICE_SILENT, toggles.silent)
            putBoolean(KEY_NOTICE_AIRPLANE, toggles.airplane)
            putBoolean(KEY_NOTICE_BATTERY, toggles.battery)
            putBoolean(KEY_NOTICE_INTERNET, toggles.internet)
            putBoolean(KEY_NOTICE_PROTECTION, toggles.protection)
            putBoolean(KEY_NOTICE_STORAGE, toggles.storage)
            putBoolean(KEY_NOTICE_DANGER_APP, toggles.dangerApp)
            putBoolean(KEY_NOTICE_RISKY_CALL, toggles.riskyCall)
            putBoolean(KEY_NOTICE_ACCESS, toggles.access)
        }
        _phoneNotices.value = toggles
    }

    fun setPalette(palette: NonnoPalette) {
        prefs.edit { putString(KEY_PALETTE, palette.name) }
        _palette.value = palette
    }

    fun setHomeMode(mode: HomeMode) {
        prefs.edit { putString(KEY_HOME_MODE, mode.name) }
        _homeMode.value = mode
    }

    fun setClassicDragLocked(locked: Boolean) {
        prefs.edit { putBoolean(KEY_CLASSIC_LOCK, locked) }
        _classicDragLocked.value = locked
    }

    fun setCleanLook(on: Boolean) {
        prefs.edit { putBoolean(KEY_CLEAN_LOOK, on) }
        _cleanLook.value = on
    }

    fun setTextSize(size: TextSize) {
        prefs.edit { putString(KEY_TEXT_SIZE, size.name) }
        _textSize.value = size
    }

    fun setPageLayout(columns: PageColumns) {
        prefs.edit { putString(KEY_PAGE_LAYOUT, columns.name) }
        _pageLayout.value = columns
    }

    fun setFixedLayout(
        layout: FixedLayout,
        extraPackages: Set<String>,
    ) {
        prefs.edit { putString(KEY_FIXED_LAYOUT, layout.name) }
        _fixedLayout.value = layout
        editHomeTiles(extraPackages) { current -> current }
    }

    fun setSilenceRisky(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SILENCE, enabled) }
        _silenceRisky.value = enabled
    }

    fun setNewsPackage(packageName: String?) {
        prefs.edit { putString(KEY_NEWS_PACKAGE, packageName) }
        _newsPackage.value = packageName
    }

    fun setReportedNumbers(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_REPORTED_NUMBERS, enabled) }
        _reportedNumbers.value = enabled
    }

    fun setDeliveryStart(start: DeliveryStart) {
        prefs.edit { putString(KEY_DELIVERY, start.name) }
        _deliveryStart.value = start
    }

    fun addBan(
        e164: String,
        span: BanSpan,
        action: BanAction = BanAction.SILENCE,
        note: String = "",
        now: Long = System.currentTimeMillis(),
    ) {
        banPrefs.addBan(e164, span, now, action, note)
        reloadBans()
    }

    fun removeBan(e164: String) {
        banPrefs.removeBan(e164)
        reloadBans()
    }

    fun addAlwaysRing(e164: String) {
        banPrefs.addAllow(e164)
        reloadBans()
    }

    fun removeAlwaysRing(e164: String) {
        banPrefs.removeAllow(e164)
        reloadBans()
    }

    fun reloadBans() {
        _bans.value = banPrefs.bans()
        _alwaysRing.value = banPrefs.whitelist().toList().sorted()
        _quieted.value = banPrefs.log()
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

    /** Plan 028: a classic page that overflows sends its last icon to the next page ([HomeTiles.spill]). */
    fun spillClassicPage(
        page: Int,
        extraPackages: Set<String>,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.spill(layout, page, _fixedLayout.value.capacity) }
    }

    fun addClassicPage(
        extraPackages: Set<String>,
        moveId: String? = null,
    ) {
        editHomeTiles(extraPackages) { layout ->
            val added = HomeTiles.addPage(layout)
            if (moveId == null || added.pageCount == layout.pageCount) {
                added
            } else {
                HomeTiles.applyDrop(
                    added,
                    moveId,
                    ClassicDrop.End(added.pages.lastIndex),
                    _fixedLayout.value.capacity,
                )
            }
        }
    }

    fun removeClassicPage(extraPackages: Set<String>) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.removeLastPage(layout) }
    }

    fun addClassicPageAfter(
        extraPackages: Set<String>,
        index: Int,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.addPageAfter(layout, index) }
    }

    fun removeClassicPageAt(
        extraPackages: Set<String>,
        index: Int,
    ) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.removePage(layout, index) }
    }

    fun discardEmptyTail(extraPackages: Set<String>) {
        editHomeTiles(extraPackages) { layout -> HomeTiles.withoutEmptyTail(layout) }
    }

    fun applyClassicDrop(
        id: String,
        drop: ClassicDrop,
        extraPackages: Set<String>,
    ) {
        val limit = screenPinLimit.coerceIn(1, _fixedLayout.value.capacity)
        editHomeTiles(extraPackages) { layout ->
            HomeTiles.removeEmptiedPages(
                layout,
                HomeTiles.applyDrop(layout, id, drop, limit),
            )
        }
    }

    /** The dock draws fewer places than the saved choice when the text is big. Never saved. */
    fun noteClassicFit(fit: ClassicFit) {
        val layout = _fixedLayout.value
        screenPinLimit = (fit.dockColumns * layout.rows).coerceIn(1, layout.capacity)
        _classicFit.value = fit
    }

    private fun readDeliveryStart(): DeliveryStart =
        runCatching { DeliveryStart.valueOf(prefs.getString(KEY_DELIVERY, null) ?: DeliveryStart.HOME.name) }
            .getOrDefault(DeliveryStart.HOME)

    private fun readFixedLayout(): FixedLayout = FixedLayout.fromName(prefs.getString(KEY_FIXED_LAYOUT, null))

    private fun readPageColumns(): PageColumns = PageColumns.fromStored(prefs.getString(KEY_PAGE_LAYOUT, null))

    private fun readTextSize(): TextSize = TextSize.fromName(prefs.getString(KEY_TEXT_SIZE, null))

    private fun readPhoneNotices(): PhoneNoticeToggles =
        runCatching {
            PhoneNoticeToggles(
                silent = prefs.getBoolean(KEY_NOTICE_SILENT, true),
                airplane = prefs.getBoolean(KEY_NOTICE_AIRPLANE, true),
                battery = prefs.getBoolean(KEY_NOTICE_BATTERY, true),
                internet = prefs.getBoolean(KEY_NOTICE_INTERNET, true),
                protection = prefs.getBoolean(KEY_NOTICE_PROTECTION, true),
                storage = prefs.getBoolean(KEY_NOTICE_STORAGE, true),
                dangerApp = prefs.getBoolean(KEY_NOTICE_DANGER_APP, true),
                riskyCall = prefs.getBoolean(KEY_NOTICE_RISKY_CALL, true),
                access = prefs.getBoolean(KEY_NOTICE_ACCESS, true),
            )
        }.getOrDefault(PhoneNoticeToggles())

    private fun readPalette(): NonnoPalette =
        NonnoPalette.fromName(runCatching { prefs.getString(KEY_PALETTE, null) }.getOrNull())

    private fun readHomeMode(): HomeMode =
        runCatching { HomeMode.valueOf(prefs.getString(KEY_HOME_MODE, null) ?: HomeMode.BASIC.name) }
            .getOrDefault(HomeMode.BASIC)

    private fun readTheme(): ThemeChoice =
        runCatching { ThemeChoice.valueOf(prefs.getString(KEY_THEME, null) ?: ThemeChoice.SYSTEM.name) }
            .getOrDefault(ThemeChoice.SYSTEM)

    private fun readHomeTiles(): StoredHomeTiles {
        val order =
            prefs
                .getString(KEY_TILE_ORDER, null)
                ?.split('\n')
                ?.filter { it.isNotBlank() }
                .orEmpty()
        val hidden = prefs.getStringSet(KEY_TILE_HIDDEN, emptySet()).orEmpty().toSet()
        val pageCount = prefs.getInt(KEY_CLASSIC_PAGES, 1)
        val pinned =
            prefs
                .getString(KEY_CLASSIC_PINNED, null)
                ?.split('\n')
                ?.filter { it.isNotBlank() }
                .orEmpty()
        val pages = decodePages(prefs.getString(KEY_CLASSIC_PAGE_OF, null), pageCount)
        return StoredHomeTiles(order, hidden, pageCount, pinned, pages)
    }

    /** Runs once, the first time a Nonno with plan 022 starts (`HomeTiles.keepAfterUpdate`). */
    private fun migrateHomeTiles(
        context: Context,
        stored: StoredHomeTiles,
    ): StoredHomeTiles {
        if (prefs.getBoolean(KEY_TOOLS_DONE, false)) return stored
        // Android sets both times on a fresh install; an update moves only the second one.
        val updated =
            runCatching {
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                info.lastUpdateTime > info.firstInstallTime
            }.getOrDefault(false)
        val next = HomeTiles.keepAfterUpdate(stored, updated)
        prefs.edit {
            if (next != stored) putString(KEY_TILE_ORDER, next.order.joinToString("\n"))
            putBoolean(KEY_TOOLS_DONE, true)
        }
        return next
    }

    private fun editHomeTiles(
        extraPackages: Set<String>,
        transform: (StoredHomeTiles) -> StoredHomeTiles,
    ) {
        val current = HomeTiles.reconcile(_homeTiles.value, extraPackages, _fixedLayout.value.capacity)
        val next = transform(current)
        prefs.edit {
            putString(KEY_TILE_ORDER, next.order.joinToString("\n"))
            putStringSet(KEY_TILE_HIDDEN, next.hidden.toSet())
            putInt(KEY_CLASSIC_PAGES, next.pageCount)
            putString(KEY_CLASSIC_PINNED, next.pinned.joinToString("\n"))
            putString(KEY_CLASSIC_PAGE_OF, encodePages(next.pages))
        }
        _homeTiles.value = next
    }

    private fun decodePages(
        raw: String?,
        pageCount: Int,
    ): List<List<String>> {
        if (raw.isNullOrBlank()) return emptyList()
        val count = pageCount.coerceIn(1, HomeTiles.MAX_PAGES)
        val pages = List(count) { mutableListOf<String>() }
        raw.lineSequence().forEach { line ->
            val space = line.indexOf(' ')
            if (space <= 0) return@forEach
            val index = line.substring(0, space).toIntOrNull() ?: return@forEach
            val id = line.substring(space + 1)
            if (index in pages.indices && id.isNotBlank()) pages[index].add(id)
        }
        return pages.map { it.toList() }
    }

    private fun encodePages(pages: List<List<String>>): String =
        pages
            .mapIndexed { index, ids ->
                if (ids.isEmpty()) {
                    "$index "
                } else {
                    ids.joinToString("\n") { "$index $it" }
                }
            }.joinToString("\n")

    companion object {
        const val PREFS = "nonno_family"
        const val KEY_SILENCE = "silence_risky"
        private const val KEY_REPORTED_NUMBERS = "reported_numbers"
        private const val KEY_NEWS_PACKAGE = "news_package"
        const val KEY_NUMBERS = "silenced_numbers" // read once, then stored as number_bans
        private const val KEY_THEME = "theme"
        private const val KEY_HOME_MODE = "home_mode"
        private const val KEY_DELIVERY = "delivery_start"
        private const val KEY_TILE_ORDER = "home_tile_order"
        private const val KEY_TOOLS_DONE = "tools_home_kept"
        private const val KEY_TILE_HIDDEN = "home_tile_hidden"
        private const val KEY_CLASSIC_PAGES = "classic_page_count"
        private const val KEY_CLASSIC_PINNED = "classic_pinned"
        private const val KEY_CLASSIC_PAGE_OF = "classic_page_of"
        private const val KEY_CLASSIC_LOCK = "classic_drag_locked"
        private const val KEY_CLEAN_LOOK = "clean_look"
        private const val KEY_FIXED_LAYOUT = "classic_fixed_layout"
        private const val KEY_PAGE_LAYOUT = "classic_page_layout"
        private const val KEY_TEXT_SIZE = "text_size"
        private const val KEY_PALETTE = "palette"
        private const val KEY_NOTICE_SILENT = "notice_silent"
        private const val KEY_NOTICE_AIRPLANE = "notice_airplane"
        private const val KEY_NOTICE_BATTERY = "notice_battery"
        private const val KEY_NOTICE_INTERNET = "notice_internet"
        private const val KEY_NOTICE_PROTECTION = "notice_protection"
        private const val KEY_NOTICE_STORAGE = "notice_storage"
        private const val KEY_NOTICE_DANGER_APP = "notice_danger_app"
        private const val KEY_NOTICE_RISKY_CALL = "notice_risky_call"
        private const val KEY_NOTICE_ACCESS = "notice_access"
        private const val KEY_PHOTO_PLACE = "photo_place"
        private const val KEY_PHOTO_LOCK = "photo_lock_screen"
        private const val KEY_WEEKLY_CARD = "weekly_card"
        private const val KEY_READ_ALOUD = "read_aloud"
        private const val KEY_DAY_PART = "day_part"
        private const val KEY_TAP_GUARD = "tap_guard"
    }
}
