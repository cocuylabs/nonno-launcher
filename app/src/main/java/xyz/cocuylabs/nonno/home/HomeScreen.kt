package xyz.cocuylabs.nonno.home

import android.content.Context
import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.clock.DayPart
import xyz.cocuylabs.nonno.clock.LocalDayPart
import xyz.cocuylabs.nonno.delivery.DeliveryLinks
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.magnifier.MagnifierActivity
import xyz.cocuylabs.nonno.ui.Chevron
import xyz.cocuylabs.nonno.ui.ChevronFacing
import xyz.cocuylabs.nonno.ui.DynamicHeader
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.NonnoSheet
import xyz.cocuylabs.nonno.ui.SheetKind
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
import xyz.cocuylabs.nonno.ui.guarded
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Navy
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.StrokePhoto
import xyz.cocuylabs.nonno.ui.theme.UxFlags
import xyz.cocuylabs.nonno.ui.theme.asPhotoPlate
import xyz.cocuylabs.nonno.ui.topNotice
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val QuietMark = Measure.quietMark

/** Padding on both sides of a tile name plus the 2 dp border. */
private const val TILE_TEXT_INSET_DP = 36f

/** Keeps a name on whole words. A word that does not fit narrows the grid instead. */
private val unbrokenWords =
    LineBreak(
        strategy = LineBreak.Strategy.Simple,
        strictness = LineBreak.Strictness.Default,
        wordBreak = LineBreak.WordBreak.Phrase,
    )

