package xyz.cocuylabs.nonno.ui.features

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.StorageSnapshot
import xyz.cocuylabs.nonno.checkin.summarySample
import xyz.cocuylabs.nonno.clock.DayPart
import xyz.cocuylabs.nonno.family.AccessApp
import xyz.cocuylabs.nonno.family.AccessKind
import xyz.cocuylabs.nonno.home.ClassicCleanSample
import xyz.cocuylabs.nonno.home.ClassicIconsSample
import xyz.cocuylabs.nonno.home.HomeQuietRowSample
import xyz.cocuylabs.nonno.home.HomeTilesSample
import xyz.cocuylabs.nonno.home.PhoneProblem
import xyz.cocuylabs.nonno.home.ToolTileSample
import xyz.cocuylabs.nonno.home.accessNotice
import xyz.cocuylabs.nonno.home.dangerAppNotice
import xyz.cocuylabs.nonno.home.phoneNotices
import xyz.cocuylabs.nonno.scam.MessageResult
import xyz.cocuylabs.nonno.scam.MessageRiskScorer
import xyz.cocuylabs.nonno.scam.weeklyCardNotice
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.ListenButton
import xyz.cocuylabs.nonno.ui.LocalReadAloud
import xyz.cocuylabs.nonno.ui.Note
import xyz.cocuylabs.nonno.ui.NoteTone
import xyz.cocuylabs.nonno.ui.NoticeCard
import xyz.cocuylabs.nonno.ui.ReadAloud
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.LocalSystemFontScale
import xyz.cocuylabs.nonno.ui.theme.NonnoPalette
import xyz.cocuylabs.nonno.ui.theme.NonnoTheme
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.TextSize
import xyz.cocuylabs.nonno.ui.theme.cappedFontScale

// «Así se ve» for each catalog feature (plan 018). Each one draws the feature's real pieces with fixed
// sample data and never reads the phone's state, so a preview cannot break its settings page (rule 6).

@Composable
internal fun HomeModePreview(index: Int) {
    if (index == 0) HomeTilesSample() else ClassicIconsSample()
}

@Composable
internal fun ClassicLockPreview(on: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        ClassicIconsSample()
        PreviewCaption(stringResource(if (on) R.string.classic_lock_short else R.string.example_lock))
    }
}

@Composable
internal fun CleanLookPreview(on: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        ClassicCleanSample(on)
        if (on) PreviewCaption(stringResource(R.string.example_clean_look))
    }
}

@Composable
internal fun TextSizePreview(index: Int) {
    val size = TextSize.entries.getOrElse(index) { TextSize.NORMAL }
    val density = LocalDensity.current
    val surfaces = LocalNonnoSurfaces.current
    // The phone's own size stays under the chosen one, so the sample shows what the person will see.
    val systemScale = LocalSystemFontScale.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, cappedFontScale(systemScale, size.scale)),
    ) {
        NonnoTheme(darkTheme = surfaces.dark, palette = surfaces.palette) { HomeTilesSample() }
    }
}

@Composable
internal fun ThemePreview(index: Int) {
    val surfaces = LocalNonnoSurfaces.current
    val dark =
        when (index) {
            1 -> false
            2 -> true
            else -> isSystemInDarkTheme()
        }
    NonnoTheme(darkTheme = dark, palette = surfaces.palette) { PreviewGround { HomeTilesSample() } }
}

@Composable
internal fun ColorPreview(index: Int) {
    val surfaces = LocalNonnoSurfaces.current
    val palette = NonnoPalette.entries.getOrElse(index) { NonnoPalette.DEFAULT }
    NonnoTheme(darkTheme = surfaces.dark, palette = palette) { HomeTilesSample() }
}

@Composable
internal fun SilencePreview(on: Boolean) {
    Note(
        tone = NoteTone.WARN,
        title = stringResource(R.string.call_title_orange),
        body = stringResource(if (on) R.string.example_silence else R.string.call_warning_orange),
    )
}

/** On, a call from a reported number carries its own warning; off, the same call gets the usual one. */
@Composable
internal fun ReportedPreview(on: Boolean) {
    Note(
        tone = NoteTone.WARN,
        title = stringResource(if (on) R.string.call_title_reported else R.string.call_title_yellow),
        body = stringResource(if (on) R.string.call_warning_reported else R.string.call_warning_yellow),
    )
}

