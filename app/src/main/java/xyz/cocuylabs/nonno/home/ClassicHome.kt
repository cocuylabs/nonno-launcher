package xyz.cocuylabs.nonno.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import kotlin.math.roundToInt

@Composable
internal fun ClassicBoard(
    pages: List<List<HomeCell>>,
    pinned: List<HomeCell>,
    locked: Boolean,
    fixedLayout: FixedLayout,
    pageLayout: FixedLayout,
    onPhoto: Boolean,
    onDrop: (String, ClassicDrop) -> Unit,
    onAddPage: (Int) -> Unit,
    onRemovePage: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pagerHeight: Dp? = null,
) {
    val pagerState = rememberPagerState { pages.size.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()
    val slots = remember { SnapshotStateMap<String, ClassicSlot>() }
    var pinnedZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var workspace by remember { mutableStateOf<Rect?>(null) }
    var followNewPage by remember { mutableIntStateOf(-1) }
    var pageMenu by remember { mutableStateOf(false) }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardBounds by remember { mutableStateOf<Rect?>(null) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var origin by remember { mutableStateOf<ClassicSlot?>(null) }
    val page = pagerState.currentPage
    val showPinned = pinned.isNotEmpty() || draggingId != null
    val dragging = pages.flatten().plus(pinned).firstOrNull { it.id == draggingId }
    val pageState = rememberUpdatedState(page)
    val countState = rememberUpdatedState(pages.size)
    val onDropState = rememberUpdatedState(onDrop)
    val onHoldState = rememberUpdatedState { if (!locked) pageMenu = true }
    val cellsState = rememberUpdatedState((pages.flatten() + pinned).associateBy { it.id })
    val pinnedZoneState = rememberUpdatedState(pinnedZone)
    val boardOriginState = rememberUpdatedState(boardOrigin)
    val workspaceState = rememberUpdatedState(workspace)
    val edgePx = with(LocalDensity.current) { Space.xxl.toPx() }
    val screenOf = stringResource(R.string.classic_screen_of, page + 1, pages.size)
    val addLabel = stringResource(R.string.classic_add_screen)
    val removeLabel = stringResource(R.string.classic_remove_this)
    val fixedLabel = stringResource(R.string.classic_fixed)

    LaunchedEffect(pages.size, followNewPage) {
        if (followNewPage in pages.indices) {
            pagerState.scrollToPage(followNewPage)
            followNewPage = -1
        } else if (pagerState.currentPage > pages.lastIndex) {
            pagerState.scrollToPage(pages.lastIndex.coerceAtLeast(0))
        }
    }

    LaunchedEffect(draggingId, dragOffset, page, pages.size) {
        val from = origin ?: return@LaunchedEffect
        if (draggingId == null) return@LaunchedEffect
        val bounds = boardBounds ?: return@LaunchedEffect
        val x = (from.left + from.right) / 2f + dragOffset.x
        val goNext = x > bounds.right - edgePx
        val goPrev = x < bounds.left + edgePx
        if (!goNext && !goPrev) return@LaunchedEffect
        delay(320)
        if (draggingId == null) return@LaunchedEffect
        if (goNext) {
            if (page < pages.lastIndex) {
                pagerState.animateScrollToPage(page + 1)
            } else if (pages.size < HomeTiles.MAX_PAGES) {
                followNewPage = pages.size
                onAddPage(page)
            }
        } else if (page > 0) {
            pagerState.animateScrollToPage(page - 1)
        }
    }

    Box(
        modifier
            .onGloballyPositioned {
                boardOrigin = it.positionInRoot()
                boardBounds = it.boundsInRoot()
            }.pointerInput(locked) {
                if (locked) return@pointerInput
                val timeout = viewConfiguration.longPressTimeoutMillis
                val slop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val root = boardOriginState.value + down.position
                    val hit =
                        slots.values.firstOrNull { slot ->
                            root.x in slot.left..slot.right && root.y in slot.top..slot.bottom
                        }
                    if (hit != null) {
                        down.consume()
                        var overshoot = Offset.Zero
                        val dragged =
                            awaitTouchSlopOrCancellation(down.id) { change, over ->
                                change.consume()
                                overshoot = over
                            }
                        if (dragged == null) {
                            cellsState.value[hit.id]?.onClick?.invoke()
                            return@awaitEachGesture
                        }
                        draggingId = hit.id
                        origin = hit
                        dragOffset = overshoot
                        val finished =
                            drag(dragged.id) { change ->
                                dragOffset += change.positionChange()
                                change.consume()
                            }
                        val id = draggingId
                        val from = origin
                        val offset = dragOffset
                        val currentPage = pageState.value
                        val zone = pinnedZoneState.value
                        val currentSlots = slots.values.toList()
                        draggingId = null
                        dragOffset = Offset.Zero
                        origin = null
                        if (finished && id != null && from != null) {
                            finishDrop(id, from, offset, currentPage, currentSlots, zone, onDropState.value)
                        }
                    } else {
                        val area = workspaceState.value
                        val onWorkspace =
                            area != null && root.x in area.left..area.right && root.y in area.top..area.bottom
                        if (!onWorkspace) return@awaitEachGesture
                        val completed =
                            withTimeoutOrNull(timeout) {
                                var heldStill = true
                                while (heldStill) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (
                                        change == null ||
                                        !change.pressed ||
                                        (change.position - down.position).getDistance() > slop
                                    ) {
                                        heldStill = false
                                    }
                                }
                                true
                            }
                        if (completed == null) onHoldState.value()
                    }
                }
            },
    ) {
        val boardHeight = if (pagerHeight == null) Modifier.fillMaxHeight() else Modifier
        Column(Modifier.fillMaxWidth().then(boardHeight), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            val pagerSize = if (pagerHeight == null) Modifier.weight(1f) else Modifier.height(pagerHeight)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = draggingId == null,
                verticalAlignment = Alignment.Top,
                modifier =
                    Modifier
                        .then(pagerSize)
                        .fillMaxWidth()
                        .onGloballyPositioned { workspace = it.boundsInRoot() }
                        .semantics {
                            contentDescription = screenOf
                            if (locked) return@semantics
                            val actions = mutableListOf<CustomAccessibilityAction>()
                            if (countState.value < HomeTiles.MAX_PAGES) {
                                actions +=
                                    CustomAccessibilityAction(addLabel) {
                                        onAddPage(page)
                                        true
                                    }
                            }
                            if (countState.value > 1) {
                                actions +=
                                    CustomAccessibilityAction(removeLabel) {
                                        onRemovePage(page)
                                        true
                                    }
                            }
                            customActions = actions
                        },
            ) { index ->
                PageGrid(
                    cells = pages.getOrNull(index).orEmpty(),
                    page = index,
                    pageCount = pages.size,
                    pinnedCount = pinned.size,
                    pinLimit = fixedLayout.capacity,
                    pageLayout = pageLayout,
                    locked = locked,
                    onPhoto = onPhoto,
                    draggingId = draggingId,
                    slots = slots,
                    onDrop = onDrop,
                )
            }
            PageDots(
                count = pages.size,
                current = page,
                onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
            )
            if (showPinned) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(Stroke)
                        .background(MaterialTheme.colorScheme.outline),
                )
                BoxWithConstraints(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget)
                            .semantics { contentDescription = fixedLabel }
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                pinnedZone =
                                    ClassicSlot(
                                        id = "pinned-zone",
                                        left = bounds.left,
                                        top = bounds.top,
                                        right = bounds.right,
                                        bottom = bounds.bottom,
                                        pinned = true,
                                    )
                            },
                ) {
                    val columns =
                        visibleColumns(
                            availableWidthDp = maxWidth.value,
                            fontScale = LocalDensity.current.fontScale,
                            chosenColumns = fixedLayout.columns,
                            names = pinned.map { it.label },
                            textInsetDp = if (onPhoto) 12f else 0f,
                        )
                    val mark = iconSizeDp(cellWidthDp(maxWidth.value, columns)).dp
                    val cell = (maxWidth - Space.xs * (columns - 1)) / columns
                    val rows = pinned.chunked(columns).ifEmpty { listOf(emptyList()) }
                    Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Space.xs),
                            ) {
                                row.forEach { icon ->
                                    MovableIcon(
                                        cell = icon,
                                        page = 0,
                                        pageCount = pages.size,
                                        pinned = true,
                                        pinnedCount = pinned.size,
                                        pinLimit = fixedLayout.capacity,
                                        locked = locked,
                                        onPhoto = onPhoto,
                                        dragging = draggingId == icon.id,
                                        slots = slots,
                                        onDrop = onDrop,
                                        iconSize = mark,
                                        modifier = Modifier.width(cell),
                                    )
                                }
                                repeat(columns - row.size) { Spacer(Modifier.width(cell)) }
                            }
                        }
                    }
                }
            }
        }
        val from = origin
        if (dragging != null && from != null) {
            val width = with(LocalDensity.current) { (from.right - from.left).toDp() }
            ClassicCell(
                dragging,
                onPhoto,
                clicks = false,
                modifier =
                    Modifier
                        .zIndex(2f)
                        .width(width)
                        .offset {
                            IntOffset(
                                (from.left + dragOffset.x - boardOrigin.x).roundToInt(),
                                (from.top + dragOffset.y - boardOrigin.y).roundToInt(),
                            )
                        }.semantics { hideFromAccessibility() },
            )
        }
        if (pageMenu) {
            BackHandler { pageMenu = false }
            PageMenu(
                canAdd = pages.size < HomeTiles.MAX_PAGES,
                canRemove = pages.size > 1,
                onAdd = {
                    pageMenu = false
                    followNewPage = page + 1
                    onAddPage(page)
                },
                onRemove = {
                    pageMenu = false
                    onRemovePage(page)
                },
                onClose = { pageMenu = false },
            )
        }
    }
}

