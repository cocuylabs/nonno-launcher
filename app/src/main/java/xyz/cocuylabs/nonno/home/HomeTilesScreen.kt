package xyz.cocuylabs.nonno.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.AppDirectory
import xyz.cocuylabs.nonno.apps.QuarantineStore
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.ButtonContentPadding
import xyz.cocuylabs.nonno.ui.ButtonLabel
import xyz.cocuylabs.nonno.ui.ChipState
import xyz.cocuylabs.nonno.ui.ChoiceCard
import xyz.cocuylabs.nonno.ui.ChoiceCards
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.StatusChip
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.outlineBorder
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

private val RowHeight = Measure.row

@Composable
internal fun HomeTilesScreen(
    settings: FamilySettings,
    store: QuarantineStore,
    directory: AppDirectory,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val stored by settings.homeTiles.collectAsState()
    val fixedLayout by settings.fixedLayout.collectAsState()
    val watch by store.watch.collectAsState()
    val factory = remember { directory.factoryPackages() }
    val extras =
        remember(watch.approved, factory) {
            watch.approved.filter { it !in factory }.toSet()
        }
    val layout = remember(stored, extras, fixedLayout) { HomeTiles.reconcile(stored, extras, fixedLayout.capacity) }
    val placed = remember(layout) { (layout.order + layout.hidden).toSet() }
    val addable =
        remember(watch.pending, factory, placed) {
            val installed = directory.launchablePackages().orEmpty()
            installed
                .filter {
                    it != context.packageName &&
                        it !in factory &&
                        it !in watch.pending &&
                        HomeTiles.appId(it) !in placed
                }.map { packageName ->
                    AddableApp(
                        packageName = packageName,
                        label = directory.describe(packageName)?.label ?: packageName,
                        asksPin = directory.carefulKind(packageName) != null,
                    )
                }.sortedBy { it.label.lowercase() }
        }
    val rowHeightPx = with(LocalDensity.current) { RowHeight.toPx() }
    val orderState = rememberUpdatedState(layout.order)
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var pagesMode by rememberSaveable { mutableStateOf(false) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = Space.edge),
        ) {
            BackButton(onBack, Modifier.padding(top = Space.md))
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = Space.md),
                verticalArrangement = Arrangement.spacedBy(Space.sm),
                userScrollEnabled = draggingId == null,
            ) {
                item {
                    ScreenHeader(stringResource(R.string.tiles_title))
                    ChoiceCards(
                        listOf(
                            ChoiceCard(
                                label = stringResource(R.string.tiles_mode_order),
                                selected = !pagesMode,
                                onClick = { pagesMode = false },
                            ),
                            ChoiceCard(
                                label = stringResource(R.string.tiles_mode_pages),
                                selected = pagesMode,
                                onClick = { pagesMode = true },
                            ),
                        ),
                    )
                }
                if (pagesMode && layout.pageCount < HomeTiles.MAX_PAGES) {
                    item {
                        WideButton(stringResource(R.string.classic_add_screen), { settings.addClassicPage(extras) })
                    }
                }
                if (pagesMode && layout.pageCount > 1) {
                    item {
                        WideButton(
                            stringResource(R.string.classic_remove_screen),
                            { settings.removeClassicPage(extras) },
                            filled = false,
                        )
                    }
                }
                items(layout.order, key = { it }) { id ->
                    val index = layout.order.indexOf(id)
                    if (!pagesMode) {
                        DraggableTile(
                            label = tileLabel(id, directory),
                            offset = if (draggingId == id) dragOffset else 0f,
                            canHide = true,
                            canMoveUp = index > 0,
                            canMoveDown = index < layout.order.lastIndex,
                            onMoveUp = { settings.moveHomeTile(id, up = true, extras) },
                            onMoveDown = { settings.moveHomeTile(id, up = false, extras) },
                            onHide = { settings.hideHomeTile(id, extras) },
                            onDrag = { delta ->
                                draggingId = id
                                dragOffset += delta
                                val current = orderState.value
                                val from = current.indexOf(id)
                                if (from < 0) return@DraggableTile
                                if (dragOffset > rowHeightPx / 2 && from < current.lastIndex) {
                                    settings.moveHomeTile(id, up = false, extras)
                                    dragOffset -= rowHeightPx
                                } else if (dragOffset < -rowHeightPx / 2 && from > 0) {
                                    settings.moveHomeTile(id, up = true, extras)
                                    dragOffset += rowHeightPx
                                }
                            },
                            onDragEnd = {
                                draggingId = null
                                dragOffset = 0f
                            },
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(tileLabel(id, directory), style = NonnoType.label.copy(hyphens = Hyphens.None))
                            ClassicPlace(
                                id = id,
                                layout = layout,
                                pinLimit = fixedLayout.capacity,
                                onPin = { settings.applyClassicDrop(id, ClassicDrop.Pin, extras) },
                                onUnpin = { settings.applyClassicDrop(id, ClassicDrop.End(0), extras) },
                                onPage = { target ->
                                    settings.applyClassicDrop(id, ClassicDrop.End(target), extras)
                                },
                            )
                        }
                    }
                }
                if (layout.hidden.isNotEmpty()) {
                    item {
                        Text(stringResource(R.string.tiles_hidden_title), style = NonnoType.label)
                    }
                }
                items(layout.hidden.sorted(), key = { "hidden:$it" }) { id ->
                    if (id == HomeTiles.PHONE) {
                        DisclaimerNote(
                            stringResource(R.string.tiles_phone_off_body),
                            title = stringResource(R.string.tiles_phone_off_title),
                        )
                    }
                    if (id == HomeTiles.HELP) {
                        DisclaimerNote(
                            stringResource(R.string.tiles_help_off_body),
                            title = stringResource(R.string.tiles_help_off_title),
                        )
                    }
                    HiddenTile(tileLabel(id, directory)) { settings.showHomeTile(id, extras) }
                }
                item {
                    Text(stringResource(R.string.tiles_add_title), style = NonnoType.label)
                }
                item {
                    Text(stringResource(R.string.tiles_add_body), style = NonnoType.body)
                }
                items(addable, key = { "add:${it.packageName}" }) { app ->
                    AddTile(app) {
                        store.approve(app.packageName)
                        settings.showHomeTile(HomeTiles.appId(app.packageName), extras + app.packageName)
                    }
                }
            }
        }
    }
}