@Composable
internal fun DeliveryStartPreview(index: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        if (index != 2) HomeQuietRowSample(R.string.delivery_home, R.drawable.ic_tile_delivery)
        PreviewCaption(
            stringResource(
                when (index) {
                    1 -> R.string.delivery_options_pin
                    2 -> R.string.delivery_options_off
                    else -> R.string.delivery_options_home
                },
            ),
        )
    }
}

@Composable
internal fun PhoneNoticePreview(
    problem: PhoneProblem,
    on: Boolean,
) {
    val sample =
        phoneNotices(
            listOf(problem),
            storage = StorageSnapshot(freeBytes = SAMPLE_FREE_BYTES, totalBytes = SAMPLE_TOTAL_BYTES),
            onTellHelper = {},
        ).firstOrNull()
    NoticePreview(sample, on)
}

@Composable
internal fun DangerAppNoticePreview(on: Boolean) {
    NoticePreview(dangerAppNotice(listOf("com.gbwhatsapp"), label = { "GBWhatsApp" }) {}, on)
}

@Composable
internal fun RiskyCallNoticePreview(on: Boolean) {
    val notice =
        HeaderNotice(
            HeaderSlot.RISKY_CALL,
            stringResource(R.string.notice_risky_call_title),
            stringResource(R.string.notice_risky_call_status),
            R.drawable.ic_stat_nonno,
            action = stringResource(R.string.notice_risky_call_action),
            onClick = {},
        )
    NoticePreview(notice, on)
}

@Composable
internal fun AccessNoticePreview(on: Boolean) {
    val sample = AccessApp("com.example.helper", "Remote Help", setOf(AccessKind.SCREEN))
    NoticePreview(accessNotice(listOf(sample)) {}, on)
}

/** A notice of the Dynamic Header over sample buttons; it never acts in a preview. */
@Composable
private fun NoticePreview(
    notice: HeaderNotice?,
    on: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        if (on && notice != null) NoticeCard(notice.copy(onClick = null))
        HomeTilesSample()
    }
}

private const val SAMPLE_FREE_BYTES = 700L * 1024L * 1024L
private const val SAMPLE_TOTAL_BYTES = 64L * 1024L * 1024L * 1024L

/** A stand-in for the family photo: the previews never read the real one (rule 6). */
@Composable
private fun SamplePhoto(
    modifier: Modifier,
    shape: androidx.compose.ui.graphics.Shape,
) {
    val surfaces = LocalNonnoSurfaces.current
    Box(
        modifier.clip(shape).background(surfaces.tone).border(Stroke, surfaces.toneEdge, shape),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            androidx.compose.ui.res
                .painterResource(R.drawable.ic_tile_family),
            contentDescription = null,
            tint = surfaces.medal,
            modifier = Modifier.size(Space.xxl),
        )
    }
}

@Composable
internal fun PhotoPlacePreview(index: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        when (index) {
            0 -> {
                PreviewCaption(stringResource(R.string.photo_place_background))
            }

            1 -> {
                SamplePhoto(
                    Modifier.fillMaxWidth().size(height = Space.xxl * 2, width = Space.xxl),
                    RoundedCornerShape(Radius.tile),
                )
            }

            else -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.md),
                ) {
                    SamplePhoto(Modifier.size(Space.xxl + Space.lg), CircleShape)
                    Text("10:42", style = NonnoType.title)
                }
            }
        }
        HomeTilesSample()
    }
}

