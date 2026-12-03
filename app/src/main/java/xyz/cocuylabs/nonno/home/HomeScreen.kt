package xyz.cocuylabs.nonno.home

import android.content.Context
import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.delivery.DeliveryLinks
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.ui.ButtonContentPadding
import xyz.cocuylabs.nonno.ui.ButtonLabel
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Navy
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val TileMinHeight = 112.dp
private val LogoPlate = 48.dp

@Composable
fun HomeScreen(
    state: HomeUiState,
    tiles: List<HomeTile>,
    appLabels: Map<String, String>,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onNewApps: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onDialogDismissed: () -> Unit,
    modifier: Modifier = Modifier,
    background: Bitmap? = null,
    classic: Boolean = false,
) {
    Box(modifier = modifier.fillMaxSize()) {
        HomeBackdrop(background)
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HomeClock(now = state.now, onPhoto = background != null)
            val cells =
                homeCells(
                    state,
                    tiles,
                    appLabels,
                    onAppTile,
                    onFamilyTile,
                    onSos,
                    onNewApps,
                    onStorage,
                    onDelivery,
                    onExtraApp,
                    onHelp,
                )
            if (classic) {
                ClassicList(cells)
            } else {
                TileGrid(cells)
            }
        }
    }

    state.dialog?.let { dialog ->
        val (titleRes, messageRes) =
            when (dialog) {
                HomeDialog.MISSING_APP -> R.string.dialog_missing_app_title to R.string.dialog_missing_app_message
            }
        InfoDialog(titleRes, messageRes, onDialogDismissed)
    }
}

@Composable
private fun HomeBackdrop(background: Bitmap?) {
    if (background == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }
    val image = remember(background) { background.asImageBitmap() }
    Image(
        bitmap = image,
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun HomeClock(
    now: LocalDateTime?,
    onPhoto: Boolean,
) {
    if (!onPhoto) {
        ClockHeader(now)
        return
    }
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            ClockHeader(now)
        }
    }
}

@Composable
private fun ClockHeader(now: LocalDateTime?) {
    val context = LocalContext.current
    val locale = currentLocale()
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter =
        remember(locale, is24Hour) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm"), locale)
        }
    // Weekday and calendar date are separate lines so a large font scale cannot
    // leave the day number alone on the next line ("Thursday, December" / "3").
    val weekdayFormatter =
        remember(locale) {
            DateTimeFormatter.ofPattern("EEEE", locale)
        }
    val dateFormatter =
        remember(locale) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMMd"), locale)
        }
    val shown = now ?: remember { LocalDateTime.ofInstant(Date().toInstant(), ZoneId.systemDefault()) }
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = timeFormatter.format(shown),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = weekdayFormatter.format(shown).replaceFirstChar { it.titlecase(locale) },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = dateFormatter.format(shown).replaceFirstChar { it.titlecase(locale) },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

private enum class TileTone { NORMAL, DANGER, WARNING, HELP }

private sealed interface TileMark {
    data class App(
        val packageName: String?,
    ) : TileMark

    data class Drawn(
        val res: Int,
    ) : TileMark
}

private data class HomeCell(
    val label: String,
    val onClick: () -> Unit,
    val mark: TileMark,
    val tone: TileTone,
)

@Composable
private fun homeCells(
    state: HomeUiState,
    tiles: List<HomeTile>,
    appLabels: Map<String, String>,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onNewApps: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
): List<HomeCell> {
    val context = LocalContext.current
    val cells = mutableListOf<HomeCell>()
    if (state.pendingApps > 0) {
        cells +=
            HomeCell(
                stringResource(R.string.apps_banner),
                onNewApps,
                TileMark.Drawn(R.drawable.ic_tile_new),
                TileTone.WARNING,
            )
    }
    cells +=
        HomeCell(
            stringResource(R.string.tile_sos),
            onSos,
            TileMark.Drawn(R.drawable.ic_tile_sos),
            TileTone.DANGER,
        )
    deliveryCell(state, onDelivery)?.let { cells += it }
    tiles.forEach { tile ->
        when (tile) {
            HomeTile.Phone -> {
                cells += appCell(HomeApp.PHONE, R.string.tile_phone, context) { onAppTile(HomeApp.PHONE) }
            }

            HomeTile.Messages -> {
                cells += appCell(HomeApp.MESSAGES, R.string.tile_messages, context) { onAppTile(HomeApp.MESSAGES) }
            }

            HomeTile.Camera -> {
                cells += appCell(HomeApp.CAMERA, R.string.tile_camera, context) { onAppTile(HomeApp.CAMERA) }
            }

            HomeTile.Photos -> {
                cells += appCell(HomeApp.PHOTOS, R.string.tile_photos, context) { onAppTile(HomeApp.PHOTOS) }
            }

            HomeTile.Family -> {
                cells +=
                    HomeCell(
                        stringResource(R.string.tile_family),
                        onFamilyTile,
                        TileMark.Drawn(R.drawable.ic_tile_family),
                        TileTone.NORMAL,
                    )
            }

            is HomeTile.App -> {
                val label = appLabels[tile.packageName] ?: return@forEach
                cells +=
                    HomeCell(
                        label,
                        { onExtraApp(tile.packageName) },
                        TileMark.App(tile.packageName),
                        TileTone.NORMAL,
                    )
            }
        }
    }
    cells +=
        HomeCell(
            stringResource(R.string.tile_storage),
            onStorage,
            TileMark.Drawn(R.drawable.ic_tile_storage),
            TileTone.NORMAL,
        )
    cells +=
        HomeCell(
            stringResource(R.string.home_help_button),
            onHelp,
            TileMark.Drawn(R.drawable.ic_tile_help),
            TileTone.HELP,
        )
    return cells
}