internal fun classicRowCount(
    icons: Int,
    columns: Int,
): Int = if (icons <= 0) 1 else (icons + columns - 1) / columns

private fun finishDrop(
    id: String,
    from: ClassicSlot,
    offset: Offset,
    page: Int,
    slots: List<ClassicSlot>,
    pinnedZone: ClassicSlot?,
    onDrop: (String, ClassicDrop) -> Unit,
) {
    val x = (from.left + from.right) / 2f + offset.x
    val y = (from.top + from.bottom) / 2f + offset.y
    val drop = HomeTiles.resolveDrop(x, y, page, id, slots, pinnedZone)
    if (drop != null) onDrop(id, drop)
}

@Composable
private fun PageGrid(
    cells: List<HomeCell>,
    page: Int,
    pageCount: Int,
    pinnedCount: Int,
    pinLimit: Int,
    pageLayout: FixedLayout,
    locked: Boolean,
    onPhoto: Boolean,
    draggingId: String?,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns =
            visibleColumns(
                availableWidthDp = maxWidth.value,
                fontScale = LocalDensity.current.fontScale,
                chosenColumns = pageLayout.columns,
                names = cells.map { it.label },
                textInsetDp = if (onPhoto) 12f else 0f,
            )
        val icon = iconSizeDp(cellWidthDp(maxWidth.value, columns)).dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            if (cells.isEmpty()) {
                Text(stringResource(R.string.classic_empty), style = MaterialTheme.typography.bodyLarge)
            }
            cells.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Space.xs),
                    verticalAlignment = Alignment.Top,
                ) {
                    row.forEach { cell ->
                        MovableIcon(
                            cell = cell,
                            page = page,
                            pageCount = pageCount,
                            pinned = false,
                            pinnedCount = pinnedCount,
                            pinLimit = pinLimit,
                            locked = locked,
                            onPhoto = onPhoto,
                            dragging = draggingId == cell.id,
                            slots = slots,
                            onDrop = onDrop,
                            iconSize = icon,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun PageDots(
    count: Int,
    current: Int,
    onSelect: (Int) -> Unit,
) {
    if (count <= 1) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val label = stringResource(R.string.classic_screen, index + 1)
            val on = index == current
            Box(
                modifier =
                    Modifier
                        .size(MinTouchTarget)
                        .semantics {
                            contentDescription = label
                            selected = on
                        }.clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .height(Space.sm)
                        .width(if (on) Space.xl else Space.sm)
                        .background(
                            if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape,
                        ),
                )
            }
        }
    }
}

