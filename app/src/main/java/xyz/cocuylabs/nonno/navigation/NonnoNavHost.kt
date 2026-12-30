package xyz.cocuylabs.nonno.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import xyz.cocuylabs.nonno.AppContainer
import xyz.cocuylabs.nonno.MainActivity
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.AllowedAppsScreen
import xyz.cocuylabs.nonno.apps.CarefulApp
import xyz.cocuylabs.nonno.apps.EducationScreen
import xyz.cocuylabs.nonno.apps.FACEBOOK_PACKAGES
import xyz.cocuylabs.nonno.apps.FILES_PACKAGES
import xyz.cocuylabs.nonno.apps.InstallSession
import xyz.cocuylabs.nonno.apps.NewAppActivity
import xyz.cocuylabs.nonno.apps.NewAppsScreen
import xyz.cocuylabs.nonno.apps.RecommendedAppsScreen
import xyz.cocuylabs.nonno.apps.StorageScreen
import xyz.cocuylabs.nonno.backup.BackupScreen
import xyz.cocuylabs.nonno.checkin.CheckInMessages
import xyz.cocuylabs.nonno.checkin.CheckInRules
import xyz.cocuylabs.nonno.checkin.checkInNotices
import xyz.cocuylabs.nonno.delivery.DeliveryHoursScreen
import xyz.cocuylabs.nonno.delivery.DeliveryLinkResultScreen
import xyz.cocuylabs.nonno.delivery.DeliveryOffScreen
import xyz.cocuylabs.nonno.delivery.DeliverySendScreen
import xyz.cocuylabs.nonno.delivery.DeliveryStatusScreen
import xyz.cocuylabs.nonno.family.AccessNoticeScreen
import xyz.cocuylabs.nonno.family.AlwaysRingScreen
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.family.FamilyHomeScreen
import xyz.cocuylabs.nonno.family.Favorite
import xyz.cocuylabs.nonno.family.FavoritesEditScreen
import xyz.cocuylabs.nonno.family.FavoritesScreen
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeMode
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.family.OptionsScreen
import xyz.cocuylabs.nonno.family.OptionsViewModel
import xyz.cocuylabs.nonno.family.PairMode
import xyz.cocuylabs.nonno.family.PairScreen
import xyz.cocuylabs.nonno.family.PairViewModel
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.family.ProtectionChecklistScreen
import xyz.cocuylabs.nonno.family.QuietLogScreen
import xyz.cocuylabs.nonno.family.RemovePairScreen
import xyz.cocuylabs.nonno.family.SecretWordScreen
import xyz.cocuylabs.nonno.family.SendMessageScreen
import xyz.cocuylabs.nonno.family.SilenceAddScreen
import xyz.cocuylabs.nonno.family.SilenceConfirmScreen
import xyz.cocuylabs.nonno.family.SilenceListScreen
import xyz.cocuylabs.nonno.family.SosScreen
import xyz.cocuylabs.nonno.family.phoneStatusMessage
import xyz.cocuylabs.nonno.help.PersonHelpScreen
import xyz.cocuylabs.nonno.help.PinScreen
import xyz.cocuylabs.nonno.help.PinViewModel
import xyz.cocuylabs.nonno.help.WhatNonnoDoesScreen
import xyz.cocuylabs.nonno.home.ClassicEditActions
import xyz.cocuylabs.nonno.home.HomeScreen
import xyz.cocuylabs.nonno.home.HomeTile
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.home.HomeTilesScreen
import xyz.cocuylabs.nonno.home.HomeViewModel
import xyz.cocuylabs.nonno.home.PhotoScreen
import xyz.cocuylabs.nonno.home.PhotosEditScreen
import xyz.cocuylabs.nonno.home.TodayActions
import xyz.cocuylabs.nonno.home.TodayContent
import xyz.cocuylabs.nonno.home.TodayScreen
import xyz.cocuylabs.nonno.home.accessNotice
import xyz.cocuylabs.nonno.home.dangerAppNotice
import xyz.cocuylabs.nonno.home.riskyCallNotice
import xyz.cocuylabs.nonno.medicine.MedicineAddScreen
import xyz.cocuylabs.nonno.medicine.MedicineSchedule
import xyz.cocuylabs.nonno.medicine.MedicinesScreen
import xyz.cocuylabs.nonno.medicine.medicineNotice
import xyz.cocuylabs.nonno.medicine.medicineTime
import xyz.cocuylabs.nonno.medicine.rememberMinute
import xyz.cocuylabs.nonno.remote.ChangeSendScreen
import xyz.cocuylabs.nonno.scam.ScamCardScreen
import xyz.cocuylabs.nonno.scam.ScamCheckScreen
import xyz.cocuylabs.nonno.scam.thisWeeksCard
import xyz.cocuylabs.nonno.scam.weeklyCardNotice
import xyz.cocuylabs.nonno.scam.weeklyCardTitle
import xyz.cocuylabs.nonno.setup.SetupScreen

@Serializable
data object HomeKey : NavKey

@Serializable
data object PinKey : NavKey

@Serializable
data object ChangePinKey : NavKey

@Serializable
data object OptionsKey : NavKey

@Serializable
data object PairHomeKey : NavKey

@Serializable
data object PairHelperKey : NavKey

@Serializable
data object PairShowKey : NavKey

@Serializable
data object PairApprovalKey : NavKey

@Serializable
data object PairCheckKey : NavKey

@Serializable
data object RemovePairKey : NavKey

@Serializable
data object SilenceListKey : NavKey

@Serializable
data object SilenceAddKey : NavKey

@Serializable
data class SilenceConfirmKey(
    val e164: String,
) : NavKey

@Serializable
data object AlwaysRingKey : NavKey

@Serializable
data object AlwaysRingAddKey : NavKey

@Serializable
data object QuietLogKey : NavKey

@Serializable
data object FamilyKey : NavKey

@Serializable
data object SosKey : NavKey

@Serializable
data object PhotoKey : NavKey

/** Plan 025: the basic home's «Hoy» button opens the page as a screen. */
@Serializable
data object TodayKey : NavKey

@Serializable
data object SetupKey : NavKey