private data class AddableApp(
    val packageName: String,
    val label: String,
    val asksPin: Boolean,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DraggableTile(
    label: String,
    offset: Float,
    canHide: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onHide: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    val moveUp = stringResource(R.string.tiles_up)
    val moveDown = stringResource(R.string.tiles_down)
    val dragLabel = stringResource(R.string.tiles_drag)
    val onDragState = rememberUpdatedState(onDrag)
    val onDragEndState = rememberUpdatedState(onDragEnd)
    val dragState =
        rememberDraggableState { delta ->
            onDragState.value(delta)
        }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .zIndex(if (offset != 0f) 1f else 0f)
                .graphicsLayer { translationY = offset }
                .semantics {
                    customActions =
                        listOf(
                            CustomAccessibilityAction(moveUp) {
                                if (!canMoveUp) return@CustomAccessibilityAction false
                                onMoveUp()
                                true
                            },
                            CustomAccessibilityAction(moveDown) {
                                if (!canMoveDown) return@CustomAccessibilityAction false
                                onMoveDown()
                                true
                            },
                        )
                },
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = RowHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val barColor = MaterialTheme.colorScheme.onSurface
            Canvas(
                modifier =
                    Modifier
                        .size(MinTouchTarget)
                        .semantics { contentDescription = dragLabel }
                        .draggable(
                            state = dragState,
                            orientation = Orientation.Vertical,
                            onDragStopped = { onDragEndState.value() },
                        ),
            ) {
                val barWidth = Space.lg.toPx()
                val barHeight = Measure.handleBar.toPx()
                val gap = Measure.handleGap.toPx()
                val left = (size.width - barWidth) / 2f
                val top = (size.height - (barHeight * 3f + gap * 2f)) / 2f
                repeat(3) { index ->
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top + index * (barHeight + gap)),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(Stroke.toPx()),
                    )
                }
            }
            Text(
                label,
                modifier = Modifier.weight(1f).padding(horizontal = Space.xs),
                style = NonnoType.label.copy(hyphens = Hyphens.None),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.xs),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            TileAction(moveUp, onMoveUp, enabled = canMoveUp)
            TileAction(moveDown, onMoveDown, enabled = canMoveDown)
            if (canHide) TileAction(stringResource(R.string.tiles_hide), onHide)
        }
    }
}