@Composable
internal fun HomeScreen(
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
    onFavorites: () -> Unit,
    onScamCheck: () -> Unit,
    modifier: Modifier = Modifier,
    background: Bitmap? = null,
    classic: Boolean = false,
    classicLayout: StoredHomeTiles = StoredHomeTiles(),
    classicDragLocked: Boolean = false,
    cleanLook: Boolean = false,
    today: TodayActions? = null,
    fixedLayout: FixedLayout = FixedLayout.LINE_4,
    pageLayout: Int = PageColumns.FOUR.count,
    onClassicDrop: (String, ClassicDrop) -> Unit = { _, _ -> },
    onAddPage: (Int) -> Unit = {},
    onClassicOverflow: (Int) -> Unit = {},
    onRemovePage: (Int) -> Unit = {},
    onDiscardEmptyTail: () -> Unit = {},
    onClassicFit: (ClassicFit) -> Unit = {},
    classicEdit: ClassicEditActions? = null,
    noticeToggles: PhoneNoticeToggles = PhoneNoticeToggles(),
    photoPlace: PhotoPlace = PhotoPlace.BACKGROUND,
    onOpenPhoto: () -> Unit = {},
    // Notices other features bring to the Dynamic Header, such as a medicine due now; it still shows one at a time.
    extraNotices: List<HeaderNotice> = emptyList(),
    dayPart: Boolean = false,
    // Writes to the paired helper; null without one, so a notice never offers a button that cannot work.
    onTellHelper: ((String) -> Unit)? = null,
) {
    val reading by rememberPhoneReading()
    val protectionMessage = stringResource(R.string.notice_protection_message)
    val health =
        phoneNotices(
            PhoneHealth.problems(reading, noticeToggles),
            storage = reading.storage,
            onTellHelper = onTellHelper?.let { tell -> { tell(protectionMessage) } },
            onStorage = onStorage,
        ) + extraNotices
    val place = if (classic) photoPlace.inClassic() else photoPlace
    val behind = background.takeIf { place == PhotoPlace.BACKGROUND }
    val photo = background?.takeIf { place != PhotoPlace.BACKGROUND }
    CompositionLocalProvider(
        LocalDayPart provides dayPart,
        LocalCleanLook provides (classic && cleanLook),
        LocalToday provides today,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            HomeBackdrop(behind)
            if (classic) {
                ClassicColumn(
                    state = state,
                    layout = classicLayout,
                    appLabels = appLabels,
                    locked = classicDragLocked,
                    fixedLayout = fixedLayout,
                    pageColumns = pageLayout,
                    onPhoto = behind != null,
                    photo = photo,
                    onOpenPhoto = onOpenPhoto,
                    onAppTile = onAppTile,
                    onFamilyTile = onFamilyTile,
                    onSos = onSos,
                    onStorage = onStorage,
                    onDelivery = onDelivery,
                    onExtraApp = onExtraApp,
                    onHelp = onHelp,
                    onFavorites = onFavorites,
                    onScamCheck = onScamCheck,
                    onDrop = onClassicDrop,
                    onAddPage = onAddPage,
                    onOverflow = onClassicOverflow,
                    onRemovePage = onRemovePage,
                    onDiscardEmptyTail = onDiscardEmptyTail,
                    onFit = onClassicFit,
                    edit = classicEdit,
                    health = health,
                )
            } else {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(horizontal = Space.md, vertical = Space.sm),
                    verticalArrangement = Arrangement.spacedBy(Space.md),
                ) {
                    DynamicHeader(
                        notice = topNotice(health),
                        shortTime = { ShortTime(state.now, onPhoto = behind != null) },
                    ) {
                        if (place == PhotoPlace.FRAME && photo != null) {
                            PhotoFrame(photo, onOpenPhoto) {
                                HomeClock(now = state.now, onPhoto = true, compact = true)
                            }
                        } else {
                            HomeClock(
                                now = state.now,
                                onPhoto = behind != null,
                                compact = false,
                                photo = photo,
                                onOpenPhoto = onOpenPhoto,
                            )
                        }
                    }
                    val cells =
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
                                onFavorites,
                                onScamCheck,
                            )
                        }
                    BasicHome(
                        cells = if (place == PhotoPlace.FRAME && photo != null) cells.framed() else cells,
                        showHelpDoor = tiles.none { it is HomeTile.Help },
                        onPhoto = behind != null,
                        onHelp = onHelp,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    )
                }
            }
        }

        state.dialog?.let { dialog ->
            val (titleRes, messageRes) =
                when (dialog) {
                    HomeDialog.MISSING_APP -> R.string.dialog_missing_app_title to R.string.dialog_missing_app_message
                }
            NonnoSheet(
                title = stringResource(titleRes),
                onClose = onDialogDismissed,
                closeLabel = stringResource(R.string.dialog_close),
                kind = SheetKind.DIALOG,
                closeOnScrim = false,
            ) {
                Text(stringResource(messageRes), style = NonnoType.body)
            }
        }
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
    compact: Boolean,
    photo: Bitmap? = null,
    onOpenPhoto: () -> Unit = {},
) {
    if (photo != null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.md)) {
            PhotoCircle(photo, onOpenPhoto)
            Box(Modifier.weight(1f)) { ClockHeader(now, compact = true) }
        }
        return
    }
    if (!onPhoto) {
        ClockHeader(now, compact)
        return
    }
    Surface(
        color = MaterialTheme.colorScheme.background.asPhotoPlate(),
        shape = RoundedCornerShape(Radius.card),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.padding(horizontal = Space.sm, vertical = Space.xs)) {
            ClockHeader(now, compact)
        }
    }
}

