package xyz.cocuylabs.nonno.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.Action
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.Danger
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

/**
 * Contestar, Colgar, Llamar (plan 003): deep green or red with cream words in both themes, the largest buttons in
 * Nonno, with their mark. The night pastels read as switched off on a call screen (JC, after the Xiaomi test), so
 * these keep the day colors and a thin edge that holds them on the dark background.
 */
@Composable
internal fun CallButton(
    label: String,
    @DrawableRes mark: Int,
    answer: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = guarded(onClick),
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = Measure.callButton),
        shape = RoundedCornerShape(Radius.card),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (answer) Action else Danger,
                contentColor = Cream,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        border = BorderStroke(Stroke, MaterialTheme.colorScheme.onBackground.copy(alpha = EDGE_ALPHA)),
        contentPadding = PaddingValues(horizontal = Space.md, vertical = Space.sm),
    ) {
        Icon(painterResource(mark), contentDescription = null, modifier = Modifier.size(Space.xl))
        Box(Modifier.size(Space.sm))
        Text(label, style = NonnoType.button.copy(hyphens = Hyphens.None), textAlign = TextAlign.Center)
    }
}

/**
 * Contestar and Colgar while it rings: a press held for [HOLD_MILLIS] instead of a swipe, with a bar that fills
 * inside the button. Brushing it in a pocket or with a cheek does nothing, and a shaky hand can still hold it
 * (JC, 2026-12-28). Until [armed], right after the call turns the screen on, a press does nothing at all.
 * TalkBack's double tap acts at once: a person who cannot see the bar cannot be asked to hold it.
 */
@Composable
internal fun HoldCallButton(
    label: String,
    @DrawableRes mark: Int,
    answer: Boolean,
    armed: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val shape = RoundedCornerShape(Radius.card)
    val container = if (answer) Action else Danger
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = Measure.callButton)
                .clip(shape)
                .background(container)
                .border(BorderStroke(Stroke, MaterialTheme.colorScheme.onBackground.copy(alpha = EDGE_ALPHA)), shape)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    onClick(label) {
                        onDone()
                        true
                    }
                }.pointerInput(armed) {
                    if (!armed) return@pointerInput
                    detectTapGestures(
                        onPress = {
                            val filling =
                                scope.launch {
                                    progress.snapTo(0f)
                                    progress.animateTo(1f, tween(HOLD_MILLIS, easing = LinearEasing))
                                    onDone()
                                }
                            tryAwaitRelease()
                            if (progress.value < 1f) filling.cancel()
                            scope.launch { progress.animateTo(0f, tween(RELEASE_MILLIS)) }
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(Cream.copy(alpha = FILL_ALPHA), size = size.copy(width = size.width * progress.value))
                },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
            modifier = Modifier.padding(horizontal = Space.md, vertical = Space.sm),
        ) {
            Icon(painterResource(mark), contentDescription = null, modifier = Modifier.size(Space.xl), tint = Cream)
            Text(
                label,
                style = NonnoType.button.copy(hyphens = Hyphens.None),
                color = Cream,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * One in-call control, the same shape in all three: the mark, what it is, and under it how it is now, said in the
 * positive («Mi voz · Se oye»), so no one has to undo a double negative mid-call. [alert] turns the state red.
 */
@Composable
internal fun CallControl(
    @DrawableRes mark: Int,
    label: String,
    state: String,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alert: Boolean = false,
) {
    val surfaces = LocalNonnoSurfaces.current
    val container = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background
    val content = if (on) MaterialTheme.colorScheme.onPrimary else surfaces.onTone
    Button(
        onClick = guarded(onClick),
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = Measure.touch)
                .semantics {
                    contentDescription = label
                    stateDescription = state
                },
        shape = RoundedCornerShape(Radius.card),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        border = if (on) null else BorderStroke(Stroke, surfaces.toneEdge),
        contentPadding = PaddingValues(horizontal = Space.md, vertical = Space.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            Icon(painterResource(mark), contentDescription = null, modifier = Modifier.size(Space.xl))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                Text(label, style = NonnoType.button.copy(hyphens = Hyphens.None))
                Text(
                    state,
                    style = NonnoType.help.copy(fontWeight = FontWeight.SemiBold),
                    color = if (alert && !on) MaterialTheme.colorScheme.error else content,
                )
            }
        }
    }
}

/** Who is on the line: a circle with the initial, the name large, and the number under it. */
@Composable
internal fun CallPerson(
    name: String,
    detail: String?,
    modifier: Modifier = Modifier,
    drop: Int = 0,
) {
    val surfaces = LocalNonnoSurfaces.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        if (drop < CallFit.NO_AVATAR) {
            Box(
                Modifier
                    .size(Measure.callAvatar)
                    .background(surfaces.tone, CircleShape)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                // A name shows its initial; a bare or hidden number shows the phone, never its first digit.
                val initial = name.firstOrNull { it.isLetter() }
                if (initial != null) {
                    Text(initial.uppercase(), style = NonnoType.title, color = surfaces.onTone)
                } else {
                    Icon(
                        painterResource(R.drawable.ic_call_phone),
                        contentDescription = null,
                        modifier = Modifier.size(Space.xxl),
                        tint = surfaces.onTone,
                    )
                }
            }
        }
        Text(
            name,
            style = NonnoType.title.copy(hyphens = Hyphens.None),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (detail != null && drop < CallFit.NO_DETAIL) {
            Text(
                detail,
                style = NonnoType.body.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** One key of the dialer and of the call's tones: raised, edged, and taller than a row, so it reads as a key. */
@Composable
internal fun DialKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    Button(
        onClick = guarded(onClick),
        modifier = modifier.heightIn(min = Measure.key),
        shape = RoundedCornerShape(Radius.field),
        colors = ButtonDefaults.buttonColors(containerColor = surfaces.raised, contentColor = surfaces.onRaised),
        border = BorderStroke(Stroke, surfaces.toneEdge),
        contentPadding = PaddingValues(Space.xs),
    ) {
        Text(label, style = NonnoType.title, textAlign = TextAlign.Center)
    }
}

/** The number being dialed, large in its own box; [hint] while it is empty. */
@Composable
internal fun DialedNumber(
    shown: String,
    hint: String,
    spoken: String,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = Measure.key)
            .background(surfaces.raised, RoundedCornerShape(Radius.field))
            .semantics { contentDescription = spoken.ifEmpty { hint } },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            shown.ifEmpty { hint },
            style = if (shown.isEmpty()) NonnoType.body else NonnoType.title.copy(fontFeatureSettings = "tnum"),
            color = if (shown.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else surfaces.onRaised,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

private const val EDGE_ALPHA = 0.35f
private const val FILL_ALPHA = 0.35f
private const val HOLD_MILLIS = 600
private const val RELEASE_MILLIS = 150

/**
 * What the call screen leaves out, in order, when its middle does not fit (JC, 2026-12-29): first the initial's
 * circle (a phone mark for an unknown number), then the line under the name, then a warning's explanation, whose
 * title still says it. The name, a warning's title, the hold hint and the buttons never go; only when those still do
 * not fit does the middle scroll, because a senior may never find what is below.
 */
internal object CallFit {
    const val NO_AVATAR = 1
    const val NO_DETAIL = 2
    const val TITLE_ONLY = 3
    const val MOST = TITLE_ONLY
}
