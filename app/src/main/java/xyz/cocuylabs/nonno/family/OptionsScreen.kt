package xyz.cocuylabs.nonno.family

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.AppWarning
import xyz.cocuylabs.nonno.apps.BRAVE_PACKAGE
import xyz.cocuylabs.nonno.apps.CarefulApp
import xyz.cocuylabs.nonno.callscreening.ReportedNumbers
import xyz.cocuylabs.nonno.checkin.CheckInRules
import xyz.cocuylabs.nonno.checkin.CheckInState
import xyz.cocuylabs.nonno.home.ClassicFit
import xyz.cocuylabs.nonno.home.FixedLayout
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.home.PageColumns
import xyz.cocuylabs.nonno.home.PhoneNoticeToggles
import xyz.cocuylabs.nonno.home.PhotoPlace
import xyz.cocuylabs.nonno.home.StoredHomeTiles
import xyz.cocuylabs.nonno.phone.CallScreenWatch
import xyz.cocuylabs.nonno.phone.DialerRole
import xyz.cocuylabs.nonno.phone.XiaomiCallAccess
import xyz.cocuylabs.nonno.remote.ReceivedChange
import xyz.cocuylabs.nonno.remote.changeText
import xyz.cocuylabs.nonno.scam.SharedMessages
import xyz.cocuylabs.nonno.setup.SetupStep
import xyz.cocuylabs.nonno.setup.stepName
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.ChipState
import xyz.cocuylabs.nonno.ui.ChoiceCard
import xyz.cocuylabs.nonno.ui.ChoiceCards
import xyz.cocuylabs.nonno.ui.DangerAction
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.FeatureToggle
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.LocalNoteDetails
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.NonnoVoice
import xyz.cocuylabs.nonno.ui.OptionGroup
import xyz.cocuylabs.nonno.ui.OptionsSection
import xyz.cocuylabs.nonno.ui.ReadAloud
import xyz.cocuylabs.nonno.ui.ScreenGround
import xyz.cocuylabs.nonno.ui.StatusChip
import xyz.cocuylabs.nonno.ui.SwitchRow
import xyz.cocuylabs.nonno.ui.TapGuard
import xyz.cocuylabs.nonno.ui.ValueRow
import xyz.cocuylabs.nonno.ui.VoiceState
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.dashedBorder
import xyz.cocuylabs.nonno.ui.features.FeatureCatalog
import xyz.cocuylabs.nonno.ui.features.SettingsPage
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoPalette
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.StrokeSelected
import xyz.cocuylabs.nonno.ui.theme.TextSize
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun OptionsScreen(
    state: OptionsUiState,
    accessApps: List<AccessApp>,
    trustedApps: Set<String>,
    onTrustApp: (String, Boolean) -> Unit,
    onChecklist: () -> Unit,
    classicFit: ClassicFit?,
    onRefresh: () -> Unit,
    onPairHome: () -> Unit,
    onPairHelper: () -> Unit,
    onShowCode: () -> Unit,
    onMakeCode: () -> Unit,
    onCheckCode: () -> Unit,
    onRemovePairing: () -> Unit,
    onToggleSilence: () -> Unit,
    onReportedNumbers: (Boolean) -> Unit,
    onTheme: (ThemeChoice) -> Unit,
    onPalette: (NonnoPalette) -> Unit,
    onPhoneNotices: (PhoneNoticeToggles) -> Unit,
    setupSkipped: List<SetupStep>,
    onSetupStep: () -> Unit,
    onSetupAgain: () -> Unit,
    photoPlace: PhotoPlace,
    onPhotoPlace: (PhotoPlace) -> Unit,
    photoOnLockScreen: Boolean,
    onPhotoOnLockScreen: (Boolean) -> Boolean,
    weeklyCard: Boolean,
    readAloud: ReadAloud,
    dayPart: Boolean,
    tapGuard: TapGuard,
    checkIn: CheckInState,
    onCheckInHour: (Int) -> Unit,
    onWeeklySummary: (Boolean) -> Unit,
    onTapGuard: (TapGuard) -> Unit,
    onDayPart: (Boolean) -> Unit,
    onReadAloud: (ReadAloud) -> Unit,
    onWeeklyCard: (Boolean) -> Unit,
    onTextSize: (TextSize) -> Unit,
    onDeliveryStart: (DeliveryStart) -> Unit,
    onSendDelivery: () -> Unit,
    onSendChange: () -> Unit,
    homeTiles: StoredHomeTiles,
    onShowTile: (String, Boolean) -> Unit,
    receiveChanges: Boolean,
    onReceiveChanges: (Boolean) -> Unit,
    receivedChanges: List<ReceivedChange>,
    onNumbers: () -> Unit,
    onFavorites: () -> Unit,
    onMedicines: () -> Unit,
    onSecretWord: () -> Unit,
    onBackup: () -> Unit,
    onAlwaysRing: () -> Unit,
    onQuieted: () -> Unit,
    onAllowed: () -> Unit,
    onRecommended: () -> Unit,
    onHomeTiles: () -> Unit,
    pendingApps: List<Pair<String, String>>,
    onApproveApp: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onHomeMode: (HomeMode) -> Unit,
    onClassicDragLocked: (Boolean) -> Unit,
    onCleanLook: (Boolean) -> Unit,
    onFixedLayout: (FixedLayout) -> Unit,
    onPageLayout: (PageColumns) -> Unit,
    photoCount: Int,
    onPickPhoto: (Uri) -> Boolean,
    onPhotos: () -> Unit,
    onCareful: (CarefulApp) -> Unit,
    onInstallApp: () -> Unit,
    sources: List<Pair<Int, String>>,
    onUnknownSource: (String) -> Unit,
    page: String?,
    onOpenPage: (String) -> Unit,
    onChangePin: () -> Unit,
    onRememberSection: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, onRefresh) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) onRefresh()
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val context = LocalContext.current
    val locationOn =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    val contactsOn =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
    val snapshot = remember(state.generation, locationOn) { deviceSnapshot(context, locationOn) }
    val roleLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { onRefresh() }
    var askedPermission by remember { mutableStateOf<String?>(null) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val permission = askedPermission
            val activity = context.activity()
            val deniedForGood =
                permission != null &&
                    activity != null &&
                    !activity.shouldShowRequestPermissionRationale(permission)
            if (!granted && deniedForGood) context.openSafely(appDetails(context))
            onRefresh()
        }
    val notificationsGranted =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    val nonnoName = stringResource(R.string.options_default_nonno)
    val callsOn = snapshot.callScreeningOn
    val statusNeedsLook =
        !snapshot.notificationsOn ||
            !locationOn ||
            !contactsOn ||
            callsOn == false ||
            snapshot.homeApp != nonnoName
    val go = { section: String, action: () -> Unit ->
        {
            onRememberSection(section)
            action()
        }
    }
    var showDetails by rememberSaveable(page) { mutableStateOf(false) }
    NonnoScreen(modifier, onBack = onBack, ground = ScreenGround.PAGE) {
        CompositionLocalProvider(LocalNoteDetails provides (page == null || showDetails)) {
            ScreenTitle(stringResource(pageTitle(page)))

            val untrustedAccess = SpecialAccess.untrusted(accessApps, trustedApps)
            if (page == null &&
                (pendingApps.isNotEmpty() || !contactsOn || untrustedAccess.isNotEmpty() || setupSkipped.isNotEmpty())
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.card))
                            .background(LocalNonnoSurfaces.current.warning)
                            .padding(horizontal = Space.md, vertical = Space.xs),
                ) {
                    Text(
                        stringResource(R.string.options_review),
                        style = NonnoType.help.copy(fontWeight = FontWeight.Bold),
                    )
                    pendingApps.forEach { (_, label) ->
                        ValueRow(
                            label = stringResource(R.string.options_review_app, label),
                            value = stringResource(R.string.options_review_app_value),
                            onClick = { onOpenPage(OptionsViewModel.SECTION_APPS) },
                        )
                    }
                    untrustedAccess.forEach { app ->
                        ValueRow(
                            label = stringResource(R.string.options_review_access, app.label),
                            value = stringResource(R.string.options_review_access_value),
                            onClick = { onOpenPage(OptionsViewModel.SECTION_SAFETY) },
                        )
                    }
                    setupSkipped.forEach { step ->
                        ValueRow(
                            label = stepName(step),
                            value = stringResource(R.string.setup_review_line),
                            onClick = onSetupStep,
                        )
                    }
                    if (!contactsOn) {
                        ValueRow(
                            label = stringResource(R.string.options_review_contacts),
                            value = stringResource(R.string.options_review_contacts_value),
                            onClick = { onOpenPage(OptionsViewModel.SECTION_STATUS) },
                        )
                    }
                }
            }

            OptionGroup {
                if (page == null) {
                    HubRow(
                        OptionsViewModel.SECTION_HOME,
                        stringResource(
                            R.string.options_sum_home,
                            stringResource(homeModeName(state.homeMode)),
                            stringResource(textSizeName(state.textSize)),
                        ),
                        needsLook = false,
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_CALLS,
                        stringResource(
                            if (state.silenceRisky) R.string.options_sum_calls_on else R.string.options_sum_calls_off,
                        ),
                        needsLook = false,
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_APPS,
                        stringResource(
                            if (pendingApps.isEmpty()) R.string.options_sum_apps_ok else R.string.options_sum_apps_wait,
                        ),
                        needsLook = pendingApps.isNotEmpty(),
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_SAFETY,
                        if (untrustedAccess.isEmpty()) {
                            stringResource(R.string.options_sum_safety_ok)
                        } else {
                            pluralStringResource(
                                R.plurals.options_sum_safety_look,
                                untrustedAccess.size,
                                untrustedAccess.size,
                            )
                        },
                        needsLook = untrustedAccess.isNotEmpty(),
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_TOOLS,
                        stringResource(R.string.options_sum_tools),
                        needsLook = false,
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_FAMILY,
                        stringResource(
                            if (state.record == null) {
                                R.string.options_sum_family_off
                            } else {
                                R.string.options_sum_family_on
                            },
                        ),
                        needsLook = false,
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_STATUS,
                        stringResource(
                            if (statusNeedsLook) {
                                R.string.options_sum_status_attention
                            } else {
                                R.string.options_sum_status_ok
                            },
                        ),
                        needsLook = statusNeedsLook,
                        onOpenPage = onOpenPage,
                    )
                    HubRow(
                        OptionsViewModel.SECTION_ABOUT,
                        stringResource(
                            R.string.help_version,
                            BuildConfig.VERSION_NAME,
                            BuildConfig.DISTRIBUTION,
                        ),
                        needsLook = false,
                        onOpenPage = onOpenPage,
                    )
                }

                SettingsPage.fromSection(page)?.let { settingsPage ->
                    FeatureCatalog.on(settingsPage).forEach { feature ->
                        when (feature.id) {
                            FeatureCatalog.HOME_MODE -> {
                                FeatureToggle(feature, if (state.homeMode == HomeMode.CLASSIC) 1 else 0) {
                                    onHomeMode(if (it == 1) HomeMode.CLASSIC else HomeMode.BASIC)
                                }
                            }

                            FeatureCatalog.CLASSIC_LOCK -> {
                                FeatureToggle(
                                    feature,
                                    if (state.classicDragLocked) 1 else 0,
                                ) { onClassicDragLocked(it == 1) }
                            }

                            FeatureCatalog.CLEAN_LOOK -> {
                                // Plan 025: only the classic home has it.
                                if (state.homeMode == HomeMode.CLASSIC) {
                                    FeatureToggle(feature, if (state.cleanLook) 1 else 0) { onCleanLook(it == 1) }
                                }
                            }

                            FeatureCatalog.CLASSIC_PAGE -> {
                                Text(
                                    stringResource(R.string.classic_page_layout_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.classic_page_layout_body),
                                    short = stringResource(R.string.classic_page_layout_short),
                                    example = stringResource(R.string.example_page),
                                )
                                ColumnChoices(
                                    selected = state.pageLayout,
                                    onSelect = onPageLayout,
                                    fit = classicFit?.pageColumns,
                                )
                                if (classicFit != null) {
                                    FitNote(
                                        pluralStringResource(
                                            R.plurals.classic_fit_page,
                                            classicFit.pageColumns,
                                            classicFit.pageColumns,
                                        ),
                                    )
                                }
                            }

                            FeatureCatalog.CLASSIC_FIXED -> {
                                Text(
                                    stringResource(R.string.classic_fixed_layout_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.classic_fixed_layout_body),
                                    short = stringResource(R.string.classic_fixed_layout_short),
                                    example = stringResource(R.string.example_fixed),
                                )
                                LayoutChoices(
                                    selected = state.fixedLayout,
                                    onSelect = onFixedLayout,
                                    fit = classicFit?.dockColumns,
                                )
                                if (classicFit != null) {
                                    FitNote(
                                        pluralStringResource(
                                            R.plurals.classic_fit_dock,
                                            classicFit.dockColumns,
                                            classicFit.dockColumns,
                                        ),
                                    )
                                }
                            }

                            FeatureCatalog.HOME_TILES -> {
                                InfoNote(
                                    explanation = stringResource(R.string.tiles_body),
                                    short = stringResource(R.string.tiles_short),
                                    example = stringResource(R.string.example_tiles),
                                )
                                DisclaimerNote(stringResource(R.string.notice_home_buttons))
                                ActionRow(
                                    stringResource(R.string.tiles_open),
                                    go(OptionsViewModel.SECTION_HOME, onHomeTiles),
                                )
                            }

                            FeatureCatalog.TEXT_SIZE -> {
                                FeatureToggle(
                                    feature,
                                    state.textSize.ordinal,
                                ) { onTextSize(TextSize.entries[it]) }
                            }

                            FeatureCatalog.THEME -> {
                                FeatureToggle(feature, state.theme.ordinal) { onTheme(ThemeChoice.entries[it]) }
                            }

                            FeatureCatalog.COLOR -> {
                                FeatureToggle(
                                    feature,
                                    state.palette.ordinal,
                                ) { onPalette(NonnoPalette.entries[it]) }
                            }

                            FeatureCatalog.PHOTO -> {
                                InfoNote(
                                    explanation = stringResource(R.string.photo_body),
                                    example = stringResource(R.string.example_photo),
                                )
                                HomePhotoSection(
                                    photoCount,
                                    onPickPhoto,
                                    go(OptionsViewModel.SECTION_HOME, onPhotos),
                                )
                            }

                            FeatureCatalog.RECEIVE_CHANGES -> {
                                if (state.record?.role == PhoneRole.HELPER) {
                                    ActionRow(
                                        stringResource(R.string.change_send_title),
                                        go(OptionsViewModel.SECTION_TOOLS, onSendChange),
                                    )
                                }
                                FeatureToggle(feature, if (receiveChanges) 1 else 0) { onReceiveChanges(it == 1) }
                                if (receivedChanges.isNotEmpty()) {
                                    Text(stringResource(R.string.changes_recent), style = NonnoType.label)
                                    receivedChanges.forEach {
                                        Text(
                                            "• " + changeText(it.kind, it.value, it.name),
                                            style = NonnoType.body,
                                        )
                                    }
                                }
                            }

                            FeatureCatalog.CHECK_IN -> {
                                val index = CheckInRules.HOURS.indexOf(checkIn.hour).coerceAtLeast(0)
                                FeatureToggle(feature, index) { onCheckInHour(CheckInRules.HOURS[it]) }
                            }

                            FeatureCatalog.WEEKLY_SUMMARY -> {
                                FeatureToggle(feature, if (checkIn.weekly) 1 else 0) { onWeeklySummary(it == 1) }
                            }

                            FeatureCatalog.TAP_GUARD -> {
                                FeatureToggle(feature, tapGuard.ordinal) { onTapGuard(TapGuard.entries[it]) }
                            }

                            FeatureCatalog.DAY_PART -> {
                                FeatureToggle(feature, if (dayPart) 1 else 0) { onDayPart(it == 1) }
                            }

                            FeatureCatalog.READ_ALOUD -> {
                                val context = LocalContext.current
                                val voice by NonnoVoice.state.collectAsState()
                                FeatureToggle(feature, readAloud.ordinal) { onReadAloud(ReadAloud.entries[it]) }
                                if (readAloud != ReadAloud.OFF) {
                                    LaunchedEffect(Unit) { NonnoVoice.prepare(context) }
                                    if (voice == VoiceState.NO_VOICE) {
                                        DisclaimerNote(stringResource(R.string.read_aloud_no_voice))
                                        ActionRow(stringResource(R.string.read_aloud_voice_settings)) {
                                            context.tryOpen(NonnoVoice.settingsIntent())
                                        }
                                    }
                                }
                            }

                            FeatureCatalog.PHOTO_PLACE -> {
                                FeatureToggle(feature, photoPlace.ordinal) { onPhotoPlace(PhotoPlace.entries[it]) }
                            }

                            FeatureCatalog.PHOTO_LOCK -> {
                                var lockFailed by remember { mutableStateOf<Int?>(null) }
                                FeatureToggle(feature, if (photoOnLockScreen) 1 else 0) { value ->
                                    val wanted = value == 1
                                    lockFailed =
                                        when {
                                            wanted && photoCount == 0 -> R.string.photo_lock_needs_photo
                                            !onPhotoOnLockScreen(wanted) -> R.string.photo_lock_failed
                                            else -> null
                                        }
                                }
                                lockFailed?.let { DisclaimerNote(stringResource(it)) }
                            }

                            FeatureCatalog.SCAM_CHECK -> {
                                ShowOnHome(HomeTiles.SCAM_CHECK, homeTiles, onShowTile)
                                InfoNote(explanation = stringResource(R.string.scam_check_body))
                            }

                            FeatureCatalog.SHARED_MESSAGES -> {
                                val context = LocalContext.current
                                var on by remember { mutableStateOf(SharedMessages.isOn(context)) }
                                FeatureToggle(feature, if (on) 1 else 0) {
                                    SharedMessages.set(context, it == 1)
                                    on = SharedMessages.isOn(context)
                                }
                            }

                            FeatureCatalog.WEEKLY_CARD -> {
                                FeatureToggle(feature, if (weeklyCard) 1 else 0) { onWeeklyCard(it == 1) }
                            }

                            FeatureCatalog.SILENCE_RISKY -> {
                                FeatureToggle(feature, if (state.silenceRisky) 1 else 0) {
                                    if ((it == 1) != state.silenceRisky) onToggleSilence()
                                }
                                DisclaimerNote(stringResource(R.string.notice_calls))
                                if (state.silenceRisky && state.deliveryStart != DeliveryStart.OFF) {
                                    Text(stringResource(R.string.silence_delivery_hint), style = NonnoType.help)
                                }
                            }

                            FeatureCatalog.REPORTED_NUMBERS -> {
                                // Only a phone in the US: elsewhere the FTC's list says nothing about who calls.
                                if (ReportedNumbers.appliesTo(HomeRegion.current(LocalContext.current))) {
                                    FeatureToggle(feature, if (state.reportedNumbers) 1 else 0) {
                                        onReportedNumbers(it == 1)
                                    }
                                }
                            }

                            FeatureCatalog.BACKUP -> {
                                InfoNote(explanation = stringResource(R.string.backup_settings_body))
                                ActionRow(
                                    stringResource(R.string.backup_title),
                                    go(OptionsViewModel.SECTION_TOOLS, onBackup),
                                )
                            }

                            FeatureCatalog.MEDICINES -> {
                                InfoNote(explanation = stringResource(R.string.medicines_body))
                                ActionRow(
                                    stringResource(R.string.medicines_title),
                                    go(OptionsViewModel.SECTION_TOOLS, onMedicines),
                                )
                            }

                            FeatureCatalog.SECRET_WORD -> {
                                InfoNote(explanation = stringResource(R.string.secret_word_settings_body))
                                ActionRow(
                                    stringResource(R.string.secret_word_title),
                                    go(OptionsViewModel.SECTION_TOOLS, onSecretWord),
                                )
                            }

                            FeatureCatalog.SOS_BUTTON,
                            FeatureCatalog.STORAGE_BUTTON,
                            FeatureCatalog.TORCH_BUTTON,
                            FeatureCatalog.MAGNIFIER_BUTTON,
                            FeatureCatalog.TODAY_BUTTON,
                            FeatureCatalog.NEWS_BUTTON,
                            -> {
                                val tile =
                                    when (feature.id) {
                                        FeatureCatalog.SOS_BUTTON -> HomeTiles.SOS
                                        FeatureCatalog.STORAGE_BUTTON -> HomeTiles.STORAGE
                                        FeatureCatalog.MAGNIFIER_BUTTON -> HomeTiles.MAGNIFIER
                                        FeatureCatalog.TODAY_BUTTON -> HomeTiles.TODAY
                                        FeatureCatalog.NEWS_BUTTON -> HomeTiles.NEWS
                                        else -> HomeTiles.TORCH
                                    }
                                val shown = HomeTiles.isShown(homeTiles, tile)
                                FeatureToggle(feature, if (shown) 1 else 0) { onShowTile(tile, it == 1) }
                                if (feature.id == FeatureCatalog.NEWS_BUTTON) {
                                    // Plan 027: without Brave, the way to it, with its reason, from the list.
                                    val context = LocalContext.current
                                    val braveHere =
                                        remember {
                                            runCatching {
                                                context.packageManager.getLaunchIntentForPackage(BRAVE_PACKAGE) != null
                                            }.getOrDefault(false)
                                        }
                                    if (!braveHere) {
                                        ActionRow(
                                            stringResource(R.string.rec_news_link),
                                            go(OptionsViewModel.SECTION_TOOLS, onRecommended),
                                        )
                                    }
                                }
                            }

                            FeatureCatalog.FAVORITES -> {
                                ShowOnHome(HomeTiles.FAVORITES, homeTiles, onShowTile)
                                InfoNote(explanation = stringResource(R.string.favorites_edit_body))
                                ActionRow(
                                    stringResource(R.string.favorites_edit_title),
                                    go(OptionsViewModel.SECTION_TOOLS, onFavorites),
                                )
                            }

                            FeatureCatalog.PHONE_APP -> {
                                PhoneAppSection()
                            }

                            FeatureCatalog.SILENCED_NUMBERS -> {
                                ActionRow(
                                    stringResource(R.string.options_numbers),
                                    go(OptionsViewModel.SECTION_CALLS, onNumbers),
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.options_numbers_body),
                                    example = stringResource(R.string.example_numbers),
                                )
                            }

                            FeatureCatalog.ALWAYS_RING -> {
                                InfoNote(
                                    explanation = stringResource(R.string.ban_always),
                                    example = stringResource(R.string.example_always),
                                )
                                ActionRow(
                                    stringResource(R.string.ban_always),
                                    go(OptionsViewModel.SECTION_CALLS, onAlwaysRing),
                                )
                            }

                            FeatureCatalog.QUIET_LOG -> {
                                InfoNote(
                                    explanation = stringResource(R.string.ban_log_open),
                                    example = stringResource(R.string.example_log),
                                )
                                ActionRow(
                                    stringResource(R.string.ban_log_open),
                                    go(OptionsViewModel.SECTION_CALLS, onQuieted),
                                )
                            }

                            FeatureCatalog.DELIVERY_START -> {
                                ShowOnHome(HomeTiles.DELIVERY, homeTiles, onShowTile)
                                FeatureToggle(
                                    feature,
                                    state.deliveryStart.ordinal,
                                ) { onDeliveryStart(DeliveryStart.entries[it]) }
                                if (state.record?.role == PhoneRole.HELPER) {
                                    ActionRow(
                                        stringResource(R.string.delivery_send),
                                        go(OptionsViewModel.SECTION_TOOLS, onSendDelivery),
                                    )
                                }
                            }

                            FeatureCatalog.INSTALL_APP -> {
                                // Plan 026: the way in, first and in words. Play opens straight away: the helper
                                // already passed the PIN, so the person's warning would only be in the way.
                                WideButton(stringResource(R.string.install_app_title), onClick = onInstallApp)
                                Text(stringResource(R.string.install_app_body), style = NonnoType.help)
                            }

                            FeatureCatalog.RECOMMENDED_APPS -> {
                                ActionRow(
                                    stringResource(R.string.rec_title),
                                    go(OptionsViewModel.SECTION_APPS, onRecommended),
                                )
                                Text(stringResource(R.string.rec_settings_body), style = NonnoType.help)
                            }

                            FeatureCatalog.NEW_APPS -> {
                                if (pendingApps.isNotEmpty()) {
                                    InfoNote(
                                        explanation = stringResource(R.string.apps_settings_body),
                                        short = stringResource(R.string.apps_settings_short),
                                        example = stringResource(R.string.example_apps_new),
                                        limit = stringResource(R.string.limit_apps_new),
                                    )
                                    pendingApps.forEach { (packageName, label) ->
                                        Text(label, style = MaterialTheme.typography.titleLarge)
                                        AppWarning.of(packageName, label)?.let { warning ->
                                            DangerNote(stringResource(warning.title, label))
                                        }
                                        ActionRow(stringResource(R.string.apps_allow)) { onApproveApp(packageName) }
                                        DangerAction(
                                            stringResource(R.string.apps_remove),
                                        ) { onRemoveApp(packageName) }
                                    }
                                }
                            }

                            FeatureCatalog.ALLOWED_APPS -> {
                                ActionRow(
                                    stringResource(R.string.allowed_open),
                                    go(OptionsViewModel.SECTION_APPS, onAllowed),
                                )
                            }

                            FeatureCatalog.CAREFUL_APPS -> {
                                Text(
                                    stringResource(R.string.options_apps_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.options_apps_body),
                                    example = stringResource(R.string.example_careful),
                                    limit = stringResource(R.string.limit_careful),
                                )
                                ActionRow(
                                    stringResource(R.string.careful_play),
                                ) { onCareful(CarefulApp.PLAY_STORE) }
                                ActionRow(
                                    stringResource(R.string.careful_facebook),
                                ) { onCareful(CarefulApp.FACEBOOK) }
                                ActionRow(
                                    stringResource(R.string.careful_browser),
                                ) { onCareful(CarefulApp.BROWSER) }
                                ActionRow(stringResource(R.string.careful_files)) { onCareful(CarefulApp.FILES) }
                                ActionRow(
                                    stringResource(R.string.careful_settings),
                                ) { onCareful(CarefulApp.SETTINGS) }
                                DisclaimerNote(stringResource(R.string.notice_apps))
                            }

                            FeatureCatalog.SPECIAL_ACCESS -> {
                                SpecialAccessList(
                                    apps = accessApps,
                                    trusted = trustedApps,
                                    onTrust = onTrustApp,
                                    onChecklist = {
                                        onRememberSection(OptionsViewModel.SECTION_SAFETY)
                                        onChecklist()
                                    },
                                )
                            }

                            FeatureCatalog.UNKNOWN_SOURCES -> {
                                Text(
                                    stringResource(R.string.options_sources_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.options_sources_body),
                                    example = stringResource(R.string.example_sources),
                                )
                                sources.forEach { (label, packageName) ->
                                    val allowed = installsFrom(context, packageName)
                                    SwitchRow(
                                        title = stringResource(label),
                                        body =
                                            if (allowed == null) {
                                                stringResource(R.string.options_perm_unavailable)
                                            } else {
                                                null
                                            },
                                        checked = allowed == true,
                                        enabled = allowed != null,
                                        onCheckedChange = { onUnknownSource(packageName) },
                                    )
                                }
                            }

                            FeatureCatalog.PAIRING -> {
                                InfoNote(
                                    explanation = stringResource(R.string.pair_consent_body),
                                    example = stringResource(R.string.example_pair),
                                )
                                PairingSection(
                                    state.record,
                                    onPairHome,
                                    onPairHelper,
                                    onShowCode,
                                    onMakeCode,
                                    onCheckCode,
                                    onRemovePairing,
                                    onRememberSection,
                                )
                            }

                            FeatureCatalog.PIN -> {
                                ActionRow(stringResource(R.string.pin_change), onChangePin)
                                DisclaimerNote(stringResource(R.string.notice_pin))
                            }

                            FeatureCatalog.NOTICE_SILENT -> {
                                FeatureToggle(feature, if (state.phoneNotices.silent) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(silent = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_AIRPLANE -> {
                                FeatureToggle(feature, if (state.phoneNotices.airplane) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(airplane = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_BATTERY -> {
                                FeatureToggle(feature, if (state.phoneNotices.battery) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(battery = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_INTERNET -> {
                                FeatureToggle(feature, if (state.phoneNotices.internet) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(internet = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_PROTECTION -> {
                                FeatureToggle(feature, if (state.phoneNotices.protection) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(protection = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_STORAGE -> {
                                FeatureToggle(feature, if (state.phoneNotices.storage) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(storage = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_DANGER_APP -> {
                                FeatureToggle(feature, if (state.phoneNotices.dangerApp) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(dangerApp = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_RISKY_CALL -> {
                                FeatureToggle(feature, if (state.phoneNotices.riskyCall) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(riskyCall = it == 1))
                                }
                            }

                            FeatureCatalog.NOTICE_ACCESS -> {
                                FeatureToggle(feature, if (state.phoneNotices.access) 1 else 0) {
                                    onPhoneNotices(state.phoneNotices.copy(access = it == 1))
                                }
                            }

                            FeatureCatalog.PERMISSIONS -> {
                                Text(
                                    stringResource(R.string.options_open_settings),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                SwitchRow(
                                    title = stringResource(R.string.options_perm_notifications),
                                    checked = snapshot.notificationsOn,
                                    onCheckedChange = { wantOn ->
                                        if (wantOn && !notificationsGranted) {
                                            askedPermission = Manifest.permission.POST_NOTIFICATIONS
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            context.openSafely(notificationSettings(context))
                                        }
                                    },
                                )
                                SwitchRow(
                                    title = stringResource(R.string.options_perm_location),
                                    checked = locationOn,
                                    onCheckedChange = { wantOn ->
                                        if (wantOn) {
                                            askedPermission = Manifest.permission.ACCESS_COARSE_LOCATION
                                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        } else {
                                            context.openSafely(appDetails(context))
                                        }
                                    },
                                )
                                InfoNote(
                                    explanation = stringResource(R.string.notice_location),
                                    example = stringResource(R.string.example_location),
                                )
                                SwitchRow(
                                    title = stringResource(R.string.options_perm_contacts),
                                    checked = contactsOn,
                                    onCheckedChange = { wantOn ->
                                        if (wantOn) {
                                            askedPermission = Manifest.permission.READ_CONTACTS
                                            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                        } else {
                                            context.openSafely(appDetails(context))
                                        }
                                    },
                                )
                                SwitchRow(
                                    title = stringResource(R.string.options_perm_calls),
                                    body =
                                        if (callsOn == null) {
                                            stringResource(R.string.options_perm_unavailable)
                                        } else {
                                            null
                                        },
                                    checked = callsOn == true,
                                    enabled = callsOn != null,
                                    onCheckedChange = { openCallRole(context, roleLauncher) },
                                )
                            }

                            FeatureCatalog.DEFAULT_APPS -> {
                                Text(
                                    stringResource(R.string.options_defaults),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                SwitchRow(
                                    title = stringResource(R.string.options_switch_home),
                                    body = if (snapshot.homeApp == nonnoName) null else appName(snapshot.homeApp),
                                    checked = snapshot.homeApp == nonnoName,
                                    onCheckedChange = { openHomeRole(context, roleLauncher) },
                                )
                                ValueRow(
                                    label = stringResource(R.string.options_phone_app),
                                    value = appName(snapshot.dialerApp),
                                    onClick = {
                                        context.openSafely(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                                    },
                                )
                            }

                            FeatureCatalog.ABOUT -> {
                                ActionRow(stringResource(R.string.setup_again), onSetupAgain)
                                Text(
                                    stringResource(
                                        R.string.help_version,
                                        BuildConfig.VERSION_NAME,
                                        BuildConfig.DISTRIBUTION,
                                    ),
                                    style = NonnoType.body,
                                )
                                val privacyUrl = stringResource(R.string.privacy_policy_url)
                                val termsUrl = stringResource(R.string.terms_url)
                                ActionRow(stringResource(R.string.help_privacy)) {
                                    context.openSafely(Intent(Intent.ACTION_VIEW, privacyUrl.toUri()))
                                }
                                ActionRow(stringResource(R.string.help_terms)) {
                                    context.openSafely(Intent(Intent.ACTION_VIEW, termsUrl.toUri()))
                                }
                                Text(
                                    stringResource(R.string.legal_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                DisclaimerNote(stringResource(R.string.notice_general))
                                DisclaimerNote(stringResource(R.string.notice_calls))
                                DisclaimerNote(stringResource(R.string.notice_apps))
                                DisclaimerNote(stringResource(R.string.notice_location))
                                DisclaimerNote(stringResource(R.string.notice_delivery))
                                DisclaimerNote(stringResource(R.string.notice_pin))
                                DisclaimerNote(stringResource(R.string.notice_home_buttons))
                                Image(
                                    painterResource(R.drawable.nonno_wordmark),
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier.width(Measure.wordmark),
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
                                )
                            }
                        }
                    }
                }
                if (page != null && page != OptionsViewModel.SECTION_ABOUT) {
                    WideButton(
                        stringResource(if (showDetails) R.string.options_less else R.string.options_more),
                        { showDetails = !showDetails },
                        filled = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubRow(
    page: String,
    summary: String,
    needsLook: Boolean,
    onOpenPage: (String) -> Unit,
) {
    ValueRow(
        label = stringResource(pageTitle(page)),
        value = summary,
        onClick = { onOpenPage(page) },
        chip = if (needsLook) ChipState.MISSING else null,
    )
}

private fun pageTitle(page: String?): Int =
    when (page) {
        OptionsViewModel.SECTION_HOME -> R.string.options_group_home
        OptionsViewModel.SECTION_CALLS -> R.string.options_section_calls
        OptionsViewModel.SECTION_APPS -> R.string.options_group_apps
        OptionsViewModel.SECTION_SAFETY -> R.string.options_group_safety
        OptionsViewModel.SECTION_TOOLS -> R.string.options_group_tools
        OptionsViewModel.SECTION_FAMILY -> R.string.options_group_family
        OptionsViewModel.SECTION_STATUS -> R.string.options_group_status
        OptionsViewModel.SECTION_ABOUT -> R.string.options_group_about
        else -> R.string.options_title
    }

/**
 * Plan 003: Nonno as the phone app, off from the factory. Android asks before it changes; «Volver al teléfono del
 * sistema» is always there once it is on (rule 3).
 */
@Composable
private fun PhoneAppSection() {
    val context = LocalContext.current
    var held by remember { mutableStateOf(DialerRole.held(context)) }
    var xiaomiMissing by remember { mutableStateOf(XiaomiCallAccess.missing(context)) }
    var screenBlocked by remember { mutableStateOf(CallScreenWatch.blocked(context)) }
    var failed by remember { mutableStateOf(false) }
    val ask =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            held = DialerRole.held(context)
            failed = !held
            DialerRole.sync(context)
        }
    RefreshOnResume {
        held = DialerRole.held(context)
        xiaomiMissing = XiaomiCallAccess.missing(context)
        screenBlocked = CallScreenWatch.blocked(context)
        DialerRole.sync(context)
    }
    Text(stringResource(R.string.phone_app_title), style = NonnoType.label)
    InfoNote(explanation = stringResource(R.string.phone_app_body))
    if (held) {
        Text(stringResource(R.string.phone_app_on), style = NonnoType.body)
        if (xiaomiMissing) {
            InfoNote(
                title = stringResource(R.string.phone_app_xiaomi_title),
                explanation = stringResource(R.string.phone_app_xiaomi_body),
            )
            WideButton(stringResource(R.string.phone_app_xiaomi_open), { XiaomiCallAccess.open(context) })
        } else if (screenBlocked) {
            // Any phone: the last call rang without Nonno's screen. Its brand may want a permission of its own.
            InfoNote(
                title = stringResource(R.string.phone_app_blocked_title),
                explanation = stringResource(R.string.phone_app_blocked_body),
            )
            WideButton(
                stringResource(R.string.phone_app_blocked_open),
                {
                    if (XiaomiCallAccess.isXiaomi()) {
                        XiaomiCallAccess.open(context)
                    } else {
                        context.openSafely(appDetails(context))
                    }
                },
            )
        }
        WideButton(
            stringResource(R.string.phone_app_back),
            { context.openSafely(DialerRole.systemSettings()) },
            filled = false,
        )
        Text(stringResource(R.string.phone_app_back_body), style = NonnoType.help)
    } else {
        WideButton(
            stringResource(R.string.phone_app_use),
            {
                failed = false
                val intent = DialerRole.request(context)
                if (intent == null) {
                    failed = true
                } else {
                    ask.launch(intent)
                }
            },
        )
        if (failed) DisclaimerNote(stringResource(R.string.phone_app_failed))
    }
}

/** No photo yet: one button picks the first. With photos, a row opens the list (plan 021, the carousel). */
@Composable
private fun HomePhotoSection(
    photoCount: Int,
    onPickPhoto: (Uri) -> Boolean,
    onPhotos: () -> Unit,
) {
    var failed by remember { mutableStateOf(false) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) failed = !onPickPhoto(uri)
        }
    if (photoCount == 0) {
        WideButton(
            stringResource(R.string.photo_choose),
            { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            filled = false,
        )
    } else {
        ValueRow(
            label = stringResource(R.string.photos_title),
            value = pluralStringResource(R.plurals.photos_count, photoCount, photoCount),
            onClick = onPhotos,
        )
    }
    if (failed) {
        Text(
            stringResource(R.string.photo_failed),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun PairingSection(
    record: PairingRecord?,
    onPairHome: () -> Unit,
    onPairHelper: () -> Unit,
    onShowCode: () -> Unit,
    onMakeCode: () -> Unit,
    onCheckCode: () -> Unit,
    onRemovePairing: () -> Unit,
    onRememberSection: (String) -> Unit,
) {
    val leave = { action: () -> Unit ->
        {
            onRememberSection(OptionsViewModel.SECTION_FAMILY)
            action()
        }
    }
    when (record?.role) {
        null -> {
            WideButton(stringResource(R.string.options_pair), leave(onPairHome))
            WideButton(stringResource(R.string.options_helper), leave(onPairHelper), filled = false)
        }

        PhoneRole.HOME -> {
            Text(
                stringResource(R.string.options_paired_home, record.helperE164?.let(HelperNumbers::display).orEmpty()),
                style = MaterialTheme.typography.bodyLarge,
            )
            WideButton(stringResource(R.string.options_show_code), leave(onShowCode))
            WideButton(stringResource(R.string.options_check_code), leave(onCheckCode), filled = false)
            DangerAction(stringResource(R.string.options_remove), leave(onRemovePairing))
        }

        PhoneRole.HELPER -> {
            Text(stringResource(R.string.options_paired_helper), style = MaterialTheme.typography.bodyLarge)
            WideButton(stringResource(R.string.options_make_code), leave(onMakeCode))
            DangerAction(stringResource(R.string.options_remove), leave(onRemovePairing))
        }
    }
}

@Composable
internal fun RemovePairScreen(
    onBack: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { DangerAction(stringResource(R.string.options_remove_confirm), onRemove) },
    ) {
        ScreenTitle(stringResource(R.string.options_remove_title))
        Text(stringResource(R.string.options_remove_body), style = NonnoType.body)
        DisclaimerNote(stringResource(R.string.options_remove_lost))
    }
}

@Composable
internal fun SilenceListScreen(
    bans: List<NumberBan>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefreshOnResume(onRefresh)
    val now = System.currentTimeMillis()
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.options_numbers))
        Text(stringResource(R.string.options_numbers_body), style = NonnoType.help)
        bans.forEach { ban ->
            Text(HelperNumbers.display(ban.e164), style = NonnoType.label.copy(fontFeatureSettings = "tnum"))
            StatusChip(
                ChipState.NEUTRAL,
                label =
                    stringResource(
                        if (ban.action ==
                            BanAction.REJECT
                        ) {
                            R.string.ban_state_rejected
                        } else {
                            R.string.ban_state_silenced
                        },
                    ),
            )
            if (ban.note.isNotEmpty()) Text(ban.note, style = NonnoType.body)
            Text(
                listOfNotNull(
                    banSince(ban.bannedAtMillis),
                    banUntil(ban, now),
                    stringResource(R.string.ban_count, ban.silencedCount),
                    ban.lastCallMillis.takeIf { it > 0L }?.let {
                        stringResource(
                            R.string.ban_last_call,
                            formatDay(it),
                        )
                    },
                ).joinToString(" · "),
                style = NonnoType.help,
            )
            WideButton(stringResource(R.string.ban_accept_again), { onRemove(ban.e164) }, filled = false)
        }
        WideButton(stringResource(R.string.options_numbers_add), onAdd)
    }
}

@Composable
internal fun SilenceAddScreen(
    title: String,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val region = remember { HomeRegion.numberRegion(context) }
    var raw by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.pin_confirm), onClick = {
                val e164 = HelperNumbers.toE164(raw, region)
                if (e164 == null) invalid = true else onSave(e164)
            })
        },
    ) {
        ScreenTitle(title)
        Text(stringResource(R.string.pair_number_hint), style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(
            value = raw,
            onValueChange = {
                raw = it
                invalid = false
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.bodyLarge,
            isError = invalid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
        )
        if (invalid) {
            Text(
                stringResource(R.string.pair_number_invalid),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
internal fun SilenceConfirmScreen(
    e164: String,
    onAllowList: Boolean,
    helperE164: String?,
    onBack: () -> Unit,
    onSave: (BanSpan, BanAction, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var contactsGranted by remember { mutableStateOf(context.hasContacts()) }
    val contactsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            contactsGranted = granted || context.hasContacts()
            val activity = context.activity()
            val deniedForGood =
                activity != null &&
                    !activity.shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)
            if (!granted && deniedForGood) {
                context.openSafely(appDetails(context))
            }
        }
    RefreshOnResume { contactsGranted = context.hasContacts() }
    val emergency = remember(e164) { HelperNumbers.isEmergency(e164, HomeRegion.numberRegion(context)) }
    val match =
        if (emergency || !contactsGranted) {
            null
        } else {
            ContactBook.lookup(context, e164)
        }
    var span by remember { mutableStateOf(BanSpan.MONTH) }
    var action by remember { mutableStateOf(BanAction.SILENCE) }
    var note by remember { mutableStateOf("") }
    val helper = helperE164 != null && HelperNumbers.sameDigits(helperE164, e164)
    val numberStyle = NonnoType.title.copy(fontFeatureSettings = "tnum")
    when {
        emergency || helper -> {
            NonnoScreen(modifier, onBack = onBack) {
                ScreenTitle(stringResource(R.string.ban_confirm_title))
                Text(HelperNumbers.display(e164), style = numberStyle)
                Text(
                    stringResource(if (helper) R.string.ban_helper else R.string.ban_emergency),
                    style = NonnoType.body,
                )
            }
        }

        !contactsGranted || match is ContactMatch.Unknown -> {
            NonnoForm(
                modifier = modifier,
                onBack = onBack,
                bottom = {
                    if (!contactsGranted) {
                        WideButton(stringResource(R.string.ban_allow_contacts), {
                            contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                        })
                    }
                },
            ) {
                ScreenTitle(stringResource(R.string.ban_confirm_title))
                Text(HelperNumbers.display(e164), style = numberStyle)
                Text(stringResource(R.string.ban_need_contacts), style = NonnoType.body)
            }
        }

        else -> {
            val reject = action == BanAction.REJECT
            val day = formatDay(BanList.untilMillis(System.currentTimeMillis(), span))
            val until =
                when {
                    reject && span == BanSpan.FOREVER -> stringResource(R.string.ban_summary_reject_forever)
                    reject -> stringResource(R.string.ban_summary_reject, day)
                    span == BanSpan.FOREVER -> stringResource(R.string.ban_summary_forever)
                    else -> stringResource(R.string.ban_summary, day)
                }
            NonnoForm(
                modifier = modifier,
                onBack = onBack,
                bottom = { WideButton(stringResource(R.string.ban_save), { onSave(span, action, note) }) },
            ) {
                ScreenTitle(stringResource(R.string.ban_confirm_title))
                Text(HelperNumbers.display(e164), style = numberStyle)
                if (match is ContactMatch.Named) {
                    DisclaimerNote(stringResource(R.string.ban_in_contacts, match.name))
                }
                if (onAllowList) {
                    Text(stringResource(R.string.ban_leaves_allow), style = NonnoType.body)
                }
                ChoiceCards(
                    listOf(
                        ChoiceCard(
                            stringResource(R.string.ban_action_silence),
                            !reject,
                            { action = BanAction.SILENCE },
                        ),
                        ChoiceCard(stringResource(R.string.ban_action_reject), reject, { action = BanAction.REJECT }),
                    ),
                    columns = 2,
                )
                if (reject) DisclaimerNote(stringResource(R.string.ban_reject_risk))
                ChoiceCards(
                    listOf(
                        ChoiceCard(
                            stringResource(R.string.ban_days_7),
                            span == BanSpan.WEEK,
                            { span = BanSpan.WEEK },
                        ),
                        ChoiceCard(
                            stringResource(R.string.ban_days_30),
                            span == BanSpan.MONTH,
                            { span = BanSpan.MONTH },
                        ),
                        ChoiceCard(
                            stringResource(R.string.ban_days_90),
                            span == BanSpan.QUARTER,
                            { span = BanSpan.QUARTER },
                        ),
                        ChoiceCard(
                            stringResource(R.string.ban_forever),
                            span == BanSpan.FOREVER,
                            { span = BanSpan.FOREVER },
                        ),
                    ),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(BanList.NOTE_MAX) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text(stringResource(R.string.ban_note_label), style = NonnoType.help) },
                )
                Text(until, style = NonnoType.body.copy(fontWeight = FontWeight.Bold))
                Text(
                    stringResource(R.string.ban_still),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun AlwaysRingScreen(
    numbers: List<String>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefreshOnResume(onRefresh)
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.whitelist_title))
        Text(stringResource(R.string.whitelist_body), style = MaterialTheme.typography.bodyLarge)
        numbers.forEach { number ->
            Text(HelperNumbers.display(number), style = MaterialTheme.typography.titleLarge)
            WideButton(stringResource(R.string.ban_remove), { onRemove(number) }, filled = false)
        }
        WideButton(stringResource(R.string.options_numbers_add), onAdd)
    }
}

@Composable
internal fun QuietLogScreen(
    calls: List<SilencedCall>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefreshOnResume(onRefresh)
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.log_title))
        Text(stringResource(R.string.log_body), style = MaterialTheme.typography.bodyLarge)
        calls.forEach { call ->
            Text(HelperNumbers.display(call.e164), style = NonnoType.label.copy(fontFeatureSettings = "tnum"))
            Text(formatDay(call.atMillis), style = NonnoType.help)
            if (call.action ==
                BanAction.REJECT
            ) {
                StatusChip(ChipState.NEUTRAL, label = stringResource(R.string.log_rejected))
            }
            levelLabel(call.level)?.let { label ->
                StatusChip(ChipState.NEUTRAL, label = stringResource(label))
            }
        }
    }
}

@Composable
private fun RefreshOnResume(onRefresh: () -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, onRefresh) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) onRefresh()
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun banSince(bannedAtMillis: Long): String =
    if (bannedAtMillis <= 0L) {
        stringResource(R.string.ban_since_unknown)
    } else {
        stringResource(R.string.ban_since, formatDay(bannedAtMillis))
    }

@Composable
private fun banUntil(
    ban: NumberBan,
    now: Long,
): String =
    when {
        ban.untilMillis == 0L -> stringResource(R.string.ban_forever_label)
        now < ban.untilMillis -> stringResource(R.string.ban_until, formatDay(ban.untilMillis))
        else -> stringResource(R.string.ban_ended)
    }

private fun formatDay(millis: Long): String =
    DateTimeFormatter
        .ofLocalizedDate(FormatStyle.MEDIUM)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

private fun levelLabel(level: String): Int? =
    when (level) {
        "YELLOW" -> R.string.ban_level_yellow
        "ORANGE" -> R.string.ban_level_orange
        "RED" -> R.string.ban_level_red
        else -> null
    }

private fun Context.hasContacts(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

private tailrec fun Context.activity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.activity()
        else -> null
    }

@Composable
private fun OptionSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    detail: String? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = Space.sm)) {
            Text(label, style = MaterialTheme.typography.titleLarge)
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.heightIn(min = MinTouchTarget).widthIn(min = MinTouchTarget),
        )
    }
}

@Composable
private fun OptionValue(
    label: String,
    value: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(top = Space.xs),
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun StatusLine(value: String) {
    Text(stringResource(R.string.options_now, value), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun appName(label: String): String = label.ifBlank { stringResource(R.string.options_default_unknown) }

private fun themeName(choice: ThemeChoice): Int =
    when (choice) {
        ThemeChoice.SYSTEM -> R.string.options_theme_name_system
        ThemeChoice.LIGHT -> R.string.options_theme_name_light
        ThemeChoice.DARK -> R.string.options_theme_name_dark
    }

private fun textSizeName(size: TextSize): Int =
    when (size) {
        TextSize.NORMAL -> R.string.text_size_normal
        TextSize.LARGE -> R.string.text_size_large
        TextSize.LARGER -> R.string.text_size_larger
        TextSize.LARGEST -> R.string.text_size_largest
    }

/** Column count for a classic screen. Rows are however many fit. */
@Composable
private fun ColumnChoices(
    selected: PageColumns,
    onSelect: (PageColumns) -> Unit,
    fit: Int?,
) {
    ChoiceCards(
        PageColumns.entries.map { columns ->
            val fits = fit == null || columns.count <= fit
            ChoiceCard(
                label = pluralStringResource(R.plurals.classic_page_columns, columns.count, columns.count),
                selected = selected == columns,
                onClick = { onSelect(columns) },
                hint = if (fits) null else pluralStringResource(R.plurals.classic_fit_hint, fit, fit),
                drawing = { ColumnPreview(columns.count, fit, selected == columns) },
                // A saved choice that no longer fits stays visible, so the helper sees what is set.
                enabled = fits || selected == columns,
            )
        },
    )
}

@Composable
private fun ColumnPreview(
    count: Int,
    fit: Int?,
    selected: Boolean,
) {
    Row(
        modifier = Modifier.height(MinTouchTarget).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(Space.xs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewRow(count = count, fit = fit, selected = selected)
    }
}

/**
 * The cells the home really draws are solid or outlined. Cells the chosen count asks for
 * but that do not fit with this text size are dashed, so the picture matches the phone.
 */
@Composable
private fun PreviewRow(
    count: Int,
    fit: Int?,
    selected: Boolean,
) {
    val mark = MaterialTheme.colorScheme.onSurface
    val shown = if (fit == null) count else minOf(count, fit)
    val shape = RoundedCornerShape(Radius.label)
    repeat(count) { index ->
        val cell = Modifier.size(PREVIEW_CELL).clip(shape)
        Box(
            when {
                index >= shown -> cell.dashedBorder(Stroke, mark, Radius.label)
                selected -> cell.background(mark)
                else -> cell.border(width = Stroke, color = mark, shape = shape)
            },
        )
    }
}

/** One or two fixed rows. Each row holds up to four, as many as fit. */
@Composable
private fun LayoutChoices(
    selected: FixedLayout,
    onSelect: (FixedLayout) -> Unit,
    fit: Int?,
) {
    ChoiceCards(
        FixedLayout.entries.map { layout ->
            ChoiceCard(
                label = stringResource(fixedLayoutName(layout)),
                selected = selected == layout,
                onClick = { onSelect(layout) },
                hint = stringResource(R.string.classic_fixed_hint),
                drawing = { LayoutPreview(layout, fit, selected == layout) },
            )
        },
    )
}

@Composable
private fun LayoutPreview(
    layout: FixedLayout,
    fit: Int?,
    selected: Boolean,
) {
    Column(
        modifier =
            Modifier
                .height(MinTouchTarget)
                .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(Space.xs, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(layout.rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                PreviewRow(count = layout.columns, fit = fit, selected = selected)
            }
        }
    }
}

/** What the home measured on this phone, in plain words, under the choices. */
@Composable
private fun FitNote(text: String) {
    Text(text, style = NonnoType.help, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private val PREVIEW_CELL = Measure.previewCell

private fun fixedLayoutName(layout: FixedLayout): Int =
    when (layout) {
        FixedLayout.LINE_4 -> R.string.classic_fixed_line_4
        FixedLayout.GRID_4 -> R.string.classic_fixed_grid_4
    }

private fun homeModeName(mode: HomeMode): Int =
    when (mode) {
        HomeMode.BASIC -> R.string.home_mode_basic
        HomeMode.CLASSIC -> R.string.home_mode_classic
    }

private fun deliveryName(start: DeliveryStart): Int =
    when (start) {
        DeliveryStart.HOME -> R.string.delivery_options_home
        DeliveryStart.PIN -> R.string.delivery_options_pin
        DeliveryStart.OFF -> R.string.delivery_options_off
    }

private fun notificationSettings(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

private fun appDetails(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

private fun Context.openSafely(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // This device has no screen for that setting.
    }
}

internal fun openCallRole(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || callScreeningHeld(context) != false) {
        context.openSafely(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        return
    }
    val roles = context.getSystemService(RoleManager::class.java) ?: return
    if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) return
    launcher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
}

internal fun openHomeRole(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        context.openSafely(Intent(Settings.ACTION_HOME_SETTINGS))
        return
    }
    val roles = context.getSystemService(RoleManager::class.java)
    if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME) && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
        launcher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
    } else {
        context.openSafely(Intent(Settings.ACTION_HOME_SETTINGS))
    }
}

/** «Mostrar en el inicio» for a tool with a home button: the same show and hide as «Botones del inicio». */
@Composable
private fun ShowOnHome(
    tileId: String,
    homeTiles: StoredHomeTiles,
    onShowTile: (String, Boolean) -> Unit,
) {
    SwitchRow(
        title = stringResource(R.string.tools_show_on_home),
        checked = HomeTiles.isShown(homeTiles, tileId),
        onCheckedChange = { onShowTile(tileId, it) },
    )
}