@Composable
private fun ClockHeader(
    now: LocalDateTime?,
    compact: Boolean,
) {
    val context = LocalContext.current
    val locale = currentLocale()
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter =
        remember(locale, is24Hour) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm"), locale)
        }
    val weekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE", locale) }
    val dateFormatter =
        remember(locale) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMMd"), locale)
        }
    val shown = now ?: remember { LocalDateTime.ofInstant(Date().toInstant(), ZoneId.systemDefault()) }
    val timeText = timeFormatter.format(shown)
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = Space.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val fit = clockThatFits(timeText, maxWidth, if (compact) NonnoType.clockCompact else NonnoType.clock)
            Text(
                text = timeText,
                style = fit.style,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = if (fit.oneLine) 1 else Int.MAX_VALUE,
                softWrap = !fit.oneLine,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        val weekday = weekdayFormatter.format(shown).replaceFirstChar { it.titlecase(locale) }
        Text(
            text = if (LocalDayPart.current) stringResource(DayPart.of(shown.hour).withWeekday, weekday) else weekday,
            style = NonnoType.label.copy(hyphens = Hyphens.None),
            color = LocalNonnoSurfaces.current.accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = keepDayTogether(dateFormatter.format(shown)),
            style =
                NonnoType.body.copy(
                    lineHeight = NonnoType.help.lineHeight,
                    hyphens = Hyphens.None,
                    lineBreak = LineBreak.Heading,
                ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** The time and the weekday on one line («1:18 p. m. · Lunes»), above a notice of the Dynamic Header. */
@Composable
private fun ShortTime(
    now: LocalDateTime?,
    onPhoto: Boolean,
) {
    val context = LocalContext.current
    val locale = currentLocale()
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter =
        remember(locale, is24Hour) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm"), locale)
        }
    val weekdayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE", locale) }
    val shown = now ?: remember { LocalDateTime.ofInstant(Date().toInstant(), ZoneId.systemDefault()) }
    val weekday = weekdayFormatter.format(shown).replaceFirstChar { it.titlecase(locale) }
    val accent = LocalNonnoSurfaces.current.accent
    val line =
        buildAnnotatedString {
            append(timeFormatter.format(shown))
            withStyle(SpanStyle(color = accent)) { append(" · $weekday") }
        }
    val text: @Composable () -> Unit = {
        Text(
            line,
            style = NonnoType.button.copy(hyphens = Hyphens.None),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
    }
    if (!onPhoto) {
        text()
        return
    }
    Surface(color = MaterialTheme.colorScheme.background.asPhotoPlate(), shape = RoundedCornerShape(Radius.card)) {
        Box(Modifier.padding(horizontal = Space.sm, vertical = Space.xxs)) { text() }
    }
}

/**
 * Keeps the day number with its month at large text sizes, so it never dangles alone on a
 * line. "Terça-feira, 8 de dezembro" may break only after the comma; "mardi 8 décembre"
 * only before the number.
 */
private fun keepDayTogether(date: String): String {
    val split = date.indexOf(", ")
    if (split >= 0) return date.substring(0, split + 2) + date.substring(split + 2).replace(' ', NO_BREAK)
    return date
        .replace(Regex("""(\d\.?) """), "$1$NO_BREAK")
        .replace(Regex(""" (\d+\.?)$"""), "$NO_BREAK$1")
}

private const val NO_BREAK = '\u00A0'

private class ClockFit(
    val style: TextStyle,
    val oneLine: Boolean,
)

/**
 * Largest one-line time that fits, up to the style's own size. Wide hours such as 12:59 PM
 * shrink instead of being cut; if even the floor is too wide, the time wraps instead.
 */
@Composable
private fun clockThatFits(
    text: String,
    maxWidth: Dp,
    base: TextStyle,
): ClockFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val windowHeightPx = LocalWindowInfo.current.containerSize.height
    return remember(text, maxWidth, base, density, windowHeightPx) {
        val maxPx = with(density) { maxWidth.toPx() }
        val ratio = base.lineHeight.value / base.fontSize.value
        // The tiles below hold Phone and SOS: the clock never takes more than a slice of the height.
        val tallest = if (windowHeightPx > 0) windowHeightPx * CLOCK_MAX_HEIGHT_SHARE else Float.MAX_VALUE
        val perSp = with(density) { ratio.sp.toPx() }
        val ceiling = minOf(base.fontSize.value, tallest / perSp).coerceAtLeast(CLOCK_FLOOR_SP)

        fun styled(size: Float) = base.copy(fontSize = size.sp, lineHeight = (size * ratio).sp)

        fun fits(size: Float) =
            measurer.measure(text = text, style = styled(size), maxLines = 1, softWrap = false).size.width <= maxPx
        when {
            fits(ceiling) -> {
                ClockFit(styled(ceiling), oneLine = true)
            }

            !fits(CLOCK_FLOOR_SP) -> {
                ClockFit(styled(CLOCK_FLOOR_SP), oneLine = false)
            }

            else -> {
                var low = CLOCK_FLOOR_SP
                var high = ceiling
                repeat(CLOCK_SEARCH_STEPS) {
                    val mid = (low + high) / 2f
                    if (fits(mid)) low = mid else high = mid
                }
                ClockFit(styled(low), oneLine = true)
            }
        }
    }
}

private const val CLOCK_FLOOR_SP = 32f
private const val CLOCK_SEARCH_STEPS = 7
private const val CLOCK_MAX_HEIGHT_SHARE = 0.18f

@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

internal enum class TileTone { NORMAL, ACTION, DANGER, WARNING, HELP, QUIET }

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
    val weight: TileWeight = TileWeight.HALF,
    val status: String? = null,
)

@Composable
private fun appCell(
    id: String,
    app: HomeApp,
    labelRes: Int,
    context: Context,
    onClick: () -> Unit,
): HomeCell {
    val packageName = remember(app) { HomeLogos.packageName(context, app) }
    // With Nonno as the phone app (plan 003), the app behind Phone is Nonno itself: its shield would stand where the
    // person looks for a phone, so the button draws the phone instead (seen on a Xiaomi, 2026-12-28).
    val mark =
        if (packageName == context.packageName) {
            TileMark.Drawn(R.drawable.ic_call_phone)
        } else {
            TileMark.App(packageName)
        }
    return HomeCell(
        id,
        stringResource(labelRes),
        onClick,
        mark,
        if (app == HomeApp.PHONE) TileTone.ACTION else TileTone.NORMAL,
    )
}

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
    pageColumns: Int,
    onPhoto: Boolean,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onFavorites: () -> Unit,
    onScamCheck: () -> Unit,
    onDrop: (String, ClassicDrop) -> Unit,
    onAddPage: (Int) -> Unit,
    onOverflow: (Int) -> Unit,
    onRemovePage: (Int) -> Unit,
    onDiscardEmptyTail: () -> Unit,
    onFit: (ClassicFit) -> Unit,
    edit: ClassicEditActions?,
    health: List<HeaderNotice>,
    photo: Bitmap?,
    onOpenPhoto: () -> Unit,
) {
    val context = LocalContext.current
    val pages =
        layout.pages.map { page ->
            page.mapNotNull { id ->
                // Plan 025: on the classic, «Hoy» is the first page (ClassicBoard), never an icon.
                if (id == HomeTiles.TODAY) return@mapNotNull null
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
                    onFavorites,
                    onScamCheck,
                )
            }
        }
    val pinned =
        layout.pinned.mapNotNull { id ->
            if (id == HomeTiles.TODAY) return@mapNotNull null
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
                onFavorites,
                onScamCheck,
            )
        }
    val shown = pages.ifEmpty { listOf(emptyList()) }
    // The fixed row stays on the screen. The pages scroll inside it. A dock that
    // scrolls away cannot be a drop target when the finger moves down.
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = Space.md, vertical = Space.sm),
        verticalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        DynamicHeader(notice = topNotice(health), shortTime = { ShortTime(state.now, onPhoto) }) {
            HomeClock(now = state.now, onPhoto = onPhoto, compact = true, photo = photo, onOpenPhoto = onOpenPhoto)
        }
        ClassicBoard(
            pages = shown,
            pinned = pinned,
            locked = locked,
            fixedLayout = fixedLayout,
            pageColumns = pageColumns,
            onPhoto = onPhoto,
            onDrop = onDrop,
            onAddPage = onAddPage,
            onRemovePage = onRemovePage,
            onDiscardEmptyTail = onDiscardEmptyTail,
            onFit = onFit,
            modifier = Modifier.fillMaxWidth().weight(1f),
            editActions = edit,
            onOverflow = onOverflow,
        )
        if (HomeTiles.HELP !in layout.order) {
            HelpDoor(onHelp, onPhoto)
        }
    }
}

