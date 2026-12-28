package xyz.cocuylabs.nonno.phone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.CallWarningNotifier
import xyz.cocuylabs.nonno.callscreening.LastScreened
import xyz.cocuylabs.nonno.callscreening.RiskLevel
import xyz.cocuylabs.nonno.family.ContactBook
import xyz.cocuylabs.nonno.family.ContactMatch
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Plan 003: who is calling in large type, the filter's warning when there is one, and big buttons with words
 * (rule 12): «Contestar» and «Colgar» while it rings; speaker, microphone, keypad and «Colgar» during the call.
 */
@Composable
internal fun CallScreen(
    call: CallView?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val audio by CallBook.audio.collectAsState()
    val number = call?.number
    val contact by produceState<ContactMatch>(ContactMatch.Unknown, number) {
        value =
            if (number == null) {
                ContactMatch.None
            } else {
                withContext(Dispatchers.IO) {
                    runCatching { ContactBook.lookup(context, number) }.getOrDefault(ContactMatch.Unknown)
                }
            }
    }
    // Only for a call that came in: a call the person makes was never screened.
    val risk =
        remember(number, call?.incoming) {
            number?.takeIf { call.incoming }?.let {
                LastScreened.get(it.filter(Char::isDigit), System.currentTimeMillis())
            }
        }
    val ringing = call?.phase == CallPhase.RINGING
    val live = call != null && call.phase != CallPhase.ENDED
    // «Colgar», and «Contestar» while it rings, stay fixed at the bottom: never scrolled away by the keypad.
    NonnoForm(
        modifier = modifier,
        bottom = {
            if (ringing) {
                Ringing()
            } else if (live) {
                WideButton(stringResource(R.string.call_hang_up), CallBook::hangUp, danger = true)
            }
        },
    ) {
        if (call == null || call.phase == CallPhase.ENDED) {
            Text(
                stringResource(R.string.call_ended),
                style = NonnoType.title,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            return@NonnoForm
        }
        Text(
            phaseText(call),
            style = NonnoType.label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            (contact as? ContactMatch.Named)?.name
                ?: number?.let { HelperNumbers.display(it) }
                ?: stringResource(R.string.call_hidden_number),
            style = NonnoType.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        val warned = call.hidden || (risk != null && risk.warns && risk.level != RiskLevel.GREEN)
        when {
            call.hidden -> {
                DisclaimerNote(stringResource(R.string.call_hidden_warning))
            }

            risk != null && risk.warns && risk.level == RiskLevel.RED -> {
                DangerNote(
                    stringResource(CallWarningNotifier.messageRes(risk)),
                    title = stringResource(CallWarningNotifier.titleRes(risk)),
                )
            }

            risk != null && risk.warns && risk.level != RiskLevel.GREEN -> {
                DisclaimerNote(
                    stringResource(CallWarningNotifier.messageRes(risk)),
                    title = stringResource(CallWarningNotifier.titleRes(risk)),
                )
            }
        }
        if (!ringing && !warned && contact !is ContactMatch.Named) {
            DisclaimerNote(stringResource(R.string.call_no_codes))
        }
        if (!ringing) {
            Spacer(Modifier.height(Space.md))
            InCall(audio)
        }
    }
}

@Composable
private fun phaseText(call: CallView): String =
    when (call.phase) {
        CallPhase.RINGING -> {
            stringResource(R.string.call_incoming)
        }

        CallPhase.DIALING -> {
            stringResource(R.string.call_dialing)
        }

        CallPhase.HOLDING -> {
            stringResource(R.string.call_on_hold)
        }

        CallPhase.ACTIVE, CallPhase.ENDED -> {
            var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(call.connectedAtMillis) {
                while (true) {
                    now = System.currentTimeMillis()
                    delay(TICK_MILLIS)
                }
            }
            val seconds = if (call.connectedAtMillis > 0L) (now - call.connectedAtMillis) / MILLIS_PER_SECOND else 0L
            stringResource(R.string.call_in_progress_for, CallClock.format(seconds))
        }
    }

/** Answer above, hang up below, apart, so a shaky tap does not hit the wrong one. */
@Composable
private fun Ringing() {
    Column(verticalArrangement = Arrangement.spacedBy(Space.xl)) {
        WideButton(stringResource(R.string.call_answer), CallBook::answer, action = true)
        WideButton(stringResource(R.string.call_hang_up), CallBook::decline, danger = true)
    }
}

@Composable
private fun InCall(audio: CallAudio) {
    var keypad by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Space.md)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
            WideButton(
                stringResource(if (audio.speaker) R.string.call_speaker_off else R.string.call_speaker_on),
                { CallBook.setSpeaker(!audio.speaker) },
                Modifier.weight(1f),
                filled = audio.speaker,
            )
            WideButton(
                stringResource(if (audio.muted) R.string.call_unmute else R.string.call_mute),
                { CallBook.setMuted(!audio.muted) },
                Modifier.weight(1f),
                filled = audio.muted,
            )
        }
        WideButton(
            stringResource(if (keypad) R.string.call_keypad_hide else R.string.call_keypad),
            { keypad = !keypad },
            filled = false,
        )
        if (keypad) Keypad(onKey = CallBook::tone)
    }
}

private const val TICK_MILLIS = 1000L
private const val MILLIS_PER_SECOND = 1000L
