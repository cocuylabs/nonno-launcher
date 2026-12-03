package xyz.cocuylabs.nonno.family

import android.Manifest
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.CarefulApp
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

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
    onDeliveryStart: (DeliveryStart) -> Unit,
    onSendDelivery: () -> Unit,
    onNumbers: () -> Unit,
    onAllowed: () -> Unit,
    onHomeTiles: () -> Unit,
    onHomeMode: (HomeMode) -> Unit,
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
    val snapshot = remember(state.generation, locationOn) { deviceSnapshot(context, locationOn) }
    val roleLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { onRefresh() }
    NonnoScreen(modifier) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.options_title))
        PairingSection(state.record, onPairHome, onPairHelper, onShowCode, onMakeCode, onCheckCode, onRemovePairing)
        WideButton(
            label =
                stringResource(
                    if (state.silenceRisky) R.string.options_silence_on else R.string.options_silence_off,
                ),
            onClick = onToggleSilence,
            filled = state.silenceRisky,
        )
        Text(stringResource(R.string.options_silence_warning), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.options_theme), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.options_theme_current, stringResource(themeName(state.theme))),
            style = MaterialTheme.typography.bodyLarge,
        )
        WideButton(
            stringResource(R.string.options_theme_system),
            { onTheme(ThemeChoice.SYSTEM) },
            filled =
                state.theme == ThemeChoice.SYSTEM,
        )
        WideButton(
            stringResource(R.string.options_theme_light),
            { onTheme(ThemeChoice.LIGHT) },
            filled =
                state.theme == ThemeChoice.LIGHT,
        )
        WideButton(
            stringResource(R.string.options_theme_dark),
            { onTheme(ThemeChoice.DARK) },
            filled =
                state.theme == ThemeChoice.DARK,
        )
        Text(stringResource(R.string.delivery_options_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.delivery_options_body), style = MaterialTheme.typography.bodyLarge)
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
        WideButton(stringResource(R.string.options_numbers), onNumbers, filled = false)
        WideButton(stringResource(R.string.allowed_open), onAllowed)
        Text(stringResource(R.string.home_mode), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.home_mode_body), style = MaterialTheme.typography.bodyLarge)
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
        WideButton(stringResource(R.string.tiles_open), onHomeTiles, filled = false)
        HomePhotoSection(hasPhoto, onPickPhoto, onRemovePhoto)
        Text(stringResource(R.string.options_apps_title), style = MaterialTheme.typography.titleLarge)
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
        Text(stringResource(R.string.options_sources_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.options_sources_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        sources.forEach { (label, packageName) ->
            WideButton(stringResource(label), { onUnknownSource(packageName) }, filled = false)
        }
        Text(stringResource(R.string.options_permissions), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.options_open_settings),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WideButton(
            stringResource(R.string.options_perm_notifications, onOff(snapshot.notificationsOn)),
            onClick = { context.openSafely(notificationSettings(context)) },
            filled = false,
        )
        WideButton(
            stringResource(R.string.options_perm_calls, onOff(snapshot.callScreeningOn)),
            onClick = { openCallRole(context, roleLauncher) },
            filled = false,
        )
        WideButton(
            stringResource(R.string.options_perm_location, onOff(snapshot.locationOn)),
            onClick = { context.openSafely(appDetails(context)) },
            filled = false,
        )
        Text(stringResource(R.string.options_defaults), style = MaterialTheme.typography.titleLarge)
        WideButton(
            stringResource(R.string.options_default_home, appName(snapshot.homeApp)),
            onClick = { context.openSafely(Intent(Settings.ACTION_HOME_SETTINGS)) },
            filled = false,
        )
        WideButton(
            stringResource(R.string.options_default_calls, appName(snapshot.screeningApp)),
            onClick = { context.openSafely(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) },
            filled = false,
        )
        WideButton(
            stringResource(R.string.options_default_dialer, appName(snapshot.dialerApp)),
            onClick = { context.openSafely(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) },
            filled = false,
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
    Text(stringResource(R.string.photo_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.photo_body), style = MaterialTheme.typography.bodyLarge)
    WideButton(
        stringResource(R.string.photo_choose),
        {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
    )
    if (hasPhoto) {
        WideButton(
            stringResource(R.string.photo_remove),
            {
                failed = false
                onRemovePhoto()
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
    NonnoScreen(modifier) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.options_remove_title))
        Text(stringResource(R.string.options_remove_body), style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.options_remove_confirm), onRemove, danger = true)
    }
}

@Composable
internal fun SilenceListScreen(
    numbers: List<String>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.options_numbers))
        Text(stringResource(R.string.options_numbers_body), style = MaterialTheme.typography.bodyLarge)
        if (numbers.isEmpty()) {
            Text(stringResource(R.string.options_numbers_empty), style = MaterialTheme.typography.bodyLarge)
        }
        numbers.forEach { number ->
            WideButton(stringResource(R.string.options_numbers_remove, number), { onRemove(number) }, filled = false)
        }
        WideButton(stringResource(R.string.options_numbers_add), onAdd)
    }
}

@Composable
internal fun SilenceAddScreen(
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var raw by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    NonnoForm(
        modifier = modifier,
        bottom = {
            WideButton(stringResource(R.string.pin_confirm), onClick = {
                val e164 = HelperNumbers.toE164(raw)
                if (e164 == null) invalid = true else onSave(e164)
            })
        },
    ) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.options_numbers_added_title))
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
private fun onOff(on: Boolean?): String =
    stringResource(
        when (on) {
            null -> R.string.options_perm_unavailable
            true -> R.string.options_perm_on
            false -> R.string.options_perm_off
        },
    )

@Composable
private fun appName(label: String): String = label.ifBlank { stringResource(R.string.options_default_unknown) }

private fun themeName(choice: ThemeChoice): Int =
    when (choice) {
        ThemeChoice.SYSTEM -> R.string.options_theme_name_system
        ThemeChoice.LIGHT -> R.string.options_theme_name_light
        ThemeChoice.DARK -> R.string.options_theme_name_dark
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