@Composable
private fun HelpDoor(
    onHelp: () -> Unit,
    onPhoto: Boolean,
) {
    val shape = RoundedCornerShape(Radius.row)
    val fill =
        if (onPhoto) {
            MaterialTheme.colorScheme.background.asPhotoPlate()
        } else {
            MaterialTheme.colorScheme.background
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Measure.row)
                .clip(shape)
                .background(fill)
                .border(Stroke, LocalNonnoSurfaces.current.edge, shape)
                .clickable(onClick = guarded(onHelp), role = Role.Button)
                .padding(horizontal = Space.md, vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        Icon(
            painterResource(R.drawable.ic_tile_help),
            contentDescription = null,
            modifier = Modifier.size(QuietMark),
            tint = LocalNonnoSurfaces.current.accent,
        )
        Text(
            stringResource(R.string.home_help_button),
            modifier = Modifier.weight(1f),
            style = NonnoType.button.copy(fontWeight = FontWeight.SemiBold, hyphens = Hyphens.None),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Chevron(facing = ChevronFacing.RIGHT, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    onFavorites: () -> Unit,
    onScamCheck: () -> Unit,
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

        HomeTile.ScamCheck -> {
            HomeCell(
                HomeTiles.SCAM_CHECK,
                stringResource(R.string.tile_scam_check),
                onScamCheck,
                TileMark.Drawn(R.drawable.ic_tile_scam_check),
                TileTone.NORMAL,
            )
        }

        HomeTile.Torch -> {
            val context = LocalContext.current
            if (!remember { Torch.available(context) }) return null
            val on by Torch.on.collectAsState()
            HomeCell(
                HomeTiles.TORCH,
                stringResource(if (on) R.string.tile_torch_on else R.string.tile_torch),
                { Torch.toggle(context) },
                TileMark.Drawn(R.drawable.ic_tile_torch),
                TileTone.NORMAL,
            )
        }

        HomeTile.Today -> {
            val today = LocalToday.current?.takeIf { it.page } ?: return null
            HomeCell(
                HomeTiles.TODAY,
                stringResource(R.string.today_title),
                today.onOpen,
                TileMark.Drawn(R.drawable.ic_tile_today),
                TileTone.NORMAL,
            )
        }

        HomeTile.News -> {
            val today = LocalToday.current ?: return null
            if (today.content.newsApp == null) return null
            HomeCell(
                HomeTiles.NEWS,
                stringResource(R.string.tile_news),
                today.onNews,
                TileMark.Drawn(R.drawable.ic_tile_news),
                TileTone.NORMAL,
            )
        }

        HomeTile.Magnifier -> {
            val context = LocalContext.current
            if (!remember { MagnifierActivity.available(context) }) return null
            HomeCell(
                HomeTiles.MAGNIFIER,
                stringResource(R.string.tile_magnifier),
                { MagnifierActivity.open(context) },
                TileMark.Drawn(R.drawable.ic_tile_magnifier),
                TileTone.NORMAL,
            )
        }

        HomeTile.Favorites -> {
            HomeCell(
                HomeTiles.FAVORITES,
                stringResource(R.string.tile_favorites),
                onFavorites,
                TileMark.Drawn(R.drawable.ic_tile_favorites),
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
private fun BasicHome(
    cells: List<HomeCell>,
    showHelpDoor: Boolean,
    onPhoto: Boolean,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val byId = cells.associateBy { it.id }
    val placed = placeBasicHome(cells.map { it.id }, UxFlags.quietHomeRows)

    fun present(id: String): HomeCell? {
        val cell = byId[id] ?: return null
        val weight = if (id in placed.quiet) TileWeight.ROW else TileWeight.HALF
        val tone =
            when {
                id == HomeTiles.PHONE -> TileTone.ACTION
                weight == TileWeight.ROW -> TileTone.QUIET
                else -> cell.tone
            }
        return cell.copy(tone = tone, weight = weight)
    }
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        val grid = placed.grid.mapNotNull { present(it) }
        val quiet = placed.quiet.mapNotNull { present(it) }
        TileGrid(grid)
        if (quiet.isNotEmpty() || showHelpDoor) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                quiet.forEach { Tile(it, Modifier.fillMaxWidth()) }
                if (showHelpDoor) HelpDoor(onHelp, onPhoto)
            }
        }
    }
}

@Composable
private fun TileGrid(cells: List<HomeCell>) {
    if (cells.isEmpty()) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns =
            visibleColumns(
                availableWidthDp = maxWidth.value,
                fontScale = LocalDensity.current.fontScale,
                chosenColumns = 2,
                names = cells.map { it.label },
                fontSizeSp = BASIC_FONT_SP,
                gapDp = Space.sm.value,
                textInsetDp = TILE_TEXT_INSET_DP,
            )
        Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            cells.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Space.sm),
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

/** How a home button is drawn in Tonal profundo (plan 019): fill, words, border and its round mark. */
private class TileLook(
    val fill: Color,
    val content: Color,
    val edge: Color,
    val medal: Color,
    val onMedal: Color,
)

@Composable
private fun tileLook(tone: TileTone): TileLook {
    val surfaces = LocalNonnoSurfaces.current
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        TileTone.NORMAL -> {
            TileLook(surfaces.tone, surfaces.onTone, surfaces.toneEdge, surfaces.medal, surfaces.onMedal)
        }

        TileTone.ACTION -> {
            TileLook(
                scheme.secondary,
                scheme.onSecondary,
                scheme.secondary,
                scheme.onSecondary,
                scheme.secondary,
            )
        }

        TileTone.DANGER -> {
            TileLook(scheme.error, scheme.onError, scheme.error, scheme.onError, scheme.error)
        }

        TileTone.WARNING -> {
            TileLook(
                surfaces.warning,
                surfaces.onWarning,
                surfaces.edge,
                scheme.tertiary,
                scheme.onTertiary,
            )
        }

        TileTone.HELP, TileTone.QUIET -> {
            TileLook(
                scheme.background,
                scheme.onSurface,
                surfaces.edge,
                surfaces.accent,
                scheme.background,
            )
        }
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
                        Modifier.clickable(onClick = guarded(cell.onClick), role = Role.Button)
                    } else {
                        Modifier
                    },
                ).padding(vertical = Space.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        val clean = LocalCleanLook.current
        ClassicMark(cell, if (clean) minOf(iconSize, Measure.iconClean) else iconSize)
        Spacer(Modifier.height(Space.xxs))
        Text(
            cell.label,
            modifier =
                if (onPhoto) {
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.surface.asPhotoPlate(),
                            RoundedCornerShape(Radius.label),
                        ).padding(horizontal = Measure.labelInset, vertical = Stroke)
                } else {
                    Modifier
                },
            style =
                (if (clean) NonnoType.iconNameClean else NonnoType.iconName).copy(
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
                TileTone.DANGER -> {
                    MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
                }

                TileTone.WARNING -> {
                    MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
                }

                TileTone.HELP, TileTone.QUIET -> {
                    MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
                }

                TileTone.ACTION -> {
                    MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
                }

                TileTone.NORMAL -> {
                    MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
                }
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
    val look = tileLook(cell.tone)
    val compact = cell.weight == TileWeight.ROW
    val shape = RoundedCornerShape(if (compact) Radius.row else Radius.tile)
    Button(
        onClick = guarded(cell.onClick),
        modifier = modifier.heightIn(min = if (compact) Measure.row else Measure.tileMin),
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = look.fill, contentColor = look.content),
        border = BorderStroke(Stroke, look.edge),
        contentPadding = PaddingValues(horizontal = Space.md, vertical = if (compact) Space.xs else Space.md),
    ) {
        when {
            compact -> {
                QuietRowContent(cell, look)
            }

            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Medal(cell.mark, cell.label, look)
                    Spacer(Modifier.height(Space.sm))
                    TileName(cell.label, TextAlign.Center)
                }
            }
        }
    }
}