@Composable
internal fun PhotoLockPreview(on: Boolean) {
    val shape = RoundedCornerShape(Radius.card)
    Box(Modifier.fillMaxWidth().size(height = Space.xxl * 3, width = Space.xxl), contentAlignment = Alignment.Center) {
        if (on) {
            SamplePhoto(Modifier.fillMaxWidth().size(height = Space.xxl * 3, width = Space.xxl), shape)
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .size(
                        height = Space.xxl * 3,
                        width = Space.xxl,
                    ).clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
        Text("10:42", style = NonnoType.title)
    }
}

internal fun paletteOptions(): List<FeatureOption> =
    NonnoPalette.entries.map { palette ->
        FeatureOption(
            when (palette) {
                NonnoPalette.PETROLEO -> R.string.palette_petroleo
                NonnoPalette.MARINO -> R.string.palette_marino
                NonnoPalette.INDIGO -> R.string.palette_indigo
                NonnoPalette.CIRUELA -> R.string.palette_ciruela
                NonnoPalette.CACAO -> R.string.palette_cacao
                NonnoPalette.GRAFITO -> R.string.palette_grafito
            },
        ) { PaletteSample(palette) }
    }

/** A small home button in [palette]: its tone, its border and its medallion, in the current theme. */
@Composable
internal fun PaletteSample(palette: NonnoPalette) {
    val dark = LocalNonnoSurfaces.current.dark
    val shape = RoundedCornerShape(Radius.icon)
    Row(
        modifier =
            Modifier
                .clip(shape)
                .background(if (dark) palette.toneNight else palette.tone)
                .border(Stroke, if (dark) palette.night else palette.full, shape)
                .padding(Space.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        Box(Modifier.size(Space.lg).background(if (dark) palette.night else palette.full, CircleShape))
        Box(
            Modifier
                .size(width = Space.xl, height = Space.xs)
                .background(if (dark) Cream else palette.ink, RoundedCornerShape(Space.xxs)),
        )
    }
}

@Composable
private fun PreviewGround(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.field))
            .background(MaterialTheme.colorScheme.background)
            .padding(Space.sm),
    ) { content() }
}

@Composable
private fun PreviewCaption(text: String) {
    Text(text, style = NonnoType.help, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun WeeklyCardPreview(on: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        if (on) NoticeCard(weeklyCardNotice(0, null))
        HomeTilesSample()
    }
}

@Composable
internal fun SharedMessagePreview(on: Boolean) {
    if (on) {
        MessageResult(
            MessageRiskScorer.score("USPS: your package is on hold. Update your address: usps.com-track.info"),
        )
    } else {
        InfoNote(explanation = stringResource(R.string.shared_messages_off))
    }
}

@Composable
internal fun ReadAloudPreview(choice: Int) {
    androidx.compose.runtime.CompositionLocalProvider(LocalReadAloud provides ReadAloud.entries[choice]) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            MessageResult(MessageRiskScorer.score("Mira este video bit.ly/abc"))
            if (choice == 0) InfoNote(explanation = stringResource(R.string.read_aloud_off_note))
            ListenButton(stringResource(R.string.message_result_orange))
        }
    }
}

@Composable
internal fun DayPartPreview(on: Boolean) {
    val weekday = stringResource(R.string.sample_weekday)
    Text(
        if (on) stringResource(DayPart.AFTERNOON.withWeekday, weekday) else weekday,
        style = NonnoType.label,
        color = LocalNonnoSurfaces.current.accent,
    )
}

@Composable
internal fun TapGuardPreview(choice: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        InfoNote(
            explanation =
                stringResource(
                    if (choice ==
                        0
                    ) {
                        R.string.tap_guard_preview_off
                    } else {
                        R.string.tap_guard_preview_on
                    },
                ),
        )
        HomeTilesSample()
    }
}

@Composable
internal fun CheckInPreview(choice: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        if (choice > 0) {
            NoticeCard(
                HeaderNotice(
                    HeaderSlot.CHECK_IN,
                    stringResource(R.string.checkin_question),
                    null,
                    R.drawable.ic_tile_family,
                    action = stringResource(R.string.checkin_send),
                    onClick = null,
                ),
            )
        }
        HomeTilesSample()
    }
}

@Composable
internal fun SummaryPreview(on: Boolean) {
    if (on) {
        InfoNote(explanation = summarySample())
    } else {
        InfoNote(explanation = stringResource(R.string.summary_off))
    }
}

@Composable
internal fun ChangesPreview(on: Boolean) {
    InfoNote(explanation = stringResource(if (on) R.string.changes_preview else R.string.changes_preview_off))
}

@Composable
internal fun ToolTilePreview(
    tileId: String,
    on: Boolean,
) {
    if (on) ToolTileSample(tileId) else InfoNote(explanation = stringResource(R.string.tools_off_home))
}