@Serializable
data object FavoritesKey : NavKey

@Serializable
data object FavoritesEditKey : NavKey

@Serializable
data object FavoriteAddKey : NavKey

@Serializable
data object PhotosEditKey : NavKey

@Serializable
data object ScamCheckKey : NavKey

@Serializable
data object MedicinesKey : NavKey

@Serializable
data object SecretWordKey : NavKey

@Serializable
data object ChangeSendKey : NavKey

@Serializable
data object BackupKey : NavKey

@Serializable
data object MedicineAddKey : NavKey

@Serializable
data class ScamCardKey(
    val index: Int,
) : NavKey

@Serializable
data class SendKey(
    val body: String,
) : NavKey

@Serializable
data object AllowedAppsKey : NavKey

@Serializable
data object RecommendedAppsKey : NavKey

@Serializable
data object HomeTilesKey : NavKey

@Serializable
data object NewAppsKey : NavKey

/** Plan 026: back from «Instalar una app», the card of the app that arrived. */
@Serializable
data class InstalledAppKey(
    val packageName: String,
) : NavKey

@Serializable
data object StorageKey : NavKey

@Serializable
data object DeliveryKey : NavKey

@Serializable
data object DeliveryHoursKey : NavKey

@Serializable
data object DeliveryUnlockKey : NavKey

@Serializable
data object DeliveryEndKey : NavKey

@Serializable
data object DeliverySendKey : NavKey

@Serializable
data object ChecklistKey : NavKey

@Serializable
data class StatusSendKey(
    val place: String? = null,
) : NavKey

@Serializable
data class OptionsPageKey(
    val page: String,
) : NavKey

@Serializable
data object PersonHelpKey : NavKey

@Serializable
data object WhatNonnoKey : NavKey

@Serializable
data class CarefulKey(
    val app: String,
    val packageName: String? = null,
    /** Plan 025, «Noticias»: open the browser on a new tab, where Brave keeps Brave News. */
    val newTab: Boolean = false,
) : NavKey

