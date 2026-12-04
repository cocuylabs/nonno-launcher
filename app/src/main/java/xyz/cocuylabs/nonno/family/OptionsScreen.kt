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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.CarefulApp
import xyz.cocuylabs.nonno.home.FixedLayout
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.TextSize
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun OptionsScreen(
    state: OptionsUiState,
    onRefresh: () -> Unit,
    onPairHome: () -> Unit,
    onPairHelper: () -> Unit,
    onShowCode: () -> Unit,
    onMakeCode: () -> Unit,
    onCheckCode: () -> Unit,
    onRemovePairing: () -> Unit,
    onToggleSilence: () -> Unit,
    onTheme: (ThemeChoice) -> Unit,
    onTextSize: (TextSize) -> Unit,
    onDeliveryStart: (DeliveryStart) -> Unit,
    onSendDelivery: () -> Unit,
    onNumbers: () -> Unit,
    onAlwaysRing: () -> Unit,
    onQuieted: () -> Unit,
    onAllowed: () -> Unit,
    onHomeTiles: () -> Unit,
    pendingApps: List<Pair<String, String>>,
    onApproveApp: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onHomeMode: (HomeMode) -> Unit,
    onClassicDragLocked: (Boolean) -> Unit,
    onFixedLayout: (FixedLayout) -> Unit,
    onPageLayout: (FixedLayout) -> Unit,
    hasPhoto: Boolean,
    onPickPhoto: (Uri) -> Boolean,
    onRemovePhoto: () -> Unit,
    onCareful: (CarefulApp) -> Unit,
    sources: List<Pair<Int, String>>,
    onUnknownSource: (String) -> Unit,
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
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.options_title))

        SectionTitle(stringResource(R.string.options_section_home))
        Text(stringResource(R.string.home_mode_body), style = MaterialTheme.typography.bodyLarge)
        StatusLine(stringResource(homeModeName(state.homeMode)))
        WideButton(
            stringResource(R.string.home_mode_basic),
            { onHomeMode(HomeMode.BASIC) },
            filled = state.homeMode == HomeMode.BASIC,
        )
        WideButton(
            stringResource(R.string.home_mode_classic),
            { onHomeMode(HomeMode.CLASSIC) },
            filled = state.homeMode == HomeMode.CLASSIC,
        )
        OptionSwitch(
            label = stringResource(R.string.classic_lock_title),
            checked = state.classicDragLocked,
            onCheckedChange = onClassicDragLocked,
            detail = stringResource(R.string.classic_lock_body),
        )
        Text(stringResource(R.string.classic_page_layout_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.classic_page_layout_body), style = MaterialTheme.typography.bodyLarge)
        LayoutChoices(selected = state.pageLayout, onSelect = onPageLayout)
        Text(stringResource(R.string.classic_fixed_layout_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.classic_fixed_layout_body), style = MaterialTheme.typography.bodyLarge)
        LayoutChoices(selected = state.fixedLayout, onSelect = onFixedLayout)
        WideButton(stringResource(R.string.tiles_open), onHomeTiles, filled = false)
        if (pendingApps.isNotEmpty()) {
            SectionTitle(stringResource(R.string.apps_list_title))
            Text(stringResource(R.string.apps_settings_body), style = MaterialTheme.typography.bodyLarge)
            pendingApps.forEach { (packageName, label) ->
                Text(label, style = MaterialTheme.typography.titleLarge)
                WideButton(stringResource(R.string.apps_allow), { onApproveApp(packageName) })
                WideButton(
                    stringResource(R.string.apps_remove),
                    { onRemoveApp(packageName) },
                    filled = false,
                    danger = true,
                )
            }
        }
        WideButton(stringResource(R.string.allowed_open), onAllowed, filled = false)
        HomePhotoSection(hasPhoto, onPickPhoto, onRemovePhoto)
        Text(stringResource(R.string.text_size_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.text_size_body), style = MaterialTheme.typography.bodyLarge)
        TextSize.entries.forEach { size ->
            WideButton(
                stringResource(textSizeName(size)),
                { onTextSize(size) },
                filled = state.textSize == size,
            )
        }
        Text(stringResource(R.string.options_theme), style = MaterialTheme.typography.titleLarge)
        StatusLine(stringResource(themeName(state.theme)))
        WideButton(
            stringResource(R.string.options_theme_system),
            { onTheme(ThemeChoice.SYSTEM) },
            filled = state.theme == ThemeChoice.SYSTEM,
        )
        WideButton(
            stringResource(R.string.options_theme_light),
            { onTheme(ThemeChoice.LIGHT) },
            filled = state.theme == ThemeChoice.LIGHT,
        )
        WideButton(
            stringResource(R.string.options_theme_dark),
            { onTheme(ThemeChoice.DARK) },
            filled = state.theme == ThemeChoice.DARK,
        )

        SectionTitle(stringResource(R.string.options_section_calls))
        OptionSwitch(
            label = stringResource(R.string.options_silence),
            checked = state.silenceRisky,
            onCheckedChange = { onToggleSilence() },
        )
        Text(stringResource(R.string.options_silence_warning), style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.options_numbers), onNumbers, filled = false)
        WideButton(stringResource(R.string.ban_always), onAlwaysRing, filled = false)
        WideButton(stringResource(R.string.ban_log_open), onQuieted, filled = false)

        SectionTitle(stringResource(R.string.delivery_options_title))
        Text(stringResource(R.string.delivery_options_body), style = MaterialTheme.typography.bodyLarge)
        StatusLine(stringResource(deliveryName(state.deliveryStart)))
        WideButton(
            stringResource(R.string.delivery_options_home),
            { onDeliveryStart(DeliveryStart.HOME) },
            filled = state.deliveryStart == DeliveryStart.HOME,
        )
        WideButton(
            stringResource(R.string.delivery_options_pin),
            { onDeliveryStart(DeliveryStart.PIN) },
            filled = state.deliveryStart == DeliveryStart.PIN,
        )
        WideButton(
            stringResource(R.string.delivery_options_off),
            { onDeliveryStart(DeliveryStart.OFF) },
            filled = state.deliveryStart == DeliveryStart.OFF,
        )
        if (state.record?.role == PhoneRole.HELPER) {
            WideButton(stringResource(R.string.delivery_send), onSendDelivery, filled = false)
        }

        SectionTitle(stringResource(R.string.options_section_family))
        PairingSection(state.record, onPairHome, onPairHelper, onShowCode, onMakeCode, onCheckCode, onRemovePairing)

        SectionTitle(stringResource(R.string.options_apps_title))
        Text(
            stringResource(R.string.options_apps_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WideButton(stringResource(R.string.careful_play), { onCareful(CarefulApp.PLAY_STORE) }, filled = false)
        WideButton(stringResource(R.string.careful_facebook), { onCareful(CarefulApp.FACEBOOK) }, filled = false)
        WideButton(stringResource(R.string.careful_browser), { onCareful(CarefulApp.BROWSER) }, filled = false)
        WideButton(stringResource(R.string.careful_files), { onCareful(CarefulApp.FILES) }, filled = false)
        WideButton(stringResource(R.string.careful_settings), { onCareful(CarefulApp.SETTINGS) }, filled = false)

        SectionTitle(stringResource(R.string.options_sources_title))
        Text(
            stringResource(R.string.options_sources_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        sources.forEach { (label, packageName) ->
            val allowed = installsFrom(context, packageName)
            OptionSwitch(
                label = stringResource(label),
                checked = allowed == true,
                enabled = allowed != null,
                detail = if (allowed == null) stringResource(R.string.options_perm_unavailable) else null,
                onCheckedChange = { onUnknownSource(packageName) },
            )
        }

        SectionTitle(stringResource(R.string.options_permissions))
        Text(
            stringResource(R.string.options_open_settings),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OptionSwitch(
            label = stringResource(R.string.options_perm_notifications),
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
        OptionSwitch(
            label = stringResource(R.string.options_perm_location),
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
        OptionSwitch(
            label = stringResource(R.string.options_perm_contacts),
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
        val callsOn = snapshot.callScreeningOn
        OptionSwitch(
            label = stringResource(R.string.options_perm_calls),
            checked = callsOn == true,
            enabled = callsOn != null,
            detail = if (callsOn == null) stringResource(R.string.options_perm_unavailable) else null,
            onCheckedChange = { openCallRole(context, roleLauncher) },
        )

        SectionTitle(stringResource(R.string.options_defaults))
        OptionSwitch(
            label = stringResource(R.string.options_switch_home),
            checked = snapshot.homeApp == nonnoName,
            detail = if (snapshot.homeApp == nonnoName) null else appName(snapshot.homeApp),
            onCheckedChange = { openHomeRole(context, roleLauncher) },
        )
        OptionValue(
            label = stringResource(R.string.options_phone_app),
            value = appName(snapshot.dialerApp),
            onClick = { context.openSafely(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) },
        )
    }
}

@Composable
private fun HomePhotoSection(
    hasPhoto: Boolean,
    onPickPhoto: (Uri) -> Boolean,
    onRemovePhoto: () -> Unit,
) {
    var failed by remember { mutableStateOf(false) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) failed = !onPickPhoto(uri)
        }
    Text(stringResource(R.string.photo_body), style = MaterialTheme.typography.bodyLarge)
    OptionSwitch(
        label = stringResource(R.string.photo_title),
        checked = hasPhoto,
        onCheckedChange = { turnOn ->
            if (turnOn) {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else {
                failed = false
                onRemovePhoto()
            }
        },
    )
    if (hasPhoto) {
        WideButton(
            stringResource(R.string.photo_choose),
            {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            filled = false,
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
) {
    when (record?.role) {
        null -> {
            WideButton(stringResource(R.string.options_pair), onPairHome)
            WideButton(stringResource(R.string.options_helper), onPairHelper, filled = false)
        }

        PhoneRole.HOME -> {
            Text(
                stringResource(R.string.options_paired_home, record.helperE164.orEmpty()),
                style = MaterialTheme.typography.bodyLarge,
            )
            WideButton(stringResource(R.string.options_show_code), onShowCode)
            WideButton(stringResource(R.string.options_check_code), onCheckCode, filled = false)
            WideButton(stringResource(R.string.options_remove), onRemovePairing, filled = false)
        }

        PhoneRole.HELPER -> {
            Text(stringResource(R.string.options_paired_helper), style = MaterialTheme.typography.bodyLarge)
            WideButton(stringResource(R.string.options_make_code), onMakeCode)
            WideButton(stringResource(R.string.options_remove), onRemovePairing, filled = false)
        }
    }
}

@Composable
internal fun RemovePairScreen(
    onBack: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.options_remove_title))
        Text(stringResource(R.string.options_remove_body), style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.options_remove_confirm), onRemove, danger = true)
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
        Text(stringResource(R.string.options_numbers_body), style = MaterialTheme.typography.bodyLarge)
        if (bans.isEmpty()) {
            Text(stringResource(R.string.options_numbers_empty), style = MaterialTheme.typography.bodyLarge)
        }
        bans.forEach { ban ->
            Text(ban.e164, style = MaterialTheme.typography.titleLarge)
            Text(banSince(ban.bannedAtMillis), style = MaterialTheme.typography.bodyLarge)
            Text(banUntil(ban, now), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.ban_count, ban.silencedCount), style = MaterialTheme.typography.bodyLarge)
            WideButton(stringResource(R.string.ban_remove), { onRemove(ban.e164) }, filled = false)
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
    var raw by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.pin_confirm), onClick = {
                val e164 = HelperNumbers.toE164(raw)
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
    onBack: () -> Unit,
    onSave: (BanSpan) -> Unit,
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
    val emergency = remember(e164) { HelperNumbers.isEmergency(e164) }
    val match =
        if (emergency || !contactsGranted) {
            null
        } else {
            ContactBook.lookup(context, e164)
        }
    var span by remember { mutableStateOf(BanSpan.MONTH) }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.ban_confirm_title))
        Text(e164, style = MaterialTheme.typography.headlineMedium)
        when {
            emergency -> {
                Text(stringResource(R.string.ban_emergency), style = MaterialTheme.typography.bodyLarge)
            }

            match is ContactMatch.Named -> {
                Text(stringResource(R.string.ban_contact, match.name), style = MaterialTheme.typography.bodyLarge)
            }

            !contactsGranted || match is ContactMatch.Unknown -> {
                Text(stringResource(R.string.ban_need_contacts), style = MaterialTheme.typography.bodyLarge)
                if (!contactsGranted) {
                    WideButton(stringResource(R.string.ban_allow_contacts), {
                        contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                    })
                }
            }

            else -> {
                if (onAllowList) {
                    Text(stringResource(R.string.ban_leaves_allow), style = MaterialTheme.typography.bodyLarge)
                }
                WideButton(
                    stringResource(R.string.ban_days_7),
                    { span = BanSpan.WEEK },
                    filled = span == BanSpan.WEEK,
                )
                WideButton(
                    stringResource(R.string.ban_days_30),
                    { span = BanSpan.MONTH },
                    filled = span == BanSpan.MONTH,
                )
                WideButton(
                    stringResource(R.string.ban_days_90),
                    { span = BanSpan.QUARTER },
                    filled = span == BanSpan.QUARTER,
                )
                WideButton(
                    stringResource(R.string.ban_forever),
                    { span = BanSpan.FOREVER },
                    filled = span == BanSpan.FOREVER,
                )
                WideButton(stringResource(R.string.ban_save), { onSave(span) })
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
        if (numbers.isEmpty()) {
            Text(stringResource(R.string.options_numbers_empty), style = MaterialTheme.typography.bodyLarge)
        }
        numbers.forEach { number ->
            Text(number, style = MaterialTheme.typography.titleLarge)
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
        if (calls.isEmpty()) {
            Text(stringResource(R.string.log_empty), style = MaterialTheme.typography.bodyLarge)
        }
        calls.forEach { call ->
            Text(call.e164, style = MaterialTheme.typography.titleLarge)
            Text(formatDay(call.atMillis), style = MaterialTheme.typography.bodyLarge)
            levelLabel(call.level)?.let { label ->
                Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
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
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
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
        modifier = Modifier.padding(top = 8.dp),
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

/** Four pictures of the grid. The name stays under each picture. */
@Composable
private fun LayoutChoices(
    selected: FixedLayout,
    onSelect: (FixedLayout) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FixedLayout.entries.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { layout ->
                    LayoutChoice(
                        layout = layout,
                        selected = selected == layout,
                        onClick = { onSelect(layout) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LayoutChoice(
    layout: FixedLayout,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(
        modifier =
            modifier
                .heightIn(min = MinTouchTarget)
                .clip(shape)
                .border(width = if (selected) 4.dp else 2.dp, color = borderColor, shape = shape)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LayoutPreview(layout = layout, selected = selected)
        Text(
            stringResource(fixedLayoutName(layout)),
            style = MaterialTheme.typography.bodyLarge.copy(hyphens = Hyphens.None),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LayoutPreview(
    layout: FixedLayout,
    selected: Boolean,
) {
    val mark = MaterialTheme.colorScheme.onSurface
    Column(
        modifier =
            Modifier
                .height(56.dp)
                .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(layout.rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(layout.columns) {
                    val cell = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
                    Box(
                        if (selected) {
                            cell.background(mark)
                        } else {
                            cell.border(width = 2.dp, color = mark, shape = RoundedCornerShape(6.dp))
                        },
                    )
                }
            }
        }
    }
}

private fun fixedLayoutName(layout: FixedLayout): Int =
    when (layout) {
        FixedLayout.LINE_4 -> R.string.classic_fixed_line_4
        FixedLayout.GRID_2 -> R.string.classic_fixed_grid_2
        FixedLayout.GRID_4 -> R.string.classic_fixed_grid_4
        FixedLayout.LINE_2 -> R.string.classic_fixed_line_2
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

private fun openCallRole(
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

private fun openHomeRole(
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
