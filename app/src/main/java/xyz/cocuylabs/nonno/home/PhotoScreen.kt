package xyz.cocuylabs.nonno.home

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.ConfirmRemove
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.OptionGroup
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Plan 021, D5 and D6: the family photo full screen, with Volver fixed on top (rule 2). It opens on today's
 * photo; with more than one, «Anterior» and «Siguiente» are always there (no swipe needed, rule 12). The home
 * photo moving on at midnight does not change what the person is looking at here.
 */
@Composable
internal fun PhotoScreen(
    background: HomeBackground,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val names by background.names.collectAsState()
    val today by background.shown.collectAsState()
    var index by rememberSaveable { mutableIntStateOf(today.coerceAtLeast(0)) }
    val count = names.size
    val place = if (index in names.indices) index else 0
    val name = names.getOrNull(place)
    val photo by produceState<PhotoLoad>(PhotoLoad.Loading, name) {
        value =
            withContext(Dispatchers.IO) {
                background.load(place)?.let { PhotoLoad.Ready(it) } ?: PhotoLoad.Gone
            }
    }
    NonnoScreen(modifier, onBack = onBack) {
        if (count > 1) {
            Text(
                stringResource(R.string.photos_position, place + 1, count),
                style = NonnoType.label,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                WideButton(
                    stringResource(R.string.photos_previous),
                    { index = PhotoCarousel.previous(place, count) },
                    Modifier.weight(1f),
                    filled = false,
                )
                WideButton(
                    stringResource(R.string.photos_next),
                    { index = PhotoCarousel.next(place, count) },
                    Modifier.weight(1f),
                    filled = false,
                )
            }
        }
        when (val shown = photo) {
            PhotoLoad.Loading -> {}

            PhotoLoad.Gone -> {
                Text(stringResource(R.string.photo_gone), style = NonnoType.body)
            }

            is PhotoLoad.Ready -> {
                val image = remember(shown.bitmap) { shown.bitmap.asImageBitmap() }
                Image(
                    image,
                    contentDescription =
                        if (count > 1) {
                            stringResource(R.string.photos_position, place + 1, count)
                        } else {
                            stringResource(R.string.photo_description)
                        },
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                )
            }
        }
    }
}

/** The helper's list behind the PIN: add, move up or down, remove with a confirmation (plan 021, D6). */
@Composable
internal fun PhotosEditScreen(
    background: HomeBackground,
    onAdd: (Uri) -> Boolean,
    onMove: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val names by background.names.collectAsState()
    val today by background.shown.collectAsState()
    var failed by remember { mutableStateOf(false) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) failed = !onAdd(uri)
        }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.photos_title))
        InfoNote(explanation = stringResource(R.string.photos_body))
        names.forEachIndexed { index, name ->
            OptionGroup {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.md),
                ) {
                    Thumbnail(background, index, name)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.photos_item, index + 1), style = NonnoType.label)
                        if (index == today) {
                            Text(
                                stringResource(R.string.photos_today),
                                style = NonnoType.help,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                    if (index > 0) {
                        WideButton(
                            stringResource(R.string.tiles_up),
                            { onMove(index, -1) },
                            Modifier.weight(1f),
                            filled = false,
                        )
                    }
                    if (index < names.lastIndex) {
                        WideButton(
                            stringResource(R.string.tiles_down),
                            { onMove(index, 1) },
                            Modifier.weight(1f),
                            filled = false,
                        )
                    }
                }
                ConfirmRemove(
                    stringResource(R.string.photos_remove, index + 1),
                    stringResource(R.string.photos_remove_question),
                ) { onRemove(index) }
            }
        }
        if (names.size < PhotoCarousel.MAX) {
            ActionRow(stringResource(if (names.isEmpty()) R.string.photo_choose else R.string.photos_add)) {
                failed = false
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        } else {
            Text(stringResource(R.string.photos_full), style = NonnoType.body)
        }
        if (failed) {
            Text(
                stringResource(R.string.photo_failed),
                style = NonnoType.body,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/** A small copy for the list, decoded off the screen's thread; a broken file shows nothing (rule 6). */
@Composable
private fun Thumbnail(
    background: HomeBackground,
    index: Int,
    name: String,
) {
    val small by produceState<Bitmap?>(null, name) {
        value = withContext(Dispatchers.IO) { background.load(index, THUMB_EDGE) }
    }
    val shape = RoundedCornerShape(Radius.icon)
    small?.let { bitmap ->
        val image = remember(bitmap) { bitmap.asImageBitmap() }
        Image(
            image,
            contentDescription = null,
            modifier = Modifier.size(Measure.key).clip(shape),
            contentScale = ContentScale.Crop,
        )
    }
}

private sealed interface PhotoLoad {
    data object Loading : PhotoLoad

    data object Gone : PhotoLoad

    data class Ready(
        val bitmap: Bitmap,
    ) : PhotoLoad
}

private const val THUMB_EDGE = 216
