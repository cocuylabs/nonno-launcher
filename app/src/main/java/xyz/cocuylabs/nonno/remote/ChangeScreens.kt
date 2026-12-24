package xyz.cocuylabs.nonno.remote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.ui.ChoiceCard
import xyz.cocuylabs.nonno.ui.ChoiceCards
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom
import xyz.cocuylabs.nonno.ui.theme.NonnoType

/** Opened by a signed nonno://change link. Nothing changes until the person taps Accept (D3). */
class ChangeLinkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        val inbox = container.changes
        val record = container.pairingStore.record()
        val secret = record?.takeIf { it.role == PhoneRole.HOME }?.secret
        val change = intent.dataString?.let(ChangeLinks::parse)
        val now = System.currentTimeMillis()
        val valid = change != null && secret != null && ChangeLinks.accepts(secret, change, now, inbox.lastCounter())
        val state =
            when {
                !inbox.receive.value -> ChangeState.OFF
                valid -> ChangeState.ASK
                else -> ChangeState.BAD
            }
        setContent {
            NonnoThemeFrom(container.familySettings) {
                ChangeAcceptScreen(
                    state = state,
                    change = change.takeIf { valid },
                    onAccept = { accepted ->
                        inbox.apply(container, accepted, System.currentTimeMillis())
                    },
                    onClose = { finish() },
                )
            }
        }
    }
}

internal enum class ChangeState { ASK, BAD, OFF }

@Composable
internal fun changeText(
    kind: ChangeKind,
    value: String,
    name: String,
): String {
    val shown = if (kind == ChangeKind.ALLOW_APP) value else HelperNumbers.display(value)
    return when (kind) {
        ChangeKind.ACCEPT_NUMBER -> stringResource(R.string.change_accept_number, shown)
        ChangeKind.SILENCE_NUMBER -> stringResource(R.string.change_silence_number, shown)
        ChangeKind.REJECT_NUMBER -> stringResource(R.string.change_reject_number, shown)
        ChangeKind.ADD_FAVORITE -> stringResource(R.string.change_add_favorite, name, shown)
        ChangeKind.REMOVE_FAVORITE -> stringResource(R.string.change_remove_favorite, shown)
        ChangeKind.ALLOW_APP -> stringResource(R.string.change_allow_app, shown)
    }
}

@Composable
internal fun ChangeAcceptScreen(
    state: ChangeState,
    change: ChangeRequest?,
    onAccept: (ChangeRequest) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var done by rememberSaveable { mutableStateOf(false) }
    NonnoScreen(modifier, onBack = onClose) {
        ScreenHeader(stringResource(R.string.change_title))
        when {
            done -> {
                Text(stringResource(R.string.change_done), style = NonnoType.body)
                WideButton(stringResource(R.string.delivery_link_close), onClose)
            }

            state == ChangeState.OFF -> {
                Text(stringResource(R.string.change_off), style = NonnoType.body)
            }

            state == ChangeState.BAD || change == null -> {
                DangerNote(stringResource(R.string.change_bad))
            }

            else -> {
                Text(stringResource(R.string.change_from_helper), style = NonnoType.body)
                Text(changeText(change.kind, change.value, change.name), style = NonnoType.title)
                WideButton(stringResource(R.string.change_yes), {
                    onAccept(change)
                    done = true
                })
                WideButton(stringResource(R.string.change_no), onClose, filled = false)
            }
        }
    }
}

/** The helper's side, in family mode: pick a change, then share the signed link (step 5). */
@Composable
internal fun ChangeSendScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val secret = pairing.record()?.takeIf { it.role == PhoneRole.HELPER }?.secret
    var kind by rememberSaveable { mutableStateOf(ChangeKind.ACCEPT_NUMBER) }
    var value by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var failed by rememberSaveable { mutableStateOf(false) }
    val chooserTitle = stringResource(R.string.change_send_title)
    val shareBody = stringResource(R.string.change_share_body)
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.change_send_title))
        if (secret == null) {
            Text(stringResource(R.string.delivery_send_unpaired), style = NonnoType.body)
            return@NonnoScreen
        }
        InfoNote(explanation = stringResource(R.string.change_send_body))
        ChoiceCards(
            ChangeKind.entries.map { option ->
                ChoiceCard(stringResource(kindLabel(option)), kind == option, {
                    kind = option
                    failed = false
                })
            },
        )
        Text(
            stringResource(
                if (kind ==
                    ChangeKind.ALLOW_APP
                ) {
                    R.string.change_package_hint
                } else {
                    R.string.pair_number_hint
                },
            ),
            style = NonnoType.body,
        )
        OutlinedTextField(
            value = value,
            onValueChange = {
                value = it
                failed = false
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.bodyLarge,
            isError = failed,
            keyboardOptions =
                KeyboardOptions(
                    keyboardType =
                        if (kind ==
                            ChangeKind.ALLOW_APP
                        ) {
                            KeyboardType.Uri
                        } else {
                            KeyboardType.Phone
                        },
                ),
            singleLine = true,
        )
        if (kind.needsName) {
            Text(stringResource(R.string.change_name_hint), style = NonnoType.body)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(ChangeLinks.NAME_MAX) },
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
            )
        }
        if (failed) DangerNote(stringResource(R.string.change_send_invalid))
        WideButton(stringResource(R.string.change_send), {
            val target =
                if (kind == ChangeKind.ALLOW_APP) {
                    value.trim()
                } else {
                    HelperNumbers.toE164(value, HomeRegion.numberRegion(context)).orEmpty()
                }
            val link =
                ChangeLinks.link(
                    secret,
                    kind,
                    target,
                    if (kind.needsName) name else "",
                    System.currentTimeMillis(),
                )
            if (link.isEmpty()) {
                failed = true
            } else {
                val send =
                    Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(
                        Intent.EXTRA_TEXT,
                        shareBody + "\n" + link,
                    )
                context.startActivity(Intent.createChooser(send, chooserTitle))
            }
        })
    }
}

private fun kindLabel(kind: ChangeKind): Int =
    when (kind) {
        ChangeKind.ACCEPT_NUMBER -> R.string.change_kind_accept
        ChangeKind.SILENCE_NUMBER -> R.string.change_kind_silence
        ChangeKind.REJECT_NUMBER -> R.string.change_kind_reject
        ChangeKind.ADD_FAVORITE -> R.string.change_kind_fav_add
        ChangeKind.REMOVE_FAVORITE -> R.string.change_kind_fav_remove
        ChangeKind.ALLOW_APP -> R.string.change_kind_app
    }
