package xyz.cocuylabs.nonno.home

import android.content.Context
import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.delivery.DeliveryLinks
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.ui.RaisedDialogSurface
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Navy
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val TileMinHeight = 112.dp
private val LogoPlate = Space.xxl

/** Keeps a name on whole words. A word that does not fit narrows the grid instead. */
private val unbrokenWords =
    LineBreak(
        strategy = LineBreak.Strategy.Simple,
        strictness = LineBreak.Strictness.Default,
        wordBreak = LineBreak.WordBreak.Phrase,
    )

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
    classicDragLocked: Boolean = false,
    fixedLayout: FixedLayout = FixedLayout.LINE_4,
    pageLayout: FixedLayout = FixedLayout.GRID_4,
    onClassicDrop: (String, ClassicDrop) -> Unit = { _, _ -> },
    onAddPage: (Int) -> Unit = {},
    onRemovePage: (Int) -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize()) {
        HomeBackdrop(background)
        if (classic) {
            ClassicColumn(
                state = state,
                layout = classicLayout,
                appLabels = appLabels,
                locked = classicDragLocked,
                fixedLayout = fixedLayout,
                pageLayout = pageLayout,
                onPhoto = background != null,
                onAppTile = onAppTile,
                onFamilyTile = onFamilyTile,
                onSos = onSos,
                onStorage = onStorage,
                onDelivery = onDelivery,
                onExtraApp = onExtraApp,
                onHelp = onHelp,
                onDrop = onClassicDrop,
                onAddPage = onAddPage,
                onRemovePage = onRemovePage,
            )
        } else {
            Column(
                modifier =
                    Modifier
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Space.md, vertical = Space.sm),
                verticalArrangement = Arrangement.spacedBy(Space.md),
            ) {
                HomeClock(now = state.now, onPhoto = background != null)
                TileGrid(
                    tiles.mapNotNull { tile ->
                        gridCell(
                            tile,
                            state,
                            appLabels,
                            context = LocalContext.current,
                            onAppTile,
                            onFamilyTile,
                            onSos,
                            onStorage,
                            onDelivery,
                            onExtraApp,
                            onHelp,
                        )
                    },
                )
                if (tiles.none { it is HomeTile.Help }) {
                    HelpDoor(onHelp)
                }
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
        shape = RoundedCornerShape(Radius.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.padding(horizontal = Space.sm, vertical = Space.xs)) {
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

internal data class HomeCell(
    val id: String,
    val label: String,
    val onClick: () -> Unit,
    val mark: TileMark,
    val tone: TileTone,
)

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
        HomeTiles.DELIVERY,
        label,
        onDelivery,
        TileMark.Drawn(R.drawable.ic_tile_delivery),
        TileTone.WARNING,
    )
}

@Composable
private fun ClassicColumn(
    state: HomeUiState,
    layout: StoredHomeTiles,
    appLabels: Map<String, String>,
    locked: Boolean,
    fixedLayout: FixedLayout,
    pageLayout: FixedLayout,
    onPhoto: Boolean,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onDrop: (String, ClassicDrop) -> Unit,
    onAddPage: (Int) -> Unit,
    onRemovePage: (Int) -> Unit,
) {
    val context = LocalContext.current
    val pages =
        layout.pages.map { page ->
            page.mapNotNull { id ->
                val tile = HomeTiles.toTile(id) ?: return@mapNotNull null
                gridCell(
                    tile,
                    state,
                    appLabels,
                    context,
                    onAppTile,
                    onFamilyTile,
                    onSos,
                    onStorage,
                    onDelivery,
                    onExtraApp,
                    onHelp,
                )
            }
        }
    val pinned =
        layout.pinned.mapNotNull { id ->
            val tile = HomeTiles.toTile(id) ?: return@mapNotNull null
            gridCell(
                tile,
                state,
                appLabels,
                context,
                onAppTile,
                onFamilyTile,
                onSos,
                onStorage,
                onDelivery,
                onExtraApp,
                onHelp,
            )
        }
    val shown = pages.ifEmpty { listOf(emptyList()) }
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = Space.md, vertical = Space.sm),
    ) {
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val width = maxWidth.value
        val inset = if (onPhoto) 12f else 0f
        val pageColumns =
            shown.map { page ->
                visibleColumns(
                    width,
                    scale,
                    pageLayout.columns,
                    page.map { it.label },
                    textInsetDp = inset,
                )
            }
        val gridRows =
            shown.indices
                .maxOfOrNull { index -> classicRowCount(shown[index].size, pageColumns[index]) }
                ?.coerceAtLeast(1) ?: 1
        val rowHeight = (ICON_PREFERRED_DP + 24f + CLASSIC_LINE_SP * scale * 2f).dp
        val gridHeight = rowHeight * gridRows + Space.xs * (gridRows - 1)
        val pinColumns =
            visibleColumns(
                width,
                scale,
                fixedLayout.columns,
                pinned.map { it.label },
                textInsetDp = inset,
            )
        val pinRows = if (pinned.isEmpty()) 0 else classicRowCount(pinned.size, pinColumns)
        val pinBlock =
            if (pinRows == 0) {
                0.dp
            } else {
                Space.sm + rowHeight * pinRows + Space.xs * (pinRows - 1)
            }
        val dots = if (shown.size > 1) MinTouchTarget + Space.xs else 0.dp
        val helpBlock = if (HomeTiles.HELP !in layout.order) MinTouchTarget + Space.sm else 0.dp
        val clockGuess = with(LocalDensity.current) { 64.sp.toDp() + 36.sp.toDp() * 2 }
        // Space.lg is slack. The guess runs a little short of the real dock, and a
        // shortfall keeps the pinned names sliced off the bottom instead of scrolling.
        val natural = clockGuess + Space.sm + gridHeight + dots + pinBlock + helpBlock + Space.lg
        // The dock stays at the bottom when the clock and every icon fit.
        // When they do not, the whole screen scrolls so a button is never sliced in half.
        // A pinned row that only reserves the 56 dp minimum still slices the name, so a
        // dock always joins the scroll on a short screen.
        val scroll = natural > maxHeight || (pinRows > 0 && maxHeight < 720.dp)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier.fillMaxHeight()),
            verticalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            HomeClock(now = state.now, onPhoto = onPhoto)
            ClassicBoard(
                pages = shown,
                pinned = pinned,
                locked = locked,
                fixedLayout = fixedLayout,
                pageLayout = pageLayout,
                onPhoto = onPhoto,
                onDrop = onDrop,
                onAddPage = onAddPage,
                onRemovePage = onRemovePage,
                pagerHeight = if (scroll) gridHeight else null,
                modifier = if (scroll) Modifier.fillMaxWidth() else Modifier.weight(1f),
            )
            if (HomeTiles.HELP !in layout.order) {
                HelpDoor(onHelp)
            }
        }
    }
}

