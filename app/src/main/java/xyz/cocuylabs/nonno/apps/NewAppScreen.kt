package xyz.cocuylabs.nonno.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.Hyphens
import kotlinx.coroutines.delay
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.ApprovalCodes
import xyz.cocuylabs.nonno.family.MessageIntents
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.help.PIN_LENGTH
import xyz.cocuylabs.nonno.help.PinStore
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.NoteSize
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.SwitchRow
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

@Composable
internal fun NewAppsScreen(
    store: QuarantineStore,
    directory: AppDirectory,
    pinStore: PinStore,
    pairing: PairingStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    /** Plan 026: the app that arrived after «Instalar una app»; its card opens first and says so. */
    installed: String? = null,
    onUseForNews: ((String) -> Unit)? = null,
) {
    val pending by store.pending.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(pending.isEmpty()) {
        if (pending.isEmpty()) NewAppNotifier.cancel(context)
    }
    var selected by remember { mutableStateOf(installed) }
    var allowed by remember { mutableStateOf<String?>(null) }
    // After «Permitir», a confirmation, never the next app's card in the same place: on a Xiaomi a second tap on
    // what looked like the same screen allowed another app (JC, 2026-12-29).
    allowed?.let { label ->
        AllowedConfirmation(
            label = label,
            more = pending.isNotEmpty(),
            onMore = {
                allowed = null
                selected = null
            },
            onDone = onBack,
            modifier = modifier,
        )
        return
    }
    val current = selected?.takeIf { it in pending } ?: pending.singleOrNull()
    if (current == null && pending.isNotEmpty()) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.apps_list_title))
            Text(stringResource(R.string.apps_list_body), style = NonnoType.body)
            pending.forEach { packageName ->
                val label = directory.describe(packageName)?.label ?: packageName
                WideButton(label, onClick = { selected = packageName })
            }
        }
        return
    }
    if (current == null) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.apps_list_title))
        }
        return
    }
    NewAppDetail(
        packageName = current,
        store = store,
        directory = directory,
        pinStore = pinStore,
        pairing = pairing,
        installed = current == installed,
        onUseForNews = onUseForNews,
        onAllowed = { label -> allowed = label },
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
    installed: Boolean,
    onUseForNews: ((String) -> Unit)?,
    onAllowed: (String) -> Unit,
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
    // Keyed to the app, so a code typed for one app never approves the next one.
    var code by remember(packageName) { mutableStateOf("") }
    // Plan 026: a browser or a news app can become what «Noticias» opens, on from the start.
    val newsCandidate = remember(packageName) { onUseForNews != null && directory.isNewsCandidate(packageName) }
    var useForNews by remember(packageName) { mutableStateOf(true) }
    var wrong by remember(packageName) { mutableStateOf(false) }
    var cannotSend by remember(packageName) { mutableStateOf(false) }
    var gate by remember { mutableStateOf(store.gate()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val locked = gate.locked(now)
    LaunchedEffect(gate.lockedUntilMillis) {
        val wait = gate.lockedUntilMillis - System.currentTimeMillis()
        if (wait > 0) delay(wait)
        now = System.currentTimeMillis()
    }
    val context = LocalContext.current
    val record = pairing.record()
    val helper = record?.takeIf { it.role == PhoneRole.HOME }?.helperE164
    val canUseCode = pinStore.hasPin() || record != null
    val warning = AppWarning.of(packageName, label)
    val tell = stringResource(warning?.tellBody ?: R.string.apps_tell_body, label, origin)
    val allowEnabled = canUseCode && !locked
    val handleAllow = {
        val fresh = store.gate()
        if (fresh.locked(System.currentTimeMillis())) {
            gate = fresh
        } else if (acceptsApproval(pinStore, pairing, code, System.currentTimeMillis())) {
            code = ""
            store.saveGate(fresh.succeeded())
            store.approve(packageName)
            NewAppNotifier.cancel(context)
            if (newsCandidate && useForNews) onUseForNews?.invoke(packageName)
            onAllowed(label)
        } else {
            val failed = fresh.failed(System.currentTimeMillis())
            store.saveGate(failed)
            gate = failed
            wrong = true
        }
    }
    val handleRemove = { directory.uninstall(packageName) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            // For an app with a danger note, removing is the safe default; allowing stays possible below.
            if (warning != null) {
                WideButton(stringResource(R.string.apps_remove), onClick = handleRemove, danger = true)
            } else {
                WideButton(
                    stringResource(if (installed) R.string.apps_allow_installed else R.string.apps_allow),
                    onClick = handleAllow,
                    enabled = allowEnabled,
                )
            }
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Space.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppMark(packageName, label, Measure.icon)
            Column(verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                Text(
                    if (installed) stringResource(R.string.apps_installed_title, label) else label,
                    style = NonnoType.title.copy(hyphens = Hyphens.None),
                )
                Text(
                    stringResource(R.string.apps_detail_body, origin),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (warning != null) {
            DangerNote(
                text = stringResource(warning.body),
                title = stringResource(warning.title, label),
                size = NoteSize.LARGE,
            )
        }
        InfoNote(
            explanation = stringResource(R.string.apps_note_body),
            limit = stringResource(R.string.apps_detail_limit),
        )
        if (warning == null) {
            WideButton(stringResource(R.string.apps_remove), onClick = handleRemove, filled = false, danger = true)
        }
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
                DangerNote(stringResource(R.string.send_missing))
            }
        }
        if (newsCandidate) {
            SwitchRow(
                title = stringResource(R.string.apps_use_for_news),
                checked = useForNews,
                onCheckedChange = { useForNews = it },
                body = stringResource(R.string.apps_use_for_news_body),
            )
        }
        if (!canUseCode) {
            DisclaimerNote(stringResource(R.string.apps_need_pin))
        } else {
            OutlinedTextField(
                value = code,
                onValueChange = {
                    code = it.filter { char -> char.isDigit() }.take(ApprovalCodes.LENGTH)
                    wrong = false
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                textStyle = NonnoType.title,
                enabled = !locked,
                label = { Text(stringResource(R.string.apps_code_label)) },
                supportingText = { Text(stringResource(R.string.apps_allow_hint), style = NonnoType.help) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = wrong || locked,
            )
            if (locked) {
                Text(
                    stringResource(
                        R.string.locked_until,
                        formatDeliveryTime(gate.lockedUntilMillis, LocalConfiguration.current.locales[0]),
                    ),
                    style = NonnoType.body,
                    color = MaterialTheme.colorScheme.error,
                )
            } else if (wrong) {
                Text(
                    stringResource(R.string.apps_wrong),
                    style = NonnoType.body,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (warning != null) {
                WideButton(
                    stringResource(R.string.apps_allow),
                    onClick = handleAllow,
                    filled = false,
                    enabled = allowEnabled,
                )
            }
        }
    }
}

/** «Brave quedó permitida»: what happened, then «Listo» where «Permitir» was, so a second tap only closes. */
@Composable
private fun AllowedConfirmation(
    label: String,
    more: Boolean,
    onMore: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onDone,
        bottom = { WideButton(stringResource(R.string.apps_allowed_done), onClick = onDone) },
    ) {
        ScreenHeader(stringResource(R.string.apps_allowed_title, label))
        Text(stringResource(R.string.apps_allowed_body), style = NonnoType.body)
        if (more) {
            InfoNote(explanation = stringResource(R.string.apps_allowed_more))
            WideButton(stringResource(R.string.apps_allowed_next), onClick = onMore, filled = false)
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
