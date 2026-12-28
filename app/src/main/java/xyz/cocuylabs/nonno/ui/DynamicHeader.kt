package xyz.cocuylabs.nonno.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

/** Something the person must know now, shown in the Dynamic Header. [slot] fixes its priority (`INTEGRATION.md` §1). */
internal data class HeaderNotice(
    val slot: HeaderSlot,
    val title: String,
    val status: String?,
    @param:DrawableRes val mark: Int,
    /** The button that fixes it («Activar el sonido»). A problem the person cannot fix has none. */
    val action: String? = null,
    /** Null when tapping does nothing: the notice is then words only, not a button. */
    val onClick: (() -> Unit)?,
)

/** Notices never stack: of every notice that applies, only the one with the highest priority shows. */
internal fun topNotice(notices: List<HeaderNotice>): HeaderNotice? = notices.minByOrNull { it.slot.ordinal }

/**
 * The Dynamic Header: the top of both homes at one height (JC, 2026-12-28). Without a notice it shows [clock]. With one,
 * the notice takes the clock's place under a one-line [shortTime], so the grid under it never moves. The clock and the
 * notices with fixed words are laid out unseen in the same box, so the height is the same with or without a notice;
 * only a taller one (a long medicine or app name at the largest text) makes it grow, and text is never cut.
 */
@Composable
internal fun DynamicHeader(
    notice: HeaderNotice?,
    shortTime: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    clock: @Composable () -> Unit,
) {
    // Every notice whose words are fixed, laid out unseen: the tallest sets the height. A medicine or app name can
    // still be longer; then the header grows rather than cut the name.
    val reserves =
        listOf(
            R.string.notice_silent_title to R.string.notice_silent_action,
            R.string.notice_airplane_title to R.string.notice_airplane_action,
            R.string.notice_protection_title to R.string.apps_tell,
            R.string.notice_risky_call_title to R.string.notice_risky_call_action,
            R.string.notice_internet_title to R.string.notice_internet_action,
            R.string.notice_storage_title to R.string.notice_storage_action,
        ).map { (title, action) ->
            HeaderNotice(
                HeaderSlot.SILENT,
                stringResource(title),
                null,
                R.drawable.ic_band_silent,
                action = stringResource(action),
                onClick = null,
            )
        }
    Box(modifier.fillMaxWidth()) {
        Box(if (notice == null) Modifier else Modifier.unseen()) { clock() }
        reserves.forEach { HeaderWithNotice(it, shortTime, Modifier.unseen()) }
        if (notice != null) HeaderWithNotice(notice, shortTime)
    }
}

@Composable
private fun HeaderWithNotice(
    notice: HeaderNotice,
    shortTime: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xxs),
    ) {
        shortTime()
        NoticeCard(notice)
    }
}

/** Laid out for its size only: not drawn, not read by TalkBack, and taps go through to nothing. */
private fun Modifier.unseen(): Modifier =
    alpha(0f).clearAndSetSemantics {}.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }

/**
 * A notice of the Dynamic Header: amber tint, neutral border, the amber mark, the title, and the button that fixes it.
 * With a button, the status line is read by TalkBack only, so the notice fits the clock's place.
 */
@Composable
internal fun NoticeCard(
    notice: HeaderNotice,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    val shape = RoundedCornerShape(Radius.tile)
    val content: @Composable () -> Unit = { NoticeContent(notice) }
    val onClick = notice.onClick
    if (onClick != null) {
        Button(
            onClick = guarded(onClick),
            modifier = modifier.fillMaxWidth().heightIn(min = Measure.row),
            shape = shape,
            colors = ButtonDefaults.buttonColors(containerColor = surfaces.warning, contentColor = surfaces.onWarning),
            border = BorderStroke(Stroke, surfaces.edge),
            contentPadding = PaddingValues(Space.md),
        ) { content() }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth().heightIn(min = Measure.row),
            shape = shape,
            color = surfaces.warning,
            contentColor = surfaces.onWarning,
            border = BorderStroke(Stroke, surfaces.edge),
        ) { Box(Modifier.padding(Space.md)) { content() } }
    }
}

@Composable
private fun NoticeContent(notice: HeaderNotice) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            Box(
                Modifier.size(Measure.medal).background(MaterialTheme.colorScheme.tertiary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(notice.mark),
                    contentDescription = null,
                    modifier = Modifier.size(Space.xl),
                    tint = MaterialTheme.colorScheme.onTertiary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                val status = notice.status
                Text(
                    notice.title,
                    style = NonnoType.button.copy(hyphens = Hyphens.None),
                    modifier =
                        if (status != null && notice.action != null) {
                            Modifier.semantics { contentDescription = "${notice.title}. $status" }
                        } else {
                            Modifier
                        },
                )
                if (status != null && notice.action == null) {
                    Text(status, style = NonnoType.help.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
        if (notice.action != null) {
            Box(
                Modifier
                    .heightIn(min = Measure.touch)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = Space.lg, vertical = Space.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(notice.action, style = NonnoType.button, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