/** Quiet row: the mark in the main color, the name, and a chevron. No fill behind the words but the screen. */
@Composable
private fun QuietRowContent(
    cell: HomeCell,
    look: TileLook,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        val drawn = cell.mark as? TileMark.Drawn
        if (drawn != null) {
            Icon(
                painterResource(drawn.res),
                contentDescription = null,
                modifier = Modifier.size(QuietMark),
                tint = look.medal,
            )
        } else {
            Medal(cell.mark, cell.label, look, size = QuietMark)
        }
        Text(
            cell.label,
            modifier = Modifier.weight(1f),
            style =
                NonnoType.button.copy(
                    fontWeight = FontWeight.SemiBold,
                    hyphens = Hyphens.None,
                    lineBreak = unbrokenWords,
                ),
            softWrap = true,
            overflow = TextOverflow.Clip,
        )
        Chevron(facing = ChevronFacing.RIGHT, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TileName(
    label: String,
    align: TextAlign,
) {
    Text(
        label,
        style =
            NonnoType.button.copy(
                hyphens = Hyphens.None,
                lineBreak = unbrokenWords,
            ),
        textAlign = align,
        softWrap = true,
        overflow = TextOverflow.Clip,
    )
}

/**
 * The round mark of a home button. A real app icon sits on a cream disc; Nonno's own marks and the letter
 * fallback sit on the medallion in the tile's color.
 */
@Composable
private fun Medal(
    mark: TileMark,
    label: String,
    look: TileLook,
    size: Dp = Measure.medal,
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
        modifier = Modifier.size(size).background(if (bitmap != null) Cream else look.medal, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(size * 2f / 3f),
                    contentScale = ContentScale.Fit,
                )
            }

            mark is TileMark.Drawn -> {
                Icon(
                    painterResource(mark.res),
                    contentDescription = null,
                    modifier = Modifier.size(size * 7f / 12f),
                    tint = look.onMedal,
                )
            }

            else -> {
                Text(
                    label.take(1).uppercase(),
                    color = look.onMedal,
                    style = NonnoType.button,
                )
            }
        }
    }
}