@Composable
private fun HiddenTile(
    label: String,
    onShow: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f).padding(end = Space.sm),
            style = NonnoType.label.copy(hyphens = Hyphens.None),
        )
        TileAction(stringResource(R.string.tiles_show), onShow)
    }
}

@Composable
private fun AddTile(
    app: AddableApp,
    onAdd: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = Space.sm),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            Text(app.label, style = NonnoType.label.copy(hyphens = Hyphens.None))
            if (app.asksPin) {
                StatusChip(ChipState.NEUTRAL, label = stringResource(R.string.allowed_asks_pin))
            }
        }
        TileAction(stringResource(R.string.tiles_add), onAdd)
    }
}

@Composable
private fun ClassicPlace(
    id: String,
    layout: StoredHomeTiles,
    pinLimit: Int,
    onPin: () -> Unit,
    onUnpin: () -> Unit,
    onPage: (Int) -> Unit,
) {
    val pinned = id in layout.pinned
    val page = layout.pages.indexOfFirst { id in it }.coerceAtLeast(0)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = Space.xxs)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text =
                    if (pinned) {
                        stringResource(R.string.classic_fixed)
                    } else {
                        stringResource(R.string.classic_screen, page + 1)
                    },
                modifier = Modifier.weight(1f).padding(end = Space.sm),
                style = NonnoType.help,
            )
            if (pinned) {
                TileAction(stringResource(R.string.classic_unfix), onUnpin)
            } else if (layout.pinned.size < pinLimit) {
                TileAction(stringResource(R.string.classic_fix), onPin)
            }
        }
        if (!pinned && layout.pageCount > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                TileAction(
                    stringResource(R.string.classic_previous),
                    { onPage(page - 1) },
                    enabled = page > 0,
                )
                TileAction(
                    stringResource(R.string.classic_next),
                    { onPage(page + 1) },
                    enabled = page < layout.pageCount - 1,
                )
            }
        }
    }
}

@Composable
private fun TileAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.heightIn(min = MinTouchTarget),
        border = outlineBorder(enabled),
        contentPadding = ButtonContentPadding,
    ) {
        ButtonLabel(label, fillWidth = false)
    }
}

@Composable
private fun tileLabel(
    id: String,
    directory: AppDirectory,
): String {
    val builtin =
        when (id) {
            HomeTiles.PHONE -> R.string.tile_phone
            HomeTiles.MESSAGES -> R.string.tile_messages
            HomeTiles.CAMERA -> R.string.tile_camera
            HomeTiles.PHOTOS -> R.string.tile_photos
            HomeTiles.FAMILY -> R.string.tile_family
            HomeTiles.SOS -> R.string.tile_sos
            HomeTiles.DELIVERY -> R.string.delivery_home
            HomeTiles.STORAGE -> R.string.tile_storage
            HomeTiles.HELP -> R.string.home_help_button
            HomeTiles.FAVORITES -> R.string.tile_favorites
            HomeTiles.SCAM_CHECK -> R.string.tile_scam_check
            HomeTiles.TORCH -> R.string.tile_torch
            HomeTiles.MAGNIFIER -> R.string.tile_magnifier
            HomeTiles.TODAY -> R.string.today_title
            HomeTiles.NEWS -> R.string.tile_news
            else -> null
        }
    if (builtin != null) return stringResource(builtin)
    val tile = HomeTiles.toTile(id) as? HomeTile.App
    return tile?.let { directory.describe(it.packageName)?.label } ?: id.removePrefix("app:")
}
