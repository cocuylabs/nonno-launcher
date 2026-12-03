package xyz.cocuylabs.nonno.home

import android.content.Context
import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.delivery.DeliveryLinks
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.DeliveryStart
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
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onDialogDismissed: () -> Unit,
    modifier: Modifier = Modifier,
    background: Bitmap? = null,
    classic: Boolean = false,
    classicLayout: StoredHomeTiles = StoredHomeTiles(),
    classicDragLocked: Boolean = true,
    onClassicDrop: (String, ClassicDrop) -> Unit = { _, _ -> },
) {
    Box(modifier = modifier.fillMaxSize()) {
        HomeBackdrop(background)
        if (classic) {
            ClassicColumn(
                state = state,
                layout = classicLayout,
                appLabels = appLabels,
                locked = classicDragLocked,
                onPhoto = background != null,
                onAppTile = onAppTile,
                onFamilyTile = onFamilyTile,
                onSos = onSos,
                onStorage = onStorage,
                onDelivery = onDelivery,
                onExtraApp = onExtraApp,
                onHelp = onHelp,
                onDrop = onClassicDrop,
            )
        } else {
            Column(
                modifier =
                    Modifier
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeClock(now = state.now, onPhoto = background != null)
                TileGrid(
                    homeCells(
                        state,
                        tiles,
                        appLabels,
                        onAppTile,
                        onFamilyTile,
                        onSos,
                        onStorage,
                        onDelivery,
                        onExtraApp,
                        onHelp,
                    ),
                )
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

internal enum class TileTone { NORMAL, DANGER, WARNING, HELP }

internal sealed interface TileMark {
    data class App(
        val packageName: String?,
    ) : TileMark

    data class Drawn(
        val res: Int,
    ) : TileMark
}

internal enum class CellPlace { GRID, DOCK }

internal data class HomeCell(
    val id: String,
    val label: String,
    val onClick: () -> Unit,
    val mark: TileMark,
    val tone: TileTone,
    val place: CellPlace = CellPlace.GRID,
)

@Composable
private fun homeCells(
    state: HomeUiState,
    tiles: List<HomeTile>,
    appLabels: Map<String, String>,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
): List<HomeCell> {
    val context = LocalContext.current
    val cells = mutableListOf<HomeCell>()
    cells +=
        HomeCell(
            "dock:sos",
            stringResource(R.string.tile_sos),
            onSos,
            TileMark.Drawn(R.drawable.ic_tile_sos),
            TileTone.DANGER,
            CellPlace.DOCK,
        )
    deliveryCell(state, onDelivery)?.let { cells += it }
    tiles.forEach { tile ->
        when (tile) {
            HomeTile.Phone -> {
                cells +=
                    appCell(HomeTiles.PHONE, HomeApp.PHONE, R.string.tile_phone, context) { onAppTile(HomeApp.PHONE) }
            }

            HomeTile.Messages -> {
                cells +=
                    appCell(HomeTiles.MESSAGES, HomeApp.MESSAGES, R.string.tile_messages, context) {
                        onAppTile(HomeApp.MESSAGES)
                    }
            }

            HomeTile.Camera -> {
                cells +=
                    appCell(
                        HomeTiles.CAMERA,
                        HomeApp.CAMERA,
                        R.string.tile_camera,
                        context,
                    ) { onAppTile(HomeApp.CAMERA) }
            }

            HomeTile.Photos -> {
                cells +=
                    appCell(
                        HomeTiles.PHOTOS,
                        HomeApp.PHOTOS,
                        R.string.tile_photos,
                        context,
                    ) { onAppTile(HomeApp.PHOTOS) }
            }

            HomeTile.Family -> {
                cells +=
                    HomeCell(
                        HomeTiles.FAMILY,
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
                        HomeTiles.appId(tile.packageName),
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
            "dock:storage",
            stringResource(R.string.tile_storage),
            onStorage,
            TileMark.Drawn(R.drawable.ic_tile_storage),
            TileTone.NORMAL,
            CellPlace.DOCK,
        )
    cells +=
        HomeCell(
            "dock:help",
            stringResource(R.string.home_help_button),
            onHelp,
            TileMark.Drawn(R.drawable.ic_tile_help),
            TileTone.HELP,
            CellPlace.DOCK,
        )
    return cells
}

@Composable
private fun appCell(
    id: String,
    app: HomeApp,
    labelRes: Int,
    context: Context,
    onClick: () -> Unit,
): HomeCell =
    HomeCell(
        id,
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
        "dock:delivery",
        label,
        onDelivery,
        TileMark.Drawn(R.drawable.ic_tile_delivery),
        TileTone.WARNING,
        CellPlace.DOCK,
    )
}

@Composable
private fun ClassicColumn(
    state: HomeUiState,
    layout: StoredHomeTiles,
    appLabels: Map<String, String>,
    locked: Boolean,
    onPhoto: Boolean,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onDrop: (String, ClassicDrop) -> Unit,
) {
    val context = LocalContext.current
    val dock =
        listOfNotNull(
            HomeCell(
                "dock:sos",
                stringResource(R.string.tile_sos),
                onSos,
                TileMark.Drawn(R.drawable.ic_tile_sos),
                TileTone.DANGER,
                CellPlace.DOCK,
            ),
            deliveryCell(state, onDelivery),
            HomeCell(
                "dock:storage",
                stringResource(R.string.tile_storage),
                onStorage,
                TileMark.Drawn(R.drawable.ic_tile_storage),
                TileTone.NORMAL,
                CellPlace.DOCK,
            ),
            HomeCell(
                "dock:help",
                stringResource(R.string.home_help_button),
                onHelp,
                TileMark.Drawn(R.drawable.ic_tile_help),
                TileTone.HELP,
                CellPlace.DOCK,
            ),
        )
    val pages =
        layout.pages.map { page ->
            page.mapNotNull { id ->
                val tile = HomeTiles.toTile(id) ?: return@mapNotNull null
                gridCell(tile, appLabels, context, onAppTile, onFamilyTile, onExtraApp)
            }
        }
    val pinned =
        layout.pinned.mapNotNull { id ->
            val tile = HomeTiles.toTile(id) ?: return@mapNotNull null
            gridCell(tile, appLabels, context, onAppTile, onFamilyTile, onExtraApp)
        }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HomeClock(now = state.now, onPhoto = onPhoto)
        if (!locked) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(R.string.classic_unlocked),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        ClassicBoard(
            pages = pages.ifEmpty { listOf(emptyList()) },
            pinned = pinned,
            dock = dock,
            locked = locked,
            onPhoto = onPhoto,
            onDrop = onDrop,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun gridCell(
    tile: HomeTile,
    appLabels: Map<String, String>,
    context: Context,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onExtraApp: (String) -> Unit,
): HomeCell? =
    when (tile) {
        HomeTile.Phone -> {
            appCell(HomeTiles.PHONE, HomeApp.PHONE, R.string.tile_phone, context) { onAppTile(HomeApp.PHONE) }
        }

        HomeTile.Messages -> {
            appCell(
                HomeTiles.MESSAGES,
                HomeApp.MESSAGES,
                R.string.tile_messages,
                context,
            ) { onAppTile(HomeApp.MESSAGES) }
        }

        HomeTile.Camera -> {
            appCell(HomeTiles.CAMERA, HomeApp.CAMERA, R.string.tile_camera, context) { onAppTile(HomeApp.CAMERA) }
        }

        HomeTile.Photos -> {
            appCell(HomeTiles.PHOTOS, HomeApp.PHOTOS, R.string.tile_photos, context) { onAppTile(HomeApp.PHOTOS) }
        }

        HomeTile.Family -> {
            HomeCell(
                HomeTiles.FAMILY,
                stringResource(R.string.tile_family),
                onFamilyTile,
                TileMark.Drawn(R.drawable.ic_tile_family),
                TileTone.NORMAL,
            )
        }

        is HomeTile.App -> {
            val label = appLabels[tile.packageName] ?: return null
            HomeCell(
                HomeTiles.appId(tile.packageName),
                label,
                { onExtraApp(tile.packageName) },
                TileMark.App(tile.packageName),
                TileTone.NORMAL,
            )
        }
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
internal fun ClassicCell(
    cell: HomeCell,
    onPhoto: Boolean,
    modifier: Modifier = Modifier,
    clicks: Boolean = true,
) {
    Column(
        modifier =
            modifier
                .heightIn(min = MinTouchTarget)
                .then(
                    if (clicks) {
                        Modifier.clickable(onClick = cell.onClick, role = Role.Button)
                    } else {
                        Modifier
                    },
                ).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ClassicMark(cell)
        Spacer(Modifier.height(4.dp))
        Text(
            cell.label,
            modifier =
                if (onPhoto) {
                    Modifier
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                } else {
                    Modifier
                },
            style = MaterialTheme.typography.bodyMedium.copy(hyphens = Hyphens.None),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ClassicMark(cell: HomeCell) {
    val context = LocalContext.current
    val bitmap =
        when (val mark = cell.mark) {
            is TileMark.App -> remember(mark.packageName) { mark.packageName?.let { HomeLogos.bitmap(context, it) } }
            is TileMark.Drawn -> null
        }
    if (bitmap != null) {
        Image(
            bitmap,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            contentScale = ContentScale.Fit,
        )
        return
    }
    val mark = cell.mark
    if (mark is TileMark.Drawn) {
        val (background, tint) =
            when (cell.tone) {
                TileTone.DANGER -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
                TileTone.WARNING -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
                TileTone.HELP -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
                TileTone.NORMAL -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
            }
        Box(
            modifier = Modifier.size(64.dp).background(background, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(mark.res),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = tint,
            )
        }
        return
    }
    Text(
        cell.label.take(1).uppercase(),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge,
    )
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