@Composable
private fun PageMenu(
    canAdd: Boolean,
    canRemove: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit,
) {
    Box(Modifier.fillMaxSize().zIndex(4f)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                ),
        )
        Surface(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown().consume()
                        }
                    },
            shape = RoundedCornerShape(topStart = Radius.card, topEnd = Radius.card),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier.padding(Space.lg),
                verticalArrangement = Arrangement.spacedBy(Space.sm),
            ) {
                Text(stringResource(R.string.classic_pages_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.classic_pages_body), style = MaterialTheme.typography.bodyLarge)
                if (canAdd) WideButton(stringResource(R.string.classic_add_screen), onAdd)
                if (canRemove) {
                    WideButton(stringResource(R.string.classic_remove_this), onRemove, filled = false)
                }
                WideButton(stringResource(R.string.classic_pages_close), onClose, filled = false)
            }
        }
    }
}

@Composable
private fun MovableIcon(
    cell: HomeCell,
    page: Int,
    pageCount: Int,
    pinned: Boolean,
    pinnedCount: Int,
    pinLimit: Int,
    locked: Boolean,
    onPhoto: Boolean,
    dragging: Boolean,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val fix = stringResource(R.string.classic_fix)
    val unfix = stringResource(R.string.classic_unfix)
    val previous = stringResource(R.string.classic_previous)
    val next = stringResource(R.string.classic_next)
    DisposableEffect(cell.id) {
        onDispose { slots.remove(cell.id) }
    }
    ClassicCell(
        cell = cell,
        onPhoto = onPhoto,
        iconSize = iconSize,
        clicks = locked,
        modifier =
            modifier
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInRoot()
                    slots[cell.id] =
                        ClassicSlot(cell.id, bounds.left, bounds.top, bounds.right, bounds.bottom, pinned)
                }.graphicsLayer { alpha = if (dragging) 0.35f else 1f }
                .semantics {
                    if (locked) return@semantics
                    val actions = mutableListOf<CustomAccessibilityAction>()
                    if (pinned) {
                        actions +=
                            CustomAccessibilityAction(unfix) {
                                onDrop(cell.id, ClassicDrop.End(0))
                                true
                            }
                    } else if (pinnedCount < pinLimit) {
                        actions +=
                            CustomAccessibilityAction(fix) {
                                onDrop(cell.id, ClassicDrop.Pin)
                                true
                            }
                    }
                    if (!pinned && pageCount > 1) {
                        if (page > 0) {
                            actions +=
                                CustomAccessibilityAction(previous) {
                                    onDrop(cell.id, ClassicDrop.End(page - 1))
                                    true
                                }
                        }
                        if (page < pageCount - 1) {
                            actions +=
                                CustomAccessibilityAction(next) {
                                    onDrop(cell.id, ClassicDrop.End(page + 1))
                                    true
                                }
                        }
                    }
                    customActions = actions
                },
    )
}
