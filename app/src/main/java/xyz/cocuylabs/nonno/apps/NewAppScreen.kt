package xyz.cocuylabs.nonno.apps

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.ApprovalCodes
import xyz.cocuylabs.nonno.family.MessageIntents
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.help.PIN_LENGTH
import xyz.cocuylabs.nonno.help.PinStore
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

@Composable
internal fun NewAppsScreen(
    store: QuarantineStore,
    directory: AppDirectory,
    pinStore: PinStore,
    pairing: PairingStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pending by store.pending.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(pending.isEmpty()) {
        if (pending.isEmpty()) NewAppNotifier.cancel(context)
    }
    var selected by remember { mutableStateOf<String?>(null) }
    val current = selected?.takeIf { it in pending } ?: pending.singleOrNull()
    if (current == null && pending.size > 1) {
        NonnoScreen(modifier) {
            BackButton(onBack)
            Text(stringResource(R.string.apps_list_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.apps_list_body), style = MaterialTheme.typography.bodyLarge)
            pending.forEach { packageName ->
                val label = directory.describe(packageName)?.label ?: packageName
                WideButton(label, onClick = { selected = packageName })
            }
        }
        return
    }
    if (current == null) {
        NonnoScreen(modifier) {
            BackButton(onBack)
            Text(stringResource(R.string.apps_list_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.apps_none), style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    NewAppDetail(
        packageName = current,
        store = store,
        directory = directory,
        pinStore = pinStore,
        pairing = pairing,
        onBack = {
            if (selected != null && pending.size > 1) selected = null else onBack()
        },
        modifier = modifier,
    )
}

@Composable
private fun NewAppDetail(
    packageName: String,
    store: QuarantineStore,
    directory: AppDirectory,
    pinStore: PinStore,
    pairing: PairingStore,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    val description = directory.describe(packageName)
    val label = description?.label ?: stringResource(R.string.apps_unknown_name)
    val origin =
        when (description?.origin) {
            InstallOrigin.PLAY_STORE -> {
                stringResource(R.string.apps_origin_play)
            }

            InstallOrigin.DOWNLOADED_FILE -> {
                stringResource(R.string.apps_origin_downloaded)
            }

            InstallOrigin.LOCAL_FILE -> {
                stringResource(R.string.apps_origin_local)
            }

            InstallOrigin.OTHER_APP -> {
                val who = description.installerLabel
                if (who.isNullOrBlank()) {
                    stringResource(R.string.apps_origin_unknown)
                } else {
                    stringResource(R.string.apps_origin_other, who)
                }
            }

            InstallOrigin.UNKNOWN, null -> {
                stringResource(R.string.apps_origin_unknown)
            }
        }
    var code by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var cannotSend by remember { mutableStateOf(false) }
    var gate by remember { mutableStateOf(store.gate()) }
    val now = System.currentTimeMillis()
    val locked = gate.locked(now)
    val context = LocalContext.current
    val helper = pairing.record()?.takeIf { it.role == PhoneRole.HOME }?.helperE164
    val tell = stringResource(R.string.apps_tell_body, label, origin)
    NonnoForm(
        modifier = modifier,
        bottom = {
            WideButton(
                label = stringResource(R.string.apps_allow),
                onClick = {
                    val fresh = store.gate()
                    if (fresh.locked(System.currentTimeMillis())) {
                        gate = fresh
                        return@WideButton
                    }
                    val accepted = acceptsApproval(pinStore, pairing, code, System.currentTimeMillis())
                    if (accepted) {
                        store.saveGate(fresh.succeeded())
                        store.approve(packageName)
                        NewAppNotifier.cancel(context)
                    } else {
                        val failed = fresh.failed(System.currentTimeMillis())
                        store.saveGate(failed)
                        gate = failed
                        wrong = true
                    }
                },
            )
        },
    ) {
        BackButton(onBack)
        Text(label, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.fillMaxWidth())
        Text(stringResource(R.string.apps_detail_body, origin), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.apps_detail_limit), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.apps_allow_hint), style = MaterialTheme.typography.bodyLarge)
        if (!pinStore.hasPin()) {
            Text(stringResource(R.string.apps_need_pin), style = MaterialTheme.typography.bodyLarge)
        }
        OutlinedTextField(
            value = code,
            onValueChange = {
                code = it.filter { char -> char.isDigit() }.take(ApprovalCodes.LENGTH)
                wrong = false
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.headlineSmall,
            enabled = !locked,
            label = { Text(stringResource(R.string.apps_code_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        if (locked) {
            Text(
                stringResource(R.string.apps_locked),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        } else if (wrong) {
            Text(
                stringResource(R.string.apps_wrong),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        WideButton(stringResource(R.string.apps_remove), onClick = {
            directory.uninstall(packageName)
        }, filled = false, danger = true)
        if (helper != null) {
            WideButton(
                label = stringResource(R.string.apps_tell),
                onClick = {
                    cannotSend =
                        !MessageIntents.openWhatsApp(context, helper, tell) &&
                        !MessageIntents.openSms(context, helper, tell)
                },
                filled = false,
            )
            if (cannotSend) {
                Text(stringResource(R.string.send_missing), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

internal fun acceptsApproval(
    pinStore: PinStore,
    pairing: PairingStore,
    typed: String,
    nowMillis: Long,
): Boolean {
    val digits = typed.filter { it.isDigit() }
    if (digits.length == PIN_LENGTH && pinStore.hasPin() && pinStore.verifyPin(digits)) return true
    val secret = pairing.record()?.secret ?: return false
    return digits.length == ApprovalCodes.LENGTH && ApprovalCodes.matches(secret, digits, nowMillis)
}