/** Two real home buttons with fixed sample data, for «Así se ve» (plan 018). Tapping them does nothing. */
@Composable
internal fun HomeTilesSample(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        Tile(
            sampleCell(HomeTiles.FAMILY, R.string.tile_family, R.drawable.ic_tile_family, TileTone.NORMAL),
            Modifier.weight(1f).fillMaxHeight(),
        )
        Tile(
            sampleCell(HomeTiles.SOS, R.string.tile_sos, R.drawable.ic_tile_sos, TileTone.DANGER),
            Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

/** One of Nonno's own buttons with fixed sample data, for the Tools rows' «Así se ve». */
@Composable
internal fun ToolTileSample(
    id: String,
    modifier: Modifier = Modifier,
) {
    when (id) {
        HomeTiles.STORAGE -> {
            HomeQuietRowSample(R.string.tile_storage, R.drawable.ic_tile_storage, modifier)
        }

        HomeTiles.DELIVERY -> {
            HomeQuietRowSample(R.string.delivery_home, R.drawable.ic_tile_delivery, modifier)
        }

        else -> {
            val (label, mark, tone) =
                when (id) {
                    HomeTiles.SOS -> {
                        Triple(R.string.tile_sos, R.drawable.ic_tile_sos, TileTone.DANGER)
                    }

                    HomeTiles.TORCH -> {
                        Triple(R.string.tile_torch, R.drawable.ic_tile_torch, TileTone.NORMAL)
                    }

                    HomeTiles.MAGNIFIER -> {
                        Triple(R.string.tile_magnifier, R.drawable.ic_tile_magnifier, TileTone.NORMAL)
                    }

                    HomeTiles.TODAY -> {
                        Triple(R.string.today_title, R.drawable.ic_tile_today, TileTone.NORMAL)
                    }

                    HomeTiles.NEWS -> {
                        Triple(R.string.tile_news, R.drawable.ic_tile_news, TileTone.NORMAL)
                    }

                    HomeTiles.FAVORITES -> {
                        Triple(
                            R.string.tile_favorites,
                            R.drawable.ic_tile_favorites,
                            TileTone.NORMAL,
                        )
                    }

                    else -> {
                        Triple(R.string.tile_scam_check, R.drawable.ic_tile_scam_check, TileTone.NORMAL)
                    }
                }
            Row(modifier.fillMaxWidth()) { Tile(sampleCell(id, label, mark, tone), Modifier.fillMaxWidth(HALF)) }
        }
    }
}

private const val HALF = 0.5f

/** A real quiet row with fixed sample data, for «Así se ve». */
@Composable
internal fun HomeQuietRowSample(
    labelRes: Int,
    markRes: Int,
    modifier: Modifier = Modifier,
) {
    Tile(
        sampleCell(HomeTiles.STORAGE, labelRes, markRes, TileTone.QUIET).copy(weight = TileWeight.ROW),
        modifier.fillMaxWidth(),
    )
}

/** «Aspecto limpio» (plan 025): the same three icons, clean when it is on. */
@Composable
internal fun ClassicCleanSample(on: Boolean) {
    CompositionLocalProvider(LocalCleanLook provides on) { ClassicIconsSample() }
}

/** Three real classic icons with fixed sample data, for «Así se ve». */
@Composable
internal fun ClassicIconsSample(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
        ClassicCell(
            sampleCell(HomeTiles.FAMILY, R.string.tile_family, R.drawable.ic_tile_family, TileTone.NORMAL),
            false,
            Modifier.weight(1f),
            clicks = false,
        )
        ClassicCell(
            sampleCell(HomeTiles.STORAGE, R.string.tile_storage, R.drawable.ic_tile_storage, TileTone.NORMAL),
            false,
            Modifier.weight(1f),
            clicks = false,
        )
        ClassicCell(
            sampleCell(HomeTiles.SOS, R.string.tile_sos, R.drawable.ic_tile_sos, TileTone.DANGER),
            false,
            Modifier.weight(1f),
            clicks = false,
        )
    }
}

@Composable
private fun sampleCell(
    id: String,
    labelRes: Int,
    markRes: Int,
    tone: TileTone,
): HomeCell = HomeCell(id, stringResource(labelRes), {}, TileMark.Drawn(markRes), tone)

/** F2: the photo on top in its frame, with the clock on its plate inside. A tap opens it full screen. */
@Composable
private fun PhotoFrame(
    photo: Bitmap,
    onOpen: () -> Unit,
    clock: @Composable () -> Unit,
) {
    val image = remember(photo) { photo.asImageBitmap() }
    val shape = RoundedCornerShape(Radius.tile)
    val label = stringResource(R.string.photo_open)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(Measure.photoFrame)
                .clip(shape)
                .border(Stroke, LocalNonnoSurfaces.current.toneEdge, shape)
                .clickable(onClickLabel = label, role = Role.Button, onClick = guarded(onOpen))
                .semantics { contentDescription = label },
    ) {
        Image(image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.align(Alignment.TopCenter).padding(Space.sm)) { clock() }
    }
}

