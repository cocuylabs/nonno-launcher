package xyz.cocuylabs.nonno.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ButtonContentPadding
import xyz.cocuylabs.nonno.ui.ButtonLabel
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import kotlin.math.roundToInt

@Composable
internal fun ClassicBoard(
    pages: List<List<HomeCell>>,
    pinned: List<HomeCell>,
    dock: List<HomeCell>,
    locked: Boolean,
    onPhoto: Boolean,
    onDrop: (String, ClassicDrop) -> Unit,
    onNewPage: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { pages.size.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()
    val slots = remember { SnapshotStateMap<String, ClassicSlot>() }
    var pinnedZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var previousZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var nextZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var newPageZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var followNewPage by remember { mutableIntStateOf(-1) }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var origin by remember { mutableStateOf<ClassicSlot?>(null) }
    val page = pagerState.currentPage
    val showPinned = !locked || pinned.isNotEmpty()
    val canAddPage = !locked && pages.size < HomeTiles.MAX_PAGES
    val dragging = pages.flatten().plus(pinned).firstOrNull { it.id == draggingId }

    LaunchedEffect(pages.size, followNewPage, canAddPage) {
        if (!canAddPage) newPageZone = null
        if (followNewPage >= 0 && pages.lastIndex >= followNewPage) {
            pagerState.scrollToPage(pages.lastIndex)
            followNewPage = -1
        }
    }

    Box(
        modifier.onGloballyPositioned { boardOrigin = it.positionInRoot() },
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = draggingId == null,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { index ->
                PageGrid(
                    cells = pages.getOrNull(index).orEmpty(),
                    page = index,
                    pageCount = pages.size,
                    pinnedCount = pinned.size,
                    locked = locked,
                    onPhoto = onPhoto,
                    draggingId = draggingId,
                    slots = slots,
                    onDrop = onDrop,
                    onDragStart = { id, over ->
                        draggingId = id
                        origin = slots[id]
                        dragOffset = over
                    },
                    onDrag = { dragOffset += it },
                    onDragEnd = {
                        val id = draggingId
                        val from = origin
                        val offset = dragOffset
                        draggingId = null
                        dragOffset = Offset.Zero
                        origin = null
                        if (id != null && from != null) {
                            finishDrop(
                                id,
                                from,
                                offset,
                                page,
                                pages.lastIndex,
                                slots.values.toList(),
                                pinnedZone,
                                previousZone,
                                nextZone,
                                newPageZone,
                                onDrop,
                                onNewPage = { moved ->
                                    followNewPage = pages.size
                                    onNewPage(moved)
                                },
                            )
                        }
                    },
                    onDragCancel = {
                        draggingId = null
                        dragOffset = Offset.Zero
                        origin = null
                    },
                )
            }
            if (showPinned) {
                Text(stringResource(R.string.classic_fixed), style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (pinned.isEmpty()) {
                        Text(
                            stringResource(R.string.classic_fixed_hint),
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    pinned.forEach { cell ->
                        MovableIcon(
                            cell = cell,
                            page = 0,
                            pageCount = pages.size,
                            pinned = true,
                            pinnedCount = pinned.size,
                            locked = locked,
                            onPhoto = onPhoto,
                            dragging = draggingId == cell.id,
                            slots = slots,
                            onDrop = onDrop,
                            onDragStart = { id, over ->
                                draggingId = id
                                origin = slots[id]
                                dragOffset = over
                            },
                            onDrag = { dragOffset += it },
                            onDragEnd = {
                                val id = draggingId
                                val from = origin
                                val offset = dragOffset
                                draggingId = null
                                dragOffset = Offset.Zero
                                origin = null
                                if (id != null && from != null) {
                                    finishDrop(
                                        id,
                                        from,
                                        offset,
                                        page,
                                        pages.lastIndex,
                                        slots.values.toList(),
                                        pinnedZone,
                                        previousZone,
                                        nextZone,
                                        newPageZone,
                                        onDrop,
                                        onNewPage = { moved ->
                                            followNewPage = pages.size
                                            onNewPage(moved)
                                        },
                                    )
                                }
                            },
                            onDragCancel = {
                                draggingId = null
                                dragOffset = Offset.Zero
                                origin = null
                            },
                            modifier = Modifier.width(88.dp),
                        )
                    }
                }
            }
            if (canAddPage) {
                OutlinedButton(
                    onClick = {
                        followNewPage = pages.size
                        onNewPage(null)
                    },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget)
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                newPageZone =
                                    ClassicSlot(
                                        id = "new-page",
                                        left = bounds.left,
                                        top = bounds.top,
                                        right = bounds.right,
                                        bottom = bounds.bottom,
                                        pinned = false,
                                    )
                            },
                    contentPadding = ButtonContentPadding,
                ) {
                    ButtonLabel(stringResource(R.string.classic_add_screen))
                }
            }
            if (pages.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ScreenButton(
                        label = stringResource(R.string.classic_previous),
                        enabled = page > 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                        onPlace = { previousZone = it },
                    )
                    Text(
                        stringResource(R.string.classic_screen_of, page + 1, pages.size),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    ScreenButton(
                        label = stringResource(R.string.classic_next),
                        enabled = page < pages.lastIndex,
                        onClick = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
                        onPlace = { nextZone = it },
                    )
                }
            }
            ClassicDock(dock, onPhoto)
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
    }
}

private fun finishDrop(
    id: String,
    from: ClassicSlot,
    offset: Offset,
    page: Int,
    lastPage: Int,
    slots: List<ClassicSlot>,
    pinnedZone: ClassicSlot?,
    previousZone: ClassicSlot?,
    nextZone: ClassicSlot?,
    newPageZone: ClassicSlot?,
    onDrop: (String, ClassicDrop) -> Unit,
    onNewPage: (String) -> Unit,
) {
    val x = (from.left + from.right) / 2f + offset.x
    val y = (from.top + from.bottom) / 2f + offset.y

    fun hits(slot: ClassicSlot?): Boolean = slot != null && x in slot.left..slot.right && y in slot.top..slot.bottom
    if (hits(newPageZone)) {
        onNewPage(id)
        return
    }
    val drop =
        when {
            hits(nextZone) && page < lastPage -> {
                ClassicDrop.End(page + 1)
            }

            hits(previousZone) && page > 0 -> {
                ClassicDrop.End(page - 1)
            }

            else -> {
                HomeTiles.resolveDrop(x, y, page, id, slots, pinnedZone)
            }
        }
    if (drop != null) onDrop(id, drop)
}

@Composable
private fun PageGrid(
    cells: List<HomeCell>,
    page: Int,
    pageCount: Int,
    pinnedCount: Int,
    locked: Boolean,
    onPhoto: Boolean,
    draggingId: String?,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
    onDragStart: (String, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cells.isEmpty()) {
            Text(stringResource(R.string.classic_empty), style = MaterialTheme.typography.bodyLarge)
        }
        cells.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { cell ->
                    MovableIcon(
                        cell = cell,
                        page = page,
                        pageCount = pageCount,
                        pinned = false,
                        pinnedCount = pinnedCount,
                        locked = locked,
                        onPhoto = onPhoto,
                        dragging = draggingId == cell.id,
                        slots = slots,
                        onDrop = onDrop,
                        onDragStart = onDragStart,
                        onDrag = onDrag,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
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
    locked: Boolean,
    onPhoto: Boolean,
    dragging: Boolean,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
    onDragStart: (String, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val startState = rememberUpdatedState(onDragStart)
    val moveState = rememberUpdatedState(onDrag)
    val endState = rememberUpdatedState(onDragEnd)
    val cancelState = rememberUpdatedState(onDragCancel)
    val clickState = rememberUpdatedState(cell.onClick)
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
                    } else if (pinnedCount < HomeTiles.MAX_PINNED) {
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
                }.pointerInput(cell.id, locked) {
                    if (locked) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        var overshoot = Offset.Zero
                        val dragged =
                            awaitTouchSlopOrCancellation(down.id) { change, over ->
                                change.consume()
                                overshoot += over
                            }
                        if (dragged == null) {
                            clickState.value()
                            return@awaitEachGesture
                        }
                        startState.value(cell.id, overshoot)
                        val finished =
                            drag(dragged.id) { change ->
                                moveState.value(change.positionChange())
                                change.consume()
                            }
                        if (finished) endState.value() else cancelState.value()
                    }
                },
    )
}

@Composable
private fun RowScope.ScreenButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    onPlace: (ClassicSlot) -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier =
            Modifier
                .weight(1f)
                .heightIn(min = MinTouchTarget)
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInRoot()
                    onPlace(ClassicSlot(label, bounds.left, bounds.top, bounds.right, bounds.bottom, pinned = false))
                },
        contentPadding = ButtonContentPadding,
    ) {
        ButtonLabel(label)
    }
}

@Composable
private fun ClassicDock(
    dock: List<HomeCell>,
    onPhoto: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        dock.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { cell ->
                    ClassicCell(cell, onPhoto, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