@Composable
fun NonnoNavHost(container: AppContainer) {
    val backStack = rememberNavBackStack(HomeKey)
    // Plan 026: what arrives after «Instalar una app» opens its card when the helper comes back to Nonno.
    val appWatch by container.quarantineStore.watch.collectAsState()
    LaunchedEffect(appWatch.pending) {
        val arrived = InstallSession.arrived(appWatch.pending, System.currentTimeMillis())
        if (arrived.isNotEmpty()) {
            InstallSession.end()
            backStack.add(InstalledAppKey(arrived.first()))
        }
    }
    val returnHome = (LocalContext.current.findActivity() as? MainActivity)?.returnHome?.intValue ?: 0
    LaunchedEffect(returnHome) {
        if (returnHome == 0) return@LaunchedEffect
        while (backStack.size > 1) backStack.removeLastOrNull()
    }
    // The system back button must not uncover the previous app. NavDisplay only
    // takes Back while a screen is stacked on the grid.
    BackHandler(enabled = backStack.size <= 1) {}

    NavDisplay(
        backStack = backStack,
        // Home is the root of a launcher: Back there must do nothing.
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<HomeKey> {
                    val viewModel: HomeViewModel =
                        viewModel(
                            factory =
                                viewModelFactory {
                                    initializer {
                                        HomeViewModel(
                                            container.clockSource,
                                            container.appLauncher,
                                            container.quarantineStore.pending,
                                            container.deliveryWindows,
                                            container.familySettings.deliveryStart,
                                        )
                                    }
                                },
                        )
                    val state by viewModel.state.collectAsState()
                    val watch by container.quarantineStore.watch.collectAsState()
                    val storedTiles by container.familySettings.homeTiles.collectAsState()
                    val background by container.homeBackground.photo.collectAsState()
                    val homeMode by container.familySettings.homeMode.collectAsState()
                    val classicDragLocked by container.familySettings.classicDragLocked.collectAsState()
                    val cleanLook by container.familySettings.cleanLook.collectAsState()
                    val fixedLayout by container.familySettings.fixedLayout.collectAsState()
                    val pageLayout by container.familySettings.pageLayout.collectAsState()
                    val phoneNotices by container.familySettings.phoneNotices.collectAsState()
                    val photoPlace by container.familySettings.photoPlace.collectAsState()
                    val factory = remember { container.appDirectory.factoryPackages() }
                    val extras =
                        remember(watch.approved, factory) {
                            watch.approved.filter { it !in factory }.toSet()
                        }
                    val layout =
                        remember(storedTiles, extras, fixedLayout) {
                            HomeTiles.reconcile(storedTiles, extras, fixedLayout.capacity)
                        }
                    val resolver = LocalContext.current.contentResolver
                    val classicEdit =
                        remember(extras, resolver) {
                            ClassicEditActions(
                                onHide = { id -> container.familySettings.hideHomeTile(id, extras) },
                                canUninstall = { id -> HomeTiles.packageOf(id) in extras },
                                onUninstall = { id -> HomeTiles.packageOf(id)?.let(container.appDirectory::uninstall) },
                                onPickPhoto = { uri -> container.familyPhoto.replaceShown(resolver, uri) },
                                onRemovePhoto = container.familyPhoto::removeShown,
                            )
                        }
                    val tiles = layout.order.mapNotNull { HomeTiles.toTile(it) }
                    val appLabels =
                        remember(layout.order) {
                            tiles
                                .mapNotNull { tile ->
                                    val app = tile as? HomeTile.App ?: return@mapNotNull null
                                    val label =
                                        container.appDirectory.describe(app.packageName)?.label
                                            ?: return@mapNotNull null
                                    app.packageName to label
                                }.toMap()
                        }
                    val pending by container.accessWatch.notice.collectAsState()
                    val today = state.now?.toLocalDate()
                    LaunchedEffect(today) { today?.let { container.homeBackground.showDay(it.toEpochDay()) } }
                    val trusted by container.safetyStore.trusted.collectAsState()
                    val weeklyCard by container.familySettings.weeklyCard.collectAsState()
                    val medicines by container.medicines.medicines.collectAsState()
                    val taken by container.medicines.taken.collectAsState()
                    val minute = rememberMinute()
                    val todayActions = rememberToday(container, onOpen = { backStack.add(it) })
                    val resources = LocalResources.current
                    val checkIn by container.checkIn.state.collectAsState()
                    val dayPart by container.familySettings.dayPart.collectAsState()
                    // A Trust tap in Options takes effect at once, without waiting for the next resume.
                    val notice = pending.filterNot { it.packageName in trusted }
                    var accessOpen by remember { mutableStateOf(false) }
                    val waitingApps by container.quarantineStore.pending.collectAsState()
                    var riskyClosed by remember { mutableIntStateOf(0) }
                    val homeContext = LocalContext.current
                    val helperRecord = container.pairingStore.record()
                    val canTellHelper = helperRecord?.role == PhoneRole.HOME && helperRecord.helperE164 != null
                    val showAccess = accessOpen && notice.isNotEmpty()
                    Box(Modifier.fillMaxSize()) {
                        HomeScreen(
                            // TalkBack must not wander onto the grid behind the notice.
                            modifier = if (!showAccess) Modifier else Modifier.clearAndSetSemantics {},
                            state = state,
                            tiles = tiles,
                            appLabels = appLabels,
                            onAppTile = viewModel::onAppTile,
                            onFamilyTile = { backStack.add(FamilyKey) },
                            onSos = { backStack.add(SosKey) },
                            onStorage = { backStack.add(StorageKey) },
                            onDelivery = { backStack.add(DeliveryKey) },
                            onExtraApp = { packageName ->
                                val kind = container.appDirectory.carefulKind(packageName)
                                if (kind != null) {
                                    backStack.add(CarefulKey(kind.name, packageName))
                                } else if (!container.appDirectory.launchPackage(packageName)) {
                                    viewModel.showMissing()
                                }
                            },
                            onHelp = { backStack.add(PersonHelpKey) },
                            onDialogDismissed = viewModel::onDialogDismissed,
                            background = background,
                            classic = homeMode == HomeMode.CLASSIC,
                            classicLayout = layout,
                            classicDragLocked = classicDragLocked,
                            cleanLook = cleanLook,
                            today = todayActions,
                            noticeToggles = phoneNotices,
                            photoPlace = photoPlace,
                            onOpenPhoto = { backStack.add(PhotoKey) },
                            onFavorites = { backStack.add(FavoritesKey) },
                            onScamCheck = { backStack.add(ScamCheckKey) },
                            dayPart = dayPart,
                            onTellHelper = if (canTellHelper) { body -> backStack.add(SendKey(body)) } else null,
                            extraNotices =
                                listOfNotNull(
                                    medicineNotice(container.medicines, minute, medicines, taken),
                                    if (phoneNotices.dangerApp) {
                                        dangerAppNotice(
                                            waitingApps,
                                            label = { container.appDirectory.describe(it)?.label },
                                        ) { homeContext.startActivity(Intent(homeContext, NewAppActivity::class.java)) }
                                    } else {
                                        null
                                    },
                                    if (phoneNotices.riskyCall) {
                                        // Read again each minute and right after «Entendido».
                                        riskyClosed.let {
                                            riskyCallNotice(
                                                System.currentTimeMillis(),
                                            ) { riskyClosed++ }
                                        }
                                    } else {
                                        null
                                    },
                                    if (phoneNotices.access) accessNotice(notice) { accessOpen = true } else null,
                                    if (weeklyCard) {
                                        weeklyCardNotice(
                                            thisWeeksCard(),
                                        ) { index -> backStack.add(ScamCardKey(index)) }
                                    } else {
                                        null
                                    },
                                ) +
                                    checkInNotices(
                                        checkIn,
                                        paired = container.pairingStore.record()?.helperE164 != null,
                                        now = minute,
                                        onDaily = {
                                            container.checkIn.markDailyDone(minute.toLocalDate())
                                            backStack.add(SendKey(CheckInMessages.daily(resources)))
                                        },
                                        onSummary = {
                                            val today = minute.toLocalDate()
                                            val counts =
                                                CheckInRules.lastWeek(
                                                    checkIn.counts,
                                                    checkIn.lastCounts,
                                                    today,
                                                )
                                            container.checkIn.markSummaryDone(today)
                                            backStack.add(SendKey(CheckInMessages.summary(resources, counts)))
                                        },
                                    ),
                            fixedLayout = fixedLayout,
                            pageLayout = pageLayout.count,
                            onClassicDrop = { id, drop ->
                                container.familySettings.applyClassicDrop(id, drop, extras)
                            },
                            onClassicOverflow = { page -> container.familySettings.spillClassicPage(page, extras) },
                            onAddPage = { index ->
                                container.familySettings.addClassicPageAfter(extras, index)
                            },
                            onRemovePage = { index ->
                                container.familySettings.removeClassicPageAt(extras, index)
                            },
                            onDiscardEmptyTail = {
                                container.familySettings.discardEmptyTail(extras)
                            },
                            onClassicFit = container.familySettings::noteClassicFit,
                            classicEdit = classicEdit,
                        )
                        if (showAccess) {
                            val close = {
                                container.accessWatch.dismiss()
                                accessOpen = false
                            }
                            BackHandler(onBack = close)
                            AccessNoticeScreen(
                                apps = notice,
                                canTell = canTellHelper,
                                onTell = { body ->
                                    close()
                                    backStack.add(SendKey(body))
                                },
                                onClose = close,
                            )
                        }
                    }
                }
                entry<PinKey> {
                    PinRoute(
                        container = container,
                        replacing = false,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = {
                            backStack.removeLastOrNull()
                            backStack.add(OptionsKey)
                            // Plan 005: the first unlock goes on to the setup; later ones stay in Settings.
                            if (!container.setupStore.started()) {
                                container.setupStore.markStarted()
                                backStack.add(SetupKey)
                            }
                        },
                    )
                }
                entry<SetupKey> {
                    val progress by container.setupStore.progress.collectAsState()
                    val homeMode by container.familySettings.homeMode.collectAsState()
                    val paired = container.pairingStore.record() != null
                    SetupScreen(
                        progress = progress,
                        paired = paired,
                        homeMode = homeMode,
                        onHomeMode = container.familySettings::setHomeMode,
                        onDone = { container.setupStore.update(progress.did(it)) },
                        onSkip = { container.setupStore.update(progress.skip(it)) },
                        onPair = { backStack.add(PairHomeKey) },
                        onHomeTiles = { backStack.add(HomeTilesKey) },
                        onAllowedApps = { backStack.add(AllowedAppsKey) },
                        onChecklist = { backStack.add(ChecklistKey) },
                        onFinish = { backStack.removeLastOrNull() },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<ChangePinKey> {
                    PinRoute(
                        container = container,
                        replacing = true,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = { backStack.removeLastOrNull() },
                    )
                }
                entry<OptionsKey> {
                    val context = LocalContext.current
                    OptionsRoute(
                        container = container,
                        page = null,
                        onPairHome = { backStack.add(PairHomeKey) },
                        onPairHelper = { backStack.add(PairHelperKey) },
                        onShowCode = { backStack.add(PairShowKey) },
                        onMakeCode = { backStack.add(PairApprovalKey) },
                        onCheckCode = { backStack.add(PairCheckKey) },
                        onRemovePairing = { backStack.add(RemovePairKey) },
                        onNumbers = { backStack.add(SilenceListKey) },
                        onFavorites = { backStack.add(FavoritesEditKey) },
                        onPhotos = { backStack.add(PhotosEditKey) },
                        onMedicines = { backStack.add(MedicinesKey) },
                        onSecretWord = { backStack.add(SecretWordKey) },
                        onBackup = { backStack.add(BackupKey) },
                        onAlwaysRing = { backStack.add(AlwaysRingKey) },
                        onQuieted = { backStack.add(QuietLogKey) },
                        onSendDelivery = { backStack.add(DeliverySendKey) },
                        onSendChange = { backStack.add(ChangeSendKey) },
                        onAllowed = { backStack.add(AllowedAppsKey) },
                        onRecommended = { backStack.add(RecommendedAppsKey) },
                        onHomeTiles = { backStack.add(HomeTilesKey) },
                        onCareful = { app -> backStack.add(CarefulKey(app.name)) },
                        onInstallApp = {
                            InstallSession.start(
                                container.quarantineStore.watch.value.pending,
                                System.currentTimeMillis(),
                            )
                            if (!container.appDirectory.launch(CarefulApp.PLAY_STORE)) InstallSession.end()
                        },
                        onUnknownSource = { packageName ->
                            try {
                                context.startActivity(container.appDirectory.unknownSourceIntent(packageName))
                            } catch (_: ActivityNotFoundException) {
                                // The settings screen is missing on this phone. The button stays.
                            }
                        },
                        onChecklist = { backStack.add(ChecklistKey) },
                        onSetup = { backStack.add(SetupKey) },
                        onOpenPage = { page -> backStack.add(OptionsPageKey(page)) },
                        onChangePin = { backStack.add(ChangePinKey) },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<OptionsPageKey> { key ->
                    val context = LocalContext.current
                    OptionsRoute(
                        container = container,
                        page = key.page,
                        onPairHome = { backStack.add(PairHomeKey) },
                        onPairHelper = { backStack.add(PairHelperKey) },
                        onShowCode = { backStack.add(PairShowKey) },
                        onMakeCode = { backStack.add(PairApprovalKey) },
                        onCheckCode = { backStack.add(PairCheckKey) },
                        onRemovePairing = { backStack.add(RemovePairKey) },
                        onNumbers = { backStack.add(SilenceListKey) },
                        onFavorites = { backStack.add(FavoritesEditKey) },
                        onPhotos = { backStack.add(PhotosEditKey) },
                        onMedicines = { backStack.add(MedicinesKey) },
                        onSecretWord = { backStack.add(SecretWordKey) },
                        onBackup = { backStack.add(BackupKey) },
                        onAlwaysRing = { backStack.add(AlwaysRingKey) },
                        onQuieted = { backStack.add(QuietLogKey) },
                        onSendDelivery = { backStack.add(DeliverySendKey) },
                        onSendChange = { backStack.add(ChangeSendKey) },
                        onAllowed = { backStack.add(AllowedAppsKey) },
                        onRecommended = { backStack.add(RecommendedAppsKey) },
                        onHomeTiles = { backStack.add(HomeTilesKey) },
                        onCareful = { app -> backStack.add(CarefulKey(app.name)) },
                        onInstallApp = {
                            InstallSession.start(
                                container.quarantineStore.watch.value.pending,
                                System.currentTimeMillis(),
                            )
                            if (!container.appDirectory.launch(CarefulApp.PLAY_STORE)) InstallSession.end()
                        },
                        onUnknownSource = { packageName ->
                            try {
                                context.startActivity(container.appDirectory.unknownSourceIntent(packageName))
                            } catch (_: ActivityNotFoundException) {
                                // The settings screen is missing on this phone. The button stays.
                            }
                        },
                        onChecklist = { backStack.add(ChecklistKey) },
                        onSetup = { backStack.add(SetupKey) },
                        onOpenPage = { page -> backStack.add(OptionsPageKey(page)) },
                        onChangePin = { backStack.add(ChangePinKey) },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<PairHomeKey> {
                    PairRoute(container, PairMode.HOME, onLeave = { backStack.removeLastOrNull() })
                }
                entry<PairHelperKey> {
                    PairRoute(container, PairMode.HELPER, onLeave = { backStack.removeLastOrNull() })
                }
                entry<PairShowKey> {
                    PairRoute(container, PairMode.SHOW, onLeave = { backStack.removeLastOrNull() })
                }
                entry<PairApprovalKey> {
                    PairRoute(container, PairMode.APPROVAL, onLeave = { backStack.removeLastOrNull() })
                }
                entry<PairCheckKey> {
                    PairRoute(container, PairMode.CHECK, onLeave = { backStack.removeLastOrNull() })
                }
                entry<RemovePairKey> {
                    val viewModel = optionsViewModel(container)
                    RemovePairScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onRemove = {
                            viewModel.clearPairing()
                            backStack.removeLastOrNull()
                        },
                    )
                }
                entry<SilenceListKey> {
                    val viewModel = optionsViewModel(container)
                    val state by viewModel.state.collectAsState()
                    SilenceListScreen(
                        bans = state.bans,
                        onBack = { backStack.removeLastOrNull() },
                        onAdd = { backStack.add(SilenceAddKey) },
                        onRemove = viewModel::removeBan,
                        onRefresh = viewModel::refresh,
                    )
                }
                entry<SilenceAddKey> {
                    SilenceAddScreen(
                        title = stringResource(R.string.options_numbers_added_title),
                        onBack = { backStack.removeLastOrNull() },
                        onSave = { number -> backStack.add(SilenceConfirmKey(number)) },
                    )
                }
                entry<SilenceConfirmKey> { key ->
                    val viewModel = optionsViewModel(container)
                    val state by viewModel.state.collectAsState()
                    SilenceConfirmScreen(
                        e164 = key.e164,
                        onAllowList = state.alwaysRing.any { HelperNumbers.sameDigits(it, key.e164) },
                        helperE164 = state.record?.helperE164,
                        onBack = { backStack.removeLastOrNull() },
                        onSave = { span, action, note ->
                            viewModel.addBan(key.e164, span, action, note)
                            backStack.removeLastOrNull()
                            backStack.removeLastOrNull()
                        },
                    )
                }
                entry<AlwaysRingKey> {
                    val viewModel = optionsViewModel(container)
                    val state by viewModel.state.collectAsState()
                    AlwaysRingScreen(
                        numbers = state.alwaysRing,
                        onBack = { backStack.removeLastOrNull() },
                        onAdd = { backStack.add(AlwaysRingAddKey) },
                        onRemove = viewModel::removeAlwaysRing,
                        onRefresh = viewModel::refresh,
                    )
                }
                entry<AlwaysRingAddKey> {
                    val viewModel = optionsViewModel(container)
                    SilenceAddScreen(
                        title = stringResource(R.string.whitelist_add_title),
                        onBack = { backStack.removeLastOrNull() },
                        onSave = { number ->
                            viewModel.addAlwaysRing(number)
                            backStack.removeLastOrNull()
                        },
                    )
                }
                entry<QuietLogKey> {
                    val viewModel = optionsViewModel(container)
                    val state by viewModel.state.collectAsState()
                    QuietLogScreen(
                        calls = state.quieted,
                        onBack = { backStack.removeLastOrNull() },
                        onRefresh = viewModel::refresh,
                    )
                }
                entry<FamilyKey> {
                    val secretWord by container.secretWord.word.collectAsState()
                    FamilyHomeScreen(
                        pairing = container.pairingStore,
                        onBack = { backStack.removeLastOrNull() },
                        onMessage = { body -> backStack.add(SendKey(body)) },
                        onSendStatus = { place -> backStack.add(StatusSendKey(place)) },
                        secretWord = secretWord,
                    )
                }
                entry<PersonHelpKey> {
                    PersonHelpScreen(
                        pairing = container.pairingStore,
                        onWrite = { backStack.add(FamilyKey) },
                        onWhatNonnoDoes = { backStack.add(WhatNonnoKey) },
                        onScamCheck = { backStack.add(ScamCheckKey) },
                        onSettings = { backStack.add(PinKey) },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<WhatNonnoKey> {
                    WhatNonnoDoesScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<BackupKey> {
                    BackupScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<ChangeSendKey> {
                    ChangeSendScreen(pairing = container.pairingStore, onBack = { backStack.removeLastOrNull() })
                }
                entry<SecretWordKey> {
                    val word by container.secretWord.word.collectAsState()
                    SecretWordScreen(
                        word = word,
                        onSave = {
                            container.secretWord.set(it)
                            backStack.removeLastOrNull()
                        },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<MedicinesKey> {
                    val medicines by container.medicines.medicines.collectAsState()
                    MedicinesScreen(
                        medicines = medicines,
                        onAdd = { backStack.add(MedicineAddKey) },
                        onRemove = container.medicines::remove,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<MedicineAddKey> {
                    MedicineAddScreen(
                        onSave = { name, minutes, days ->
                            if (container.medicines.add(name, minutes, days)) backStack.removeLastOrNull()
                        },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<ScamCheckKey> {
                    ScamCheckScreen(
                        helperE164 = container.pairingStore.record()?.helperE164,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<ScamCardKey> { key ->
                    ScamCardScreen(key.index, onBack = { backStack.removeLastOrNull() })
                }
                entry<FavoritesKey> {
                    val favorites by container.favorites.favorites.collectAsState()
                    FavoritesScreen(
                        favorites = favorites,
                        helperE164 = container.pairingStore.record()?.helperE164,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<FavoritesEditKey> {
                    val favorites by container.favorites.favorites.collectAsState()
                    FavoritesEditScreen(
                        favorites = favorites,
                        onAdd = container.favorites::add,
                        onTypeNumber = { backStack.add(FavoriteAddKey) },
                        onMove = container.favorites::move,
                        onRemove = container.favorites::remove,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<FavoriteAddKey> {
                    SilenceAddScreen(
                        title = stringResource(R.string.favorites_add_number),
                        onBack = { backStack.removeLastOrNull() },
                        onSave = { number ->
                            container.favorites.add(Favorite(number, HelperNumbers.display(number)))
                            backStack.removeLastOrNull()
                        },
                    )
                }
                entry<TodayKey> {
                    val today = rememberToday(container, onOpen = { backStack.add(it) })
                    if (today == null) {
                        LaunchedEffect(Unit) { backStack.removeLastOrNull() }
                    } else {
                        TodayScreen(today, onBack = { backStack.removeLastOrNull() })
                    }
                }
                entry<PhotoKey> {
                    PhotoScreen(container.homeBackground, onBack = { backStack.removeLastOrNull() })
                }
                entry<PhotosEditKey> {
                    val resolver = LocalContext.current.contentResolver
                    PhotosEditScreen(
                        container.homeBackground,
                        onAdd = { uri -> container.familyPhoto.add(resolver, uri) },
                        onMove = container.familyPhoto::move,
                        onRemove = container.familyPhoto::remove,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<SosKey> {
                    val tiles by container.familySettings.homeTiles.collectAsState()
                    SosScreen(
                        pairing = container.pairingStore,
                        onBack = { backStack.removeLastOrNull() },
                        onWrite = { body -> backStack.add(SendKey(body)) },
                        phoneOnHome = HomeTiles.PHONE !in tiles.hidden,
                    )
                }
                entry<SendKey> { key ->
                    SendMessageScreen(
                        pairing = container.pairingStore,
                        body = key.body,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<RecommendedAppsKey> {
                    RecommendedAppsScreen(
                        installed = container.appDirectory::isInstalled,
                        onInstall = { packageName ->
                            // Like «Instalar una app»: on return, what arrived opens its card, still asking for the PIN.
                            InstallSession.start(
                                container.quarantineStore.watch.value.pending,
                                System.currentTimeMillis(),
                            )
                            if (!container.appDirectory.openPlayListing(packageName)) InstallSession.end()
                        },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<AllowedAppsKey> {
                    AllowedAppsScreen(
                        store = container.quarantineStore,
                        directory = container.appDirectory,
                        settings = container.familySettings,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<HomeTilesKey> {
                    HomeTilesScreen(
                        settings = container.familySettings,
                        store = container.quarantineStore,
                        directory = container.appDirectory,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<NewAppsKey> {
                    NewAppsScreen(
                        store = container.quarantineStore,
                        directory = container.appDirectory,
                        pinStore = container.pinStore,
                        pairing = container.pairingStore,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<InstalledAppKey> { key ->
                    NewAppsScreen(
                        store = container.quarantineStore,
                        directory = container.appDirectory,
                        pinStore = container.pinStore,
                        pairing = container.pairingStore,
                        onBack = { backStack.removeLastOrNull() },
                        installed = key.packageName,
                        onUseForNews = container.familySettings::setNewsPackage,
                    )
                }
                entry<StorageKey> {
                    StorageScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<DeliveryKey> {
                    val until by container.deliveryWindows.until.collectAsState()
                    val start by container.familySettings.deliveryStart.collectAsState()
                    val open = until > System.currentTimeMillis()
                    when {
                        open -> {
                            DeliveryStatusScreen(
                                untilMillis = until,
                                canEnd = container.pinStore.hasPin(),
                                onEnd = { backStack.add(DeliveryEndKey) },
                                onBack = { backStack.removeLastOrNull() },
                            )
                        }

                        start == DeliveryStart.OFF -> {
                            DeliveryOffScreen(onBack = { backStack.removeLastOrNull() })
                        }

                        start == DeliveryStart.PIN && container.pinStore.hasPin() -> {
                            LaunchedEffect(Unit) {
                                backStack.removeLastOrNull()
                                backStack.add(DeliveryUnlockKey)
                            }
                        }

                        start == DeliveryStart.PIN -> {
                            DeliveryLinkResultScreen(
                                message = stringResource(R.string.delivery_needs_pin),
                                onClose = { backStack.removeLastOrNull() },
                            )
                        }

                        else -> {
                            LaunchedEffect(Unit) {
                                backStack.removeLastOrNull()
                                backStack.add(DeliveryHoursKey)
                            }
                        }
                    }
                }
                entry<DeliveryHoursKey> {
                    DeliveryHoursScreen(
                        store = container.deliveryWindows,
                        onDone = {
                            while (backStack.size > 1) backStack.removeLastOrNull()
                        },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<DeliveryUnlockKey> {
                    PinRoute(
                        container = container,
                        replacing = false,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = {
                            backStack.removeLastOrNull()
                            backStack.add(DeliveryHoursKey)
                        },
                    )
                }
                entry<DeliveryEndKey> {
                    PinRoute(
                        container = container,
                        replacing = false,
                        onLeave = { backStack.removeLastOrNull() },
                        onDone = {
                            container.deliveryWindows.clear()
                            while (backStack.size > 1) backStack.removeLastOrNull()
                        },
                    )
                }
                entry<DeliverySendKey> {
                    DeliverySendScreen(
                        pairing = container.pairingStore,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<StatusSendKey> { key ->
                    val context = LocalContext.current
                    val placeLine = key.place?.let { stringResource(R.string.status_line_place, it) }
                    val body =
                        remember(placeLine) {
                            val status =
                                phoneStatusMessage(
                                    context,
                                    container.accessWatch.all(),
                                    container.safetyStore.trusted.value,
                                )
                            if (placeLine == null) status else status + "\n" + placeLine
                        }
                    SendMessageScreen(
                        pairing = container.pairingStore,
                        body = body,
                        onBack = { backStack.removeLastOrNull() },
                        note =
                            stringResource(
                                if (key.place == null) R.string.status_consent else R.string.status_consent_place,
                            ),
                    )
                }
                entry<ChecklistKey> {
                    val checked by container.safetyStore.checked.collectAsState()
                    val record = container.pairingStore.record()
                    ProtectionChecklistScreen(
                        checked = checked,
                        helperE164 = record?.takeIf { it.role == PhoneRole.HOME }?.helperE164,
                        onCheck = container.safetyStore::setChecked,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<CarefulKey> { key ->
                    val app = remember(key.app) { runCatching { CarefulApp.valueOf(key.app) }.getOrNull() }
                    if (app == null) {
                        LaunchedEffect(key.app) { backStack.removeLastOrNull() }
                    } else {
                        var missing by remember { mutableStateOf(false) }
                        EducationScreen(
                            app = app,
                            failed = missing,
                            onBack = { backStack.removeLastOrNull() },
                            onOpen = { missing = !container.appDirectory.launch(app, key.packageName, key.newTab) },
                        )
                    }
                }
            },
    )
}

/**
 * Plan 025: «Hoy» and «Noticias», for the home and for the basic home's «Hoy» screen. Null when the helper shows
 * neither. [onOpen] adds a screen: the news app after the browser warning, the photos, the card, «Hoy» itself.
 */
@Composable
private fun rememberToday(
    container: AppContainer,
    onOpen: (NavKey) -> Unit,
): TodayActions? {
    val storedTiles by container.familySettings.homeTiles.collectAsState()
    val todayShown = HomeTiles.isShown(storedTiles, HomeTiles.TODAY)
    val newsShown = HomeTiles.isShown(storedTiles, HomeTiles.NEWS)
    if (!todayShown && !newsShown) return null
    val watch by container.quarantineStore.watch.collectAsState()
    val background by container.homeBackground.photo.collectAsState()
    val weeklyCard by container.familySettings.weeklyCard.collectAsState()
    val medicines by container.medicines.medicines.collectAsState()
    val taken by container.medicines.taken.collectAsState()
    val minute = rememberMinute()
    val chosenNews by container.familySettings.newsPackage.collectAsState()
    val newsPackage =
        remember(watch.pending, chosenNews) { container.appDirectory.newsPackage(watch.pending, chosenNews) }
    val newsLabel = remember(newsPackage) { newsPackage?.let { container.appDirectory.describe(it)?.label } }
    val nextDose = MedicineSchedule.laterToday(medicines, minute, taken)
    val weekIndex = thisWeeksCard()
    val content =
        TodayContent(
            newsApp = newsLabel,
            dose = nextDose?.let { it.medicine.name to medicineTime(it.minute) },
            photo = background,
            weeklyCard = if (weeklyCard) weeklyCardTitle(weekIndex) else null,
        )
    return TodayActions(
        content = content,
        page = todayShown,
        onNews = { newsPackage?.let { onOpen(CarefulKey(CarefulApp.BROWSER.name, it, newTab = true)) } },
        onPhoto = { onOpen(PhotoKey) },
        onWeeklyCard = { onOpen(ScamCardKey(weekIndex)) },
        onOpen = { onOpen(TodayKey) },
    )
}

@Composable
private fun optionsViewModel(container: AppContainer): OptionsViewModel {
    val activity = LocalContext.current.findActivity()
    return viewModel(
        viewModelStoreOwner = activity,
        key = "family-options",
        factory =
            viewModelFactory {
                initializer {
                    OptionsViewModel(
                        container.familySettings,
                        container.pairingStore,
                    )
                }
            },
    )
}

private fun Context.findActivity(): ComponentActivity {
    var current = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    error("Options needs an activity")
}

@Composable
private fun OptionsRoute(
    container: AppContainer,
    page: String?,
    onOpenPage: (String) -> Unit,
    onChangePin: () -> Unit,
    onPairHome: () -> Unit,
    onPairHelper: () -> Unit,
    onShowCode: () -> Unit,
    onMakeCode: () -> Unit,
    onCheckCode: () -> Unit,
    onRemovePairing: () -> Unit,
    onNumbers: () -> Unit,
    onFavorites: () -> Unit,
    onPhotos: () -> Unit,
    onMedicines: () -> Unit,
    onSecretWord: () -> Unit,
    onBackup: () -> Unit,
    onAlwaysRing: () -> Unit,
    onQuieted: () -> Unit,
    onSendDelivery: () -> Unit,
    onSendChange: () -> Unit,
    onAllowed: () -> Unit,
    onRecommended: () -> Unit,
    onHomeTiles: () -> Unit,
    onCareful: (CarefulApp) -> Unit,
    onInstallApp: () -> Unit,
    onUnknownSource: (String) -> Unit,
    onChecklist: () -> Unit,
    onSetup: () -> Unit,
    onBack: () -> Unit,
) {
    val sources =
        listOf(
            R.string.options_source_chrome to listOf("com.android.chrome"),
            R.string.options_source_facebook to FACEBOOK_PACKAGES,
            R.string.options_source_files to FILES_PACKAGES,
        ).mapNotNull { (label, packages) ->
            container.appDirectory.firstInstalled(packages)?.let { label to it }
        }
    val context = LocalContext.current
    val photoNames by container.homeBackground.names.collectAsState()
    val photoPlace by container.familySettings.photoPlace.collectAsState()
    val photoOnLockScreen by container.familySettings.photoOnLockScreen.collectAsState()
    val readAloud by container.familySettings.readAloud.collectAsState()
    val dayPart by container.familySettings.dayPart.collectAsState()
    val tapGuard by container.familySettings.tapGuard.collectAsState()
    val checkIn by container.checkIn.state.collectAsState()
    val receiveChanges by container.changes.receive.collectAsState()
    val homeTiles by container.familySettings.homeTiles.collectAsState()
    val receivedChanges by container.changes.received.collectAsState()
    val weeklyCard by container.familySettings.weeklyCard.collectAsState()
    val watch by container.quarantineStore.watch.collectAsState()
    val pendingApps =
        watch.pending
            .sorted()
            .map { packageName ->
                packageName to (container.appDirectory.describe(packageName)?.label ?: packageName)
            }
    val viewModel = optionsViewModel(container)
    val state by viewModel.state.collectAsState()
    val classicFit by container.familySettings.classicFit.collectAsState()
    val trusted by container.safetyStore.trusted.collectAsState()
    val accessApps = remember(state.generation) { container.accessWatch.all() }
    val setupProgress by container.setupStore.progress.collectAsState()
    OptionsScreen(
        onFavorites = onFavorites,
        onMedicines = onMedicines,
        onSecretWord = onSecretWord,
        onBackup = onBackup,
        setupSkipped = setupProgress.skipped.toList(),
        onSetupStep = {
            container.setupStore.update(setupProgress.again())
            onSetup()
        },
        onSetupAgain = {
            container.setupStore.update(setupProgress.again())
            onSetup()
        },
        state = state,
        accessApps = accessApps,
        trustedApps = trusted,
        onTrustApp = container.safetyStore::setTrusted,
        onChecklist = onChecklist,
        classicFit = classicFit,
        onRefresh = viewModel::refresh,
        onPairHome = onPairHome,
        onPairHelper = onPairHelper,
        onShowCode = onShowCode,
        onMakeCode = onMakeCode,
        onCheckCode = onCheckCode,
        onRemovePairing = onRemovePairing,
        onToggleSilence = viewModel::toggleSilence,
        onReportedNumbers = viewModel::setReportedNumbers,
        onTheme = viewModel::setTheme,
        onPalette = viewModel::setPalette,
        onPhoneNotices = viewModel::setPhoneNotices,
        onTextSize = viewModel::setTextSize,
        onDeliveryStart = viewModel::setDeliveryStart,
        onSendDelivery = onSendDelivery,
        onSendChange = onSendChange,
        homeTiles = homeTiles,
        onShowTile = { id, show ->
            val factory = container.appDirectory.factoryPackages()
            val extras =
                container.quarantineStore
                    .state()
                    .approved
                    .filter { it !in factory }
                    .toSet()
            if (show) {
                container.familySettings.showHomeTile(
                    id,
                    extras,
                )
            } else {
                container.familySettings.hideHomeTile(id, extras)
            }
        },
        receiveChanges = receiveChanges,
        onReceiveChanges = container.changes::setReceive,
        receivedChanges = receivedChanges,
        onNumbers = {
            viewModel.rememberSection(OptionsViewModel.SECTION_CALLS)
            onNumbers()
        },
        onAlwaysRing = {
            viewModel.rememberSection(OptionsViewModel.SECTION_CALLS)
            onAlwaysRing()
        },
        onQuieted = {
            viewModel.rememberSection(OptionsViewModel.SECTION_CALLS)
            onQuieted()
        },
        onAllowed = {
            viewModel.rememberSection(OptionsViewModel.SECTION_APPS)
            onAllowed()
        },
        onRecommended = onRecommended,
        onHomeTiles = {
            viewModel.rememberSection(OptionsViewModel.SECTION_HOME)
            onHomeTiles()
        },
        pendingApps = pendingApps,
        onApproveApp = { packageName ->
            container.quarantineStore.approve(packageName)
            val factory = container.appDirectory.factoryPackages()
            val extras =
                container.quarantineStore
                    .state()
                    .approved
                    .filter { it !in factory }
                    .toSet()
            container.familySettings.showHomeTile(HomeTiles.appId(packageName), extras)
        },
        onRemoveApp = { packageName -> container.appDirectory.uninstall(packageName) },
        onHomeMode = viewModel::setHomeMode,
        onClassicDragLocked = viewModel::setClassicDragLocked,
        onCleanLook = viewModel::setCleanLook,
        onPageLayout = viewModel::setPageLayout,
        onFixedLayout = { layout ->
            val factory = container.appDirectory.factoryPackages()
            val extras =
                container.quarantineStore
                    .state()
                    .approved
                    .filter { it !in factory }
                    .toSet()
            viewModel.setFixedLayout(layout, extras)
        },
        photoCount = photoNames.size,
        onPickPhoto = { uri -> container.familyPhoto.add(context.contentResolver, uri) },
        onPhotos = onPhotos,
        photoPlace = photoPlace,
        onPhotoPlace = container.familySettings::setPhotoPlace,
        photoOnLockScreen = photoOnLockScreen,
        onPhotoOnLockScreen = container.familyPhoto::setOnLockScreen,
        weeklyCard = weeklyCard,
        onWeeklyCard = container.familySettings::setWeeklyCard,
        readAloud = readAloud,
        dayPart = dayPart,
        onDayPart = container.familySettings::setDayPart,
        tapGuard = tapGuard,
        onTapGuard = container.familySettings::setTapGuard,
        checkIn = checkIn,
        onCheckInHour = container.checkIn::setHour,
        onWeeklySummary = container.checkIn::setWeekly,
        onReadAloud = container.familySettings::setReadAloud,
        onCareful = {
            viewModel.rememberSection(OptionsViewModel.SECTION_APPS)
            onCareful(it)
        },
        onInstallApp = {
            viewModel.rememberSection(OptionsViewModel.SECTION_APPS)
            onInstallApp()
        },
        sources = sources,
        onUnknownSource = onUnknownSource,
        page = page,
        onOpenPage = onOpenPage,
        onChangePin = onChangePin,
        onRememberSection = viewModel::rememberSection,
        onBack = onBack,
    )
}

@Composable
private fun PairRoute(
    container: AppContainer,
    mode: PairMode,
    onLeave: () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val viewModel: PairViewModel =
        viewModel(
            key = "pair-$mode",
            factory =
                viewModelFactory {
                    initializer {
                        PairViewModel(
                            container.pairingStore,
                            mode,
                            numberRegion = { HomeRegion.numberRegion(context) },
                        )
                    }
                },
        )
    val state by viewModel.state.collectAsState()
    PairScreen(
        state = state,
        onAgree = viewModel::onAgree,
        onNumberChange = viewModel::onNumberChange,
        onNumberContinue = viewModel::onNumberContinue,
        onFinishedShowing = viewModel::onFinishedShowing,
        onEnterChange = viewModel::onEnterChange,
        onEnterContinue = viewModel::onEnterContinue,
        onNewApprovalCode = viewModel::onNewApprovalCode,
        onCheckChange = viewModel::onCheckChange,
        onCheck = viewModel::onCheck,
        onDone = onLeave,
        onBack = { if (!viewModel.onBack()) onLeave() },
    )
}

@Composable
private fun PinRoute(
    container: AppContainer,
    replacing: Boolean,
    onLeave: () -> Unit,
    onDone: () -> Unit,
) {
    val viewModel: PinViewModel =
        viewModel(
            key = if (replacing) "change-pin" else "unlock-pin",
            factory =
                viewModelFactory {
                    initializer {
                        PinViewModel(
                            container.pinStore,
                            replacing,
                            container.pinAttempts,
                            container.recoveryAttempts,
                        )
                    }
                },
        )
    val state by viewModel.state.collectAsState()
    PinScreen(
        state = state,
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
        onConfirm = viewModel::onConfirm,
        onForgot = viewModel::onForgot,
        onRecoveryAcknowledged = viewModel::onRecoveryAcknowledged,
        onDone = {
            viewModel.onDoneHandled()
            onDone()
        },
        onBack = { if (!viewModel.onBack()) onLeave() },
        onLockEnded = viewModel::onLockEnded,
    )
}