/** F3: the photo in a circle by the clock. A tap opens it full screen. */
@Composable
private fun PhotoCircle(
    photo: Bitmap,
    onOpen: () -> Unit,
) {
    val image = remember(photo) { photo.asImageBitmap() }
    val label = stringResource(R.string.photo_open)
    Image(
        image,
        contentDescription = label,
        contentScale = ContentScale.Crop,
        modifier =
            Modifier
                .size(Measure.photoCircle)
                .clip(CircleShape)
                .border(StrokePhoto, LocalNonnoSurfaces.current.toneEdge, CircleShape)
                .clickable(onClickLabel = label, role = Role.Button, onClick = guarded(onOpen)),
    )
}

/**
 * With the photo in its frame, the grid keeps the helper's first four buttons (plan 021). I need help always
 * stays among them, taking the fourth place if it was further down (rule 1).
 */
private fun List<HomeCell>.framed(): List<HomeCell> {
    val quiet = setOf(HomeTiles.DELIVERY, HomeTiles.STORAGE, HomeTiles.HELP)
    val all = filter { it.id !in quiet }
    val first = all.take(FRAME_GRID_BUTTONS)
    val sos = all.firstOrNull { it.id == HomeTiles.SOS }
    val grid = if (sos == null || sos in first) first else first.take(FRAME_GRID_BUTTONS - 1) + sos
    return filter { it.id in quiet || it in grid }
}