@Composable
private fun HelpDoor(onHelp: () -> Unit) {
    OutlinedButton(
        onClick = onHelp,
        modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
    ) {
        Text(
            stringResource(R.string.home_help_button),
            style = MaterialTheme.typography.labelLarge.copy(hyphens = Hyphens.None),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun gridCell(
    tile: HomeTile,
    state: HomeUiState,
    appLabels: Map<String, String>,
    context: Context,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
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

        HomeTile.Sos -> {
            HomeCell(
                HomeTiles.SOS,
                stringResource(R.string.tile_sos),
                onSos,
                TileMark.Drawn(R.drawable.ic_tile_sos),
                TileTone.DANGER,
            )
        }

        HomeTile.Delivery -> {
            deliveryCell(state, onDelivery)
        }

        HomeTile.Storage -> {
            HomeCell(
                HomeTiles.STORAGE,
                stringResource(R.string.tile_storage),
                onStorage,
                TileMark.Drawn(R.drawable.ic_tile_storage),
                TileTone.NORMAL,
            )
        }

        HomeTile.Help -> {
            HomeCell(
                HomeTiles.HELP,
                stringResource(R.string.home_help_button),
                onHelp,
                TileMark.Drawn(R.drawable.ic_tile_help),
                TileTone.HELP,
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
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns =
            visibleColumns(
                availableWidthDp = maxWidth.value,
                fontScale = LocalDensity.current.fontScale,
                chosenColumns = 2,
                names = cells.map { it.label },
                fontSizeSp = BASIC_FONT_SP,
                textInsetDp = 16f,
            )
        Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            cells.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Space.xs),
                ) {
                    row.forEach { cell ->
                        Tile(cell, Modifier.weight(1f).fillMaxHeight())
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f).fillMaxHeight()) }
                }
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
    iconSize: Dp = ICON_PREFERRED_DP.dp,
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
                ).padding(vertical = Space.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        ClassicMark(cell, iconSize)
        Spacer(Modifier.height(Space.xxs))
        Text(
            cell.label,
            modifier =
                if (onPhoto) {
                    Modifier
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Space.xs))
                        .padding(horizontal = 6.dp, vertical = Stroke)
                } else {
                    Modifier
                },
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    hyphens = Hyphens.None,
                    lineBreak = unbrokenWords,
                ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            softWrap = true,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun ClassicMark(
    cell: HomeCell,
    iconSize: Dp,
) {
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
            modifier = Modifier.size(iconSize),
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
            modifier = Modifier.size(iconSize).background(background, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(mark.res),
                contentDescription = null,
                modifier = Modifier.size(iconSize * 36f / ICON_PREFERRED_DP),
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
        shape = RoundedCornerShape(Radius.card),
        colors = tileColors(cell.tone),
        contentPadding = PaddingValues(horizontal = Space.xs, vertical = Space.xs),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(cell.mark, cell.label)
            Spacer(Modifier.height(Space.xs))
            Text(
                cell.label,
                style =
                    MaterialTheme.typography.labelLarge.copy(
                        hyphens = Hyphens.None,
                        lineBreak = unbrokenWords,
                    ),
                textAlign = TextAlign.Center,
                softWrap = true,
                maxLines = 2,
                overflow = TextOverflow.Clip,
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
        modifier = Modifier.size(LogoPlate).background(Cream, RoundedCornerShape(Radius.icon)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(Space.xl),
                    contentScale = ContentScale.Fit,
                )
            }

            mark is TileMark.Drawn -> {
                Icon(
                    painterResource(mark.res),
                    contentDescription = null,
                    modifier = Modifier.size(Space.xl),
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
    Dialog(onDismissRequest = onDismiss) {
        RaisedDialogSurface(Modifier.padding(Space.lg)) {
            Column(
                modifier = Modifier.padding(Space.lg),
                verticalArrangement = Arrangement.spacedBy(Space.md),
            ) {
                Text(stringResource(titleRes), style = NonnoType.title)
                Text(stringResource(messageRes), style = NonnoType.body)
                WideButton(stringResource(R.string.dialog_close), onDismiss)
            }
        }
    }
}