@Composable
private fun appCell(
    app: HomeApp,
    labelRes: Int,
    context: Context,
    onClick: () -> Unit,
): HomeCell =
    HomeCell(
        stringResource(labelRes),
        onClick,
        TileMark.App(remember(app) { HomeLogos.packageName(context, app) }),
        TileTone.NORMAL,
    )

@Composable
private fun deliveryCell(
    state: HomeUiState,
    onDelivery: () -> Unit,
): HomeCell? {
    val open = state.deliveryUntilMillis > System.currentTimeMillis()
    if (!open && state.deliveryStart == DeliveryStart.OFF) return null
    val label =
        if (!open) {
            stringResource(R.string.delivery_home)
        } else {
            val locale = LocalConfiguration.current.locales[0]
            val time = formatDeliveryTime(state.deliveryUntilMillis, locale)
            val soon = state.deliveryUntilMillis - System.currentTimeMillis() <= DeliveryLinks.WARN_BEFORE_MILLIS
            stringResource(if (soon) R.string.delivery_home_ending else R.string.delivery_home_until, time)
        }
    return HomeCell(
        label,
        onDelivery,
        TileMark.Drawn(R.drawable.ic_tile_delivery),
        TileTone.WARNING,
    )
}

@Composable
private fun TileGrid(cells: List<HomeCell>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cells.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { cell ->
                    Tile(cell, Modifier.weight(1f).fillMaxHeight())
                }
                if (row.size == 1) Spacer(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun tileColors(tone: TileTone) =
    when (tone) {
        TileTone.DANGER -> {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            )
        }

        TileTone.WARNING -> {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            )
        }

        TileTone.HELP -> {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
        }

        TileTone.NORMAL -> {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }

@Composable
private fun ClassicList(cells: List<HomeCell>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cells.forEach { cell ->
            Button(
                onClick = cell.onClick,
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                shape = RoundedCornerShape(24.dp),
                colors = tileColors(cell.tone),
                contentPadding = ButtonContentPadding,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Logo(cell.mark, cell.label)
                    ButtonLabel(cell.label, textAlign = TextAlign.Start)
                }
            }
        }
    }
}

@Composable
private fun Tile(
    cell: HomeCell,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = cell.onClick,
        modifier = modifier.heightIn(min = TileMinHeight),
        shape = RoundedCornerShape(24.dp),
        colors = tileColors(cell.tone),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(cell.mark, cell.label)
            Spacer(Modifier.height(8.dp))
            Text(
                cell.label,
                style = MaterialTheme.typography.labelLarge.copy(hyphens = Hyphens.None),
                textAlign = TextAlign.Center,
                softWrap = true,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Logo(
    mark: TileMark,
    label: String,
) {
    val context = LocalContext.current
    val bitmap =
        when (mark) {
            is TileMark.App -> {
                remember(mark.packageName) { mark.packageName?.let { HomeLogos.bitmap(context, it) } }
            }

            is TileMark.Drawn -> {
                null
            }
        }
    Box(
        modifier = Modifier.size(LogoPlate).background(Cream, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit,
                )
            }

            mark is TileMark.Drawn -> {
                Icon(
                    painterResource(mark.res),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = Navy,
                )
            }

            else -> {
                Text(
                    label.take(1).uppercase(),
                    color = Navy,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Composable
private fun InfoDialog(
    titleRes: Int,
    messageRes: Int,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titleRes), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(messageRes), style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = MinTouchTarget)) {
                Text(stringResource(R.string.dialog_close), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}
