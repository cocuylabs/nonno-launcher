package xyz.cocuylabs.nonno.home

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.FitByPriority
import xyz.cocuylabs.nonno.ui.Note
import xyz.cocuylabs.nonno.ui.NoteTone
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.guarded
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.asPhotoPlate

/** What the «Hoy» page shows (plan 025): only what Nonno already has, with no internet. */
internal data class TodayContent(
    /** The app «Noticias» opens, by its name; null when this phone has none Nonno may open. */
    val newsApp: String?,
    /** The next dose of today not taken, «la pastilla de la presión», and its time, «20:00». */
    val dose: Pair<String, String>?,
    val photo: Bitmap?,
    /** This week's card against scams, by its title. */
    val weeklyCard: String?,
)

internal class TodayActions(
    val content: TodayContent,
    /** «Hoy» itself is on; «Noticias» alone also provides this, for its button, without the page. */
    val page: Boolean,
    val onNews: () -> Unit,
    val onPhoto: () -> Unit,
    val onWeeklyCard: () -> Unit,
    /** The basic home's «Hoy» button, which opens the same page as a screen. */
    val onOpen: () -> Unit,
)

/**
 * Provided around the home when «Hoy» is on. The classic home turns it into its first page on the left; the basic
 * home draws a «Hoy» button. Null hides both.
 */
internal val LocalToday = staticCompositionLocalOf<TodayActions?> { null }

/** What «Hoy» leaves out when it does not fit, in order; «Noticias» and today's medicine never go. */
private object TodayFit {
    const val NO_CARD = 1
    const val NO_PHOTO = 2
    const val MOST = NO_PHOTO
}

/**
 * The «Hoy» page: «Noticias» first, then today's medicine, the family photos and the card of the week. It never
 * scrolls if it can help it: the card goes first (it is also in the Dynamic Header and in Help), then the photos.
 */
@Composable
internal fun TodayPage(
    today: TodayActions,
    modifier: Modifier = Modifier,
) {
    val content = today.content
    FitByPriority(modifier, most = TodayFit.MOST, gap = Space.sm, centered = false) { drop ->
        NewsCard(content.newsApp, today.onNews)
        content.dose?.let { (name, time) -> DoseRow(name, time) }
        val photo = content.photo
        if (photo != null && drop < TodayFit.NO_PHOTO) PhotoStrip(photo, today.onPhoto)
        val card = content.weeklyCard
        if (card != null && drop < TodayFit.NO_CARD) {
            Box(Modifier.clickable(onClick = guarded(today.onWeeklyCard), role = Role.Button)) {
                Note(tone = NoteTone.INFO, title = stringResource(R.string.scam_card_week), body = card)
            }
        }
    }
}

@Composable
private fun NewsCard(
    app: String?,
    onNews: () -> Unit,
) {
    val surfaces = LocalNonnoSurfaces.current
    val shape = RoundedCornerShape(Radius.card)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Measure.row)
                .clip(shape)
                .background(surfaces.tone)
                .border(Stroke, surfaces.toneEdge, shape)
                .then(if (app != null) Modifier.clickable(onClick = guarded(onNews), role = Role.Button) else Modifier)
                .padding(horizontal = Space.md, vertical = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        Box(Modifier.size(Measure.medal).background(surfaces.medal, CircleShape), contentAlignment = Alignment.Center) {
            Icon(
                painterResource(R.drawable.ic_tile_news),
                contentDescription = null,
                modifier = Modifier.size(Space.xl),
                tint = surfaces.onMedal,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
            Text(stringResource(R.string.today_news), style = NonnoType.button, color = surfaces.onTone)
            Text(
                if (app !=
                    null
                ) {
                    stringResource(R.string.today_news_opens, app)
                } else {
                    stringResource(R.string.today_news_none)
                },
                style = NonnoType.help,
                color = surfaces.onTone,
            )
        }
    }
}

@Composable
private fun DoseRow(
    name: String,
    time: String,
) {
    val shape = RoundedCornerShape(Radius.card)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Measure.row)
                .border(Stroke, LocalNonnoSurfaces.current.toneEdge, shape)
                .padding(horizontal = Space.md, vertical = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        Icon(
            painterResource(R.drawable.ic_tile_medicine),
            contentDescription = null,
            modifier = Modifier.size(Measure.mark),
            tint = LocalNonnoSurfaces.current.accent,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
            Text(
                name.replaceFirstChar { it.uppercase() },
                style = NonnoType.label,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                stringResource(R.string.today_dose_at, time),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PhotoStrip(
    photo: Bitmap,
    onPhoto: () -> Unit,
) {
    val label = stringResource(R.string.today_photos)
    val image = remember(photo) { photo.asImageBitmap() }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(Measure.row)
                .clip(RoundedCornerShape(Radius.card))
                .clickable(onClick = guarded(onPhoto), role = Role.Button)
                .semantics { contentDescription = label },
    ) {
        Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth())
        Text(
            label,
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurface,
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(Space.xs)
                    .background(MaterialTheme.colorScheme.surface.asPhotoPlate(), RoundedCornerShape(Radius.label))
                    .padding(horizontal = Measure.labelInset, vertical = Stroke),
        )
    }
}

/** The basic home's «Hoy» button opens the same page as a screen, with Volver on top. */
@Composable
internal fun TodayScreen(
    today: TodayActions,
    onBack: () -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = Space.edge, vertical = Space.md),
            verticalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            BackButton(onBack)
            ScreenHeader(stringResource(R.string.today_title))
            TodayPage(today, Modifier.weight(1f).fillMaxWidth())
        }
    }
}
