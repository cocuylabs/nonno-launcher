package xyz.cocuylabs.nonno.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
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
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.ui.CallButton
import xyz.cocuylabs.nonno.ui.CallControl
import xyz.cocuylabs.nonno.ui.CallFit
import xyz.cocuylabs.nonno.ui.CallPerson
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.HoldCallButton
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.Note
import xyz.cocuylabs.nonno.ui.NoteTone
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Plan 003, redesigned after the Xiaomi test: the state in one line at the top, who is on the line in the middle,
 * and the actions fixed at the bottom. «Contestar» and «Colgar» are the largest buttons in Nonno (rule 12); during
 * the call only «Colgar» is fixed, so large text can scroll the rest and never push it away. A call the person
 * made that did not go out stays on screen with «Volver a llamar».
 */
@Composable
internal fun CallScreen(
    call: CallView?,
    onRedial: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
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
    val saved = (contact as? ContactMatch.Named)?.name
    val region = remember { HomeRegion.numberRegion(context) }
    val name = saved ?: number?.let { HelperNumbers.display(it, region) } ?: stringResource(R.string.call_hidden_number)
    // A saved contact shows its number under the name; an unsaved one is the number itself, and the filter's note
    // already says it is not saved.
    val detail = if (saved != null && number != null) HelperNumbers.display(number, region) else null
    when {
        call == null || call.phase == CallPhase.ENDED -> Ended(call, name, detail, onRedial, onHome, modifier)
        call.phase == CallPhase.RINGING -> Ringing(call, name, detail, modifier)
        else -> InCall(call, name, detail, warnedAlready = saved != null, modifier = modifier)
    }
}

@Composable
private fun CallFrame(
    status: String,
    modifier: Modifier = Modifier,
    bottom: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(drop: Int) -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .padding(horizontal = Space.edge, vertical = Space.md),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        Text(
            status,
            style = NonnoType.label,
            color = LocalNonnoSurfaces.current.accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        FitByPriority(Modifier.weight(1f).fillMaxWidth(), content)
        Column(verticalArrangement = Arrangement.spacedBy(Space.lg), content = bottom)
    }
}

/**
 * The middle of the call screen, measured whole and then with less ([CallFit]) until it fits, and shown centered at
 * the first that does. Only when even the least does not fit does it scroll, from the top, instead of being cut.
 */
@Composable
private fun FitByPriority(
    modifier: Modifier,
    content: @Composable ColumnScope.(drop: Int) -> Unit,
) {
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        var drop = 0
        while (drop < CallFit.MOST) {
            val height =
                subcompose("probe$drop") {
                    Column(verticalArrangement = Arrangement.spacedBy(Space.lg)) { content(drop) }
                }.sumOf { it.measure(loose).height }
            if (height <= constraints.maxHeight) break
            drop++
        }
        val shown = drop
        val placeable =
            subcompose("shown") {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = constraints.maxHeight.toDp()),
                    verticalArrangement = Arrangement.spacedBy(Space.lg, Alignment.CenterVertically),
                ) { content(shown) }
            }.first().measure(constraints.copy(minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, 0) }
    }
}

/** Answer above, hang up below, apart, each held for a moment: a brush in a pocket or a shaky tap does nothing. */
@Composable
private fun Ringing(
    call: CallView,
    name: String,
    detail: String?,
    modifier: Modifier,
) {
    // A press the moment the call wakes the screen is a hand taking the phone out, not a choice.
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(ARM_MILLIS)
        armed = true
    }
    CallFrame(
        stringResource(R.string.call_incoming),
        modifier,
        bottom = {
            Text(
                stringResource(R.string.call_hold_hint),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            HoldCallButton(
                stringResource(R.string.call_answer),
                R.drawable.ic_call_phone,
                answer = true,
                armed = armed,
                onDone = CallBook::answer,
            )
            HoldCallButton(
                stringResource(R.string.call_hang_up),
                R.drawable.ic_call_end,
                answer = false,
                armed = armed,
                onDone = CallBook::decline,
            )
        },
    ) { drop ->
        CallPerson(name, detail, drop = drop)
        riskNote(call, drop)
    }
}

/** The filter's warning, for a call that came in only; a hidden number gets its own sentence. */
@Composable
private fun riskNote(
    call: CallView,
    drop: Int = 0,
): Boolean {
    val risk =
        remember(call.number, call.incoming) {
            call.number?.takeIf { call.incoming }?.let {
                LastScreened.get(it.filter(Char::isDigit), System.currentTimeMillis())
            }
        }
    return when {
        call.hidden -> {
            DisclaimerNote(stringResource(R.string.call_hidden_warning))
            true
        }

        risk != null && risk.warns && risk.level != RiskLevel.GREEN -> {
            // Short of room, the title alone still says it (CallFit.TITLE_ONLY).
            Note(
                tone = if (risk.level == RiskLevel.RED) NoteTone.DANGER else NoteTone.WARN,
                title = stringResource(CallWarningNotifier.titleRes(risk)),
                body = stringResource(CallWarningNotifier.messageRes(risk)).takeIf { drop < CallFit.TITLE_ONLY },
            )
            true
        }

        else -> {
            false
        }
    }
}

@Composable
private fun InCall(
    call: CallView,
    name: String,
    detail: String?,
    warnedAlready: Boolean,
    modifier: Modifier,
) {
    val audio by CallBook.audio.collectAsState()
    var keypad by rememberSaveable { mutableStateOf(false) }
    CallFrame(
        phaseText(call),
        modifier,
        bottom = {
            CallButton(stringResource(R.string.call_hang_up), R.drawable.ic_call_end, answer = false, CallBook::hangUp)
        },
    ) { drop ->
        if (keypad) {
            Text(
                name,
                style = NonnoType.title,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Keypad(onKey = CallBook::tone)
        } else {
            CallPerson(name, detail, drop = drop)
            val warned = riskNote(call, drop)
            if (!warned && !warnedAlready) DisclaimerNote(stringResource(R.string.call_no_codes))
        }
        Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            CallControl(
                R.drawable.ic_call_speaker,
                stringResource(R.string.call_speaker),
                stringResource(if (audio.speaker) R.string.call_state_on else R.string.call_state_off),
                on = audio.speaker,
                onClick = { CallBook.setSpeaker(!audio.speaker) },
            )
            CallControl(
                if (audio.muted) R.drawable.ic_call_mic_off else R.drawable.ic_call_mic,
                stringResource(R.string.call_my_voice),
                stringResource(if (audio.muted) R.string.call_voice_muted else R.string.call_voice_heard),
                on = false,
                alert = audio.muted,
                onClick = { CallBook.setMuted(!audio.muted) },
            )
            CallControl(
                R.drawable.ic_call_dialpad,
                stringResource(R.string.call_keypad),
                stringResource(if (keypad) R.string.call_keypad_hide else R.string.call_keypad_show),
                on = keypad,
                onClick = { keypad = !keypad },
            )
        }
    }
}

@Composable
private fun Ended(
    call: CallView?,
    name: String,
    detail: String?,
    onRedial: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier,
) {
    val end = call?.end ?: CallEnd.NORMAL
    if (call == null || end == CallEnd.NORMAL) {
        val lasted =
            call
                ?.takeIf { it.connectedAtMillis > 0L && it.endedAtMillis > it.connectedAtMillis }
                ?.let { CallClock.format((it.endedAtMillis - it.connectedAtMillis) / MILLIS_PER_SECOND) }
        CallFrame(
            stringResource(R.string.call_ended),
            modifier,
            bottom = {
                Text(
                    stringResource(R.string.call_closes_soon),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        ) { drop ->
            if (call != null) {
                CallPerson(name, lasted?.let { stringResource(R.string.call_lasted, it) } ?: detail, drop = drop)
            }
        }
        return
    }
    val failed = end == CallEnd.FAILED
    CallFrame(
        stringResource(if (failed) R.string.call_failed_title else R.string.call_not_answered_title),
        modifier,
        bottom = {
            CallButton(stringResource(R.string.call_again), R.drawable.ic_call_phone, answer = true, onRedial)
            WideButton(stringResource(R.string.call_back_home), onHome, filled = false)
        },
    ) { drop ->
        CallPerson(name, detail, drop = drop)
        InfoNote(
            explanation = stringResource(if (failed) R.string.call_failed_body else R.string.call_not_answered_body),
        )
    }
}

@Composable
private fun phaseText(call: CallView): String =
    when (call.phase) {
        CallPhase.DIALING, CallPhase.RINGING -> {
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

private const val TICK_MILLIS = 1000L
private const val ARM_MILLIS = 500L
private const val MILLIS_PER_SECOND = 1000L
