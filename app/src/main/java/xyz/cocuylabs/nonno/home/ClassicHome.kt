package xyz.cocuylabs.nonno.home

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.NonnoSheet
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.dashedBorder
import xyz.cocuylabs.nonno.ui.theme.Elevation
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.StrokeSelected
import xyz.cocuylabs.nonno.ui.theme.asPhotoPlate
import kotlin.math.roundToInt

/**
 * The classic home's «Aspecto limpio» (plan 025): marks of 52, names of 18, no tray behind the fixed row, like an
 * ordinary launcher. Provided once around the board, read by every icon and by the word-width measure.
 */
internal val LocalCleanLook = staticCompositionLocalOf { false }

@Composable
internal fun ClassicBoard(
    pages: List<List<HomeCell>>,
    pinned: List<HomeCell>,
    locked: Boolean,
    fixedLayout: FixedLayout,
    pageColumns: Int,
    onPhoto: Boolean,
    onDrop: (String, ClassicDrop) -> Unit,
    onAddPage: (Int) -> Unit,
    onRemovePage: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onDiscardEmptyTail: () -> Unit = {},
    onFit: (ClassicFit) -> Unit = {},
    pagerHeight: Dp? = null,
    editActions: ClassicEditActions? = null,
    onOverflow: (Int) -> Unit = {},
) {
    // Only an unlocked home can remove, uninstall, or change the photo. The lock lives behind the PIN.
    val edit = editActions.takeIf { !locked }
    val clean = LocalCleanLook.current
    val editState = rememberUpdatedState(edit)
    var removeZone by remember { mutableStateOf<Rect?>(null) }
    var uninstallZone by remember { mutableStateOf<Rect?>(null) }
    val removeZoneState = rememberUpdatedState(removeZone)
    val uninstallZoneState = rememberUpdatedState(uninstallZone)
    val photoPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) editState.value?.onPickPhoto?.invoke(uri)
        }
    // Plan 025: with «Hoy» on, it is the pager's first page and every page of icons sits one further. Drops, new
    // and removed pages and the edge flip all keep counting pages of icons only, so «Hoy» never takes an icon.
    val today = LocalToday.current?.takeIf { it.page }
    val offset = if (today != null) 1 else 0
    val pagerState = rememberPagerState(initialPage = offset) { pages.size.coerceAtLeast(1) + offset }
    val scope = rememberCoroutineScope()
    val slots = remember { SnapshotStateMap<String, ClassicSlot>() }
    var pinnedZone by remember { mutableStateOf<ClassicSlot?>(null) }
    var workspace by remember { mutableStateOf<Rect?>(null) }
    var followNewPage by remember { mutableIntStateOf(-1) }
    var addedThisDrag by remember { mutableStateOf(false) }
    var spawnedPage by remember { mutableIntStateOf(-1) }
    var pressEdge by remember { mutableStateOf(ClassicEdge.NONE) }
    var edgeReady by remember { mutableStateOf(false) }
    var frozenDots by remember { mutableStateOf(0.dp) }
    var freezeDots by remember { mutableStateOf(false) }
    var dockPlaces by remember(fixedLayout) { mutableIntStateOf(fixedLayout.capacity) }
    val wordWidth = rememberLabelWordWidth()
    var dockFit by remember { mutableIntStateOf(FixedLayout.LINE_4.columns) }
    var pageFit by remember { mutableIntStateOf(PageColumns.FOUR.count) }
    val allNames = remember(pages, pinned) { (pages.flatten() + pinned).map { it.label } }
    LaunchedEffect(dockFit, pageFit) { onFit(ClassicFit(dockFit, pageFit)) }
    // Big text leaves fewer dock places: show the rest on the last screen, keep the saved choice.
    val (shownPages, shownPinned) = HomeTiles.fitDock(pages, pinned, dockPlaces)
    var pageMenu by remember { mutableStateOf(false) }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var origin by remember { mutableStateOf<ClassicSlot?>(null) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    val onToday = today != null && pagerState.currentPage < offset
    val page = (pagerState.currentPage - offset).coerceAtLeast(0)
    val showPinned = shownPinned.isNotEmpty() || draggingId != null
    val dragging = shownPages.flatten().plus(shownPinned).firstOrNull { it.id == draggingId }
    val pageState = rememberUpdatedState(page)
    val countState = rememberUpdatedState(shownPages.size)
    val onDropState = rememberUpdatedState(onDrop)
    val onDiscardState = rememberUpdatedState(onDiscardEmptyTail)
    val onHoldState = rememberUpdatedState { if (!locked) pageMenu = true }
    val haptic = LocalHapticFeedback.current
    val hapticState = rememberUpdatedState(haptic)
    val cellsState = rememberUpdatedState((shownPages.flatten() + shownPinned).associateBy { it.id })
    val pinnedZoneState = rememberUpdatedState(pinnedZone)
    val boardOriginState = rememberUpdatedState(boardOrigin)
    val workspaceState = rememberUpdatedState(workspace)
    val edgePx = with(LocalDensity.current) { Space.xxl.toPx() }
    val edgePxState = rememberUpdatedState(edgePx)
    val screenOf = stringResource(R.string.classic_screen_of, page + 1, shownPages.size)
    val addLabel = stringResource(R.string.classic_add_screen)
    val removeLabel = stringResource(R.string.classic_remove_this)
    val fixedLabel = stringResource(R.string.classic_fixed)

    LaunchedEffect(draggingId) {
        if (draggingId != null) {
            frozenDots = if (countState.value > 1) MinTouchTarget else 0.dp
            freezeDots = true
        } else {
            freezeDots = false
        }
    }

    LaunchedEffect(shownPages.size, followNewPage) {
        if (followNewPage in shownPages.indices) {
            pagerState.scrollToPage(followNewPage + offset)
            followNewPage = -1
        } else if (pagerState.currentPage > shownPages.lastIndex + offset) {
            pagerState.scrollToPage(shownPages.lastIndex.coerceAtLeast(0) + offset)
        }
    }

    LaunchedEffect(draggingId, dragOffset, page, shownPages.size) {
        if (draggingId == null) {
            addedThisDrag = false
            edgeReady = false
            return@LaunchedEffect
        }
        val area = workspace ?: return@LaunchedEffect
        val row = origin ?: return@LaunchedEffect
        val dock = pinnedZone

        fun edgeAt(at: Offset): ClassicEdge =
            classicPageEdge(
                fingerX = at.x,
                fingerY = at.y,
                left = area.left,
                top = area.top,
                right = area.right,
                bottom = area.bottom,
                rowTop = row.top,
                rowBottom = row.bottom,
                edgePx = edgePx,
                overDock = dock?.containsPoint(at) == true,
            )
        val point = finger ?: return@LaunchedEffect
        val edge = edgeAt(point)
        // An icon that already sits on the edge is not a drag onto that edge.
        if (!edgeReady && classicEdgeReady(pressEdge, edge)) edgeReady = true
        if (!edgeReady || edge == ClassicEdge.NONE) return@LaunchedEffect
        delay(320)
        if (draggingId == null) return@LaunchedEffect
        val still = finger ?: return@LaunchedEffect
        if (edgeAt(still) != edge) return@LaunchedEffect
        // scrollToPage stays in the follow effect. Doing it here gets cancelled as soon
        // as currentPage changes, so the pager snaps back and the other edge cannot return.
        if (edge == ClassicEdge.NEXT) {
            if (page < shownPages.lastIndex) {
                followNewPage = page + 1
            } else if (!addedThisDrag && shownPages.size < HomeTiles.MAX_PAGES) {
                addedThisDrag = true
                spawnedPage = shownPages.size
                followNewPage = shownPages.size
                onAddPage(page)
            }
        } else if (page > 0) {
            followNewPage = page - 1
        }
    }

    val gestures =
        if (pageMenu || onToday) {
            Modifier
        } else {
            Modifier.pointerInput(locked) {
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
                        // A short tap opens the app. Holding still, or moving, picks the icon up.
                        // Releasing after that hold must not open it: that press was for reordering.
                        down.consume()
                        val pointerId = down.id
                        var dragStart = Offset.Zero
                        var pickedUp = false
                        var open = false
                        try {
                            withTimeout(timeout) {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == pointerId }
                                    if (change == null || change.isConsumed) return@withTimeout
                                    change.consume()
                                    if (change.changedToUpIgnoreConsumed()) {
                                        open = true
                                        return@withTimeout
                                    }
                                    val delta = change.position - down.position
                                    val distance = delta.getDistance()
                                    if (distance > slop) {
                                        val proportion = (distance - slop) / distance
                                        dragStart = Offset(delta.x * proportion, delta.y * proportion)
                                        pickedUp = true
                                        return@withTimeout
                                    }
                                }
                            }
                        } catch (_: PointerEventTimeoutCancellationException) {
                            pickedUp = true
                            hapticState.value.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        if (open) {
                            cellsState.value[hit.id]?.onClick?.invoke()
                            return@awaitEachGesture
                        }
                        if (!pickedUp) return@awaitEachGesture
                        draggingId = hit.id
                        origin = hit
                        dragOffset = dragStart
                        val start = boardOriginState.value + down.position
                        finger = start
                        val area = workspaceState.value
                        val dock = pinnedZoneState.value
                        pressEdge =
                            if (area == null) {
                                ClassicEdge.NONE
                            } else {
                                classicPageEdge(
                                    fingerX = start.x,
                                    fingerY = start.y,
                                    left = area.left,
                                    top = area.top,
                                    right = area.right,
                                    bottom = area.bottom,
                                    rowTop = hit.top,
                                    rowBottom = hit.bottom,
                                    edgePx = edgePxState.value,
                                    overDock = dock?.containsPoint(start) == true,
                                )
                            }
                        edgeReady = false
                        val finished =
                            drag(pointerId) { change ->
                                dragOffset += change.positionChange()
                                finger = boardOriginState.value + change.position
                                change.consume()
                            }
                        val id = draggingId
                        val point = finger
                        val currentPage = pageState.value
                        val zone = pinnedZoneState.value
                        val currentSlots = slots.values.toList()
                        draggingId = null
                        dragOffset = Offset.Zero
                        origin = null
                        finger = null
                        // A new screen shifts the layout and can cancel the gesture. The finger
                        // was already on the fixed row, so that release still pins the icon.
                        val onFixed = point != null && zone?.containsPoint(point) == true
                        val spawned = spawnedPage
                        spawnedPage = -1
                        val actions = editState.value
                        val target =
                            if (actions != null && id != null && point != null && finished) {
                                editTarget(point, removeZoneState.value, uninstallZoneState.value)
                            } else {
                                null
                            }
                        removeZone = null
                        uninstallZone = null
                        if (actions != null && id != null) {
                            if (target == EditTarget.REMOVE) actions.onHide(id)
                            if (target == EditTarget.UNINSTALL && actions.canUninstall(id)) actions.onUninstall(id)
                        }
                        val drop =
                            if (target == null && id != null && point != null && (finished || onFixed)) {
                                HomeTiles.resolveDrop(point.x, point.y, currentPage, id, currentSlots, zone)
                            } else {
                                null
                            }
                        if (id != null && drop != null) onDropState.value(id, drop)
                        val usedSpawned =
                            spawned >= 0 &&
                                when (drop) {
                                    is ClassicDrop.End -> drop.page == spawned
                                    is ClassicDrop.Before -> drop.page == spawned
                                    else -> false
                                }
                        if (spawned >= 0 && !usedSpawned) onDiscardState.value()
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
            }
        }
    Box(
        modifier
            .onGloballyPositioned { boardOrigin = it.positionInRoot() }
            .then(gestures),
    ) {
        val point = finger
        val overDock = point != null && pinnedZone?.containsPoint(point) == true
        val row = origin
        val area = workspace
        val fingerEdge =
            if (point == null || row == null || area == null) {
                ClassicEdge.NONE
            } else {
                classicPageEdge(
                    fingerX = point.x,
                    fingerY = point.y,
                    left = area.left,
                    top = area.top,
                    right = area.right,
                    bottom = area.bottom,
                    rowTop = row.top,
                    rowBottom = row.bottom,
                    edgePx = edgePx,
                    overDock = overDock,
                )
            }
        val pageEdge = if (classicEdgeReady(pressEdge, fingerEdge, edgeReady)) fingerEdge else ClassicEdge.NONE
        val hoverId =
            if (point == null || overDock) {
                null
            } else {
                slots.values.firstOrNull { it.id != draggingId && !it.pinned && it.containsPoint(point) }?.id
            }
        val pinnedHover =
            if (point == null || !overDock) {
                null
            } else {
                slots.values.firstOrNull { it.pinned && it.id != draggingId && it.containsPoint(point) }?.id
            }
        val boardHeight = if (pagerHeight == null) Modifier.fillMaxHeight() else Modifier
        Column(Modifier.fillMaxWidth().then(boardHeight), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            val pagerSize = if (pagerHeight == null) Modifier.weight(1f) else Modifier.height(pagerHeight)
            // Dots sit on the page, not between the page and the fixed row. Inserting
            // them in the column pushed that row down mid-drag, so the release missed it.
            Box(Modifier.then(pagerSize).fillMaxWidth()) {
                val dotsSpace =
                    if (freezeDots) {
                        frozenDots
                    } else if (shownPages.size + offset > 1) {
                        MinTouchTarget
                    } else {
                        0.dp
                    }
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = draggingId == null,
                    verticalAlignment = Alignment.Top,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(bottom = dotsSpace)
                            .onGloballyPositioned { workspace = it.boundsInRoot() }
                            .semantics {
                                contentDescription = screenOf
                                if (locked || onToday) return@semantics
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
                    if (today != null && index < offset) {
                        TodayPage(today, Modifier.fillMaxSize())
                        return@HorizontalPager
                    }
                    PageGrid(
                        edit = edit,
                        cells = shownPages.getOrNull(index - offset).orEmpty(),
                        page = index - offset,
                        pageCount = shownPages.size,
                        pinnedCount = shownPinned.size,
                        pinLimit = dockPlaces,
                        pageColumns = pageColumns,
                        locked = locked,
                        onPhoto = onPhoto,
                        draggingId = draggingId,
                        armedId = hoverId,
                        slots = slots,
                        onDrop = onDrop,
                        fitNames = allNames,
                        onPageFit = { if (pageFit != it) pageFit = it },
                        // Only a page that shows just its own icons: big text can lend the last page fixed icons
                        // that did not fit the dock, and those are not the page's to move.
                        onOverflow =
                            (index - offset).let { appPage ->
                                if (shownPages.getOrNull(appPage)?.size == pages.getOrNull(appPage)?.size) {
                                    { onOverflow(appPage) }
                                } else {
                                    null
                                }
                            },
                    )
                }
                PageDots(
                    count = shownPages.size + offset,
                    current = pagerState.currentPage,
                    onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
                    modifier = Modifier.align(Alignment.BottomCenter),
                    todayFirst = today != null,
                )
                val dragged = draggingId
                // Drawn over the bottom of the page, right above the fixed row. Putting them in the
                // column would push the fixed row down mid-drag and the release would miss it.
                EditTargets(
                    visible = edit != null && dragged != null,
                    canUninstall = edit != null && dragged != null && edit.canUninstall(dragged),
                    overRemove = point != null && removeZone?.contains(point) == true,
                    overUninstall = point != null && uninstallZone?.contains(point) == true,
                    onRemoveBounds = { removeZone = it },
                    onUninstallBounds = { uninstallZone = it },
                    modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f),
                )
                if (pageEdge != ClassicEdge.NONE && row != null && area != null) {
                    val bandTop = (row.top - area.top).coerceAtLeast(0f)
                    val bandHeight = (row.bottom - row.top).coerceAtLeast(0f)
                    Box(
                        Modifier
                            .align(
                                if (pageEdge == ClassicEdge.NEXT) Alignment.TopEnd else Alignment.TopStart,
                            ).offset(y = with(LocalDensity.current) { bandTop.toDp() })
                            .width(Space.xxl)
                            .height(with(LocalDensity.current) { bandHeight.toDp() })
                            .background(hoverWash(), RoundedCornerShape(Radius.icon)),
                    )
                }
            }
            if (showPinned) {
                BoxWithConstraints(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget)
                            .background(
                                when {
                                    // The clean look has no tray; a dragged icon still shows where it can land.
                                    clean && draggingId == null -> Color.Transparent

                                    onPhoto -> MaterialTheme.colorScheme.background.asPhotoPlate()

                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                RoundedCornerShape(Radius.card),
                            ).then(
                                if (draggingId != null) {
                                    Modifier.dashedBorder(
                                        Stroke,
                                        if (overDock) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        Radius.card,
                                    )
                                } else {
                                    Modifier
                                },
                            ).padding(Space.xs)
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
                            }.semantics { contentDescription = fixedLabel },
                ) {
                    val columns =
                        visibleColumns(
                            availableWidthDp = maxWidth.value,
                            fontScale = LocalDensity.current.fontScale,
                            chosenColumns = fixedLayout.columns,
                            names = pinned.map { it.label },
                            textInsetDp = if (onPhoto) 12f else 0f,
                            wordWidthDp = wordWidth,
                        )
                    val places = (columns * fixedLayout.rows).coerceIn(1, fixedLayout.capacity)
                    if (dockPlaces != places) dockPlaces = places
                    if (dockFit != columns) dockFit = columns
                    val mark = iconSizeDp(cellWidthDp(maxWidth.value, columns)).dp
                    val cell = (maxWidth - Space.xs * (columns - 1)) / columns
                    val zone = pinnedZone
                    val fingerColumn =
                        if (overDock && zone != null) {
                            val span = (zone.right - zone.left).coerceAtLeast(1f)
                            ((point.x - zone.left) / span * columns)
                                .toInt()
                                .coerceIn(0, columns - 1)
                        } else {
                            null
                        }
                    val rows = shownPinned.chunked(columns).ifEmpty { listOf(emptyList()) }
                    Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(Space.xs),
                            ) {
                                row.forEach { icon ->
                                    MovableIcon(
                                        cell = icon,
                                        page = 0,
                                        pageCount = shownPages.size,
                                        pinned = true,
                                        pinnedCount = shownPinned.size,
                                        pinLimit = places,
                                        locked = locked,
                                        onPhoto = onPhoto,
                                        dragging = draggingId == icon.id,
                                        armed = pinnedHover == icon.id,
                                        slots = slots,
                                        onDrop = onDrop,
                                        iconSize = mark,
                                        modifier = Modifier.width(cell).fillMaxHeight(),
                                        edit = edit,
                                    )
                                }
                                repeat(columns - row.size) { index ->
                                    if (draggingId != null) {
                                        val active = fingerColumn == row.size + index
                                        Box(
                                            Modifier
                                                .width(cell)
                                                .fillMaxHeight()
                                                .heightIn(min = mark)
                                                .background(
                                                    if (active) hoverWash() else Color.Transparent,
                                                    RoundedCornerShape(Radius.icon),
                                                ).border(
                                                    Stroke,
                                                    if (active) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outline
                                                    },
                                                    RoundedCornerShape(Radius.icon),
                                                ),
                                        )
                                    } else {
                                        Spacer(Modifier.width(cell))
                                    }
                                }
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
                canAdd = shownPages.size < HomeTiles.MAX_PAGES,
                canRemove = shownPages.size > 1,
                onAdd = {
                    pageMenu = false
                    followNewPage = page + 1
                    onAddPage(page)
                },
                onRemove = {
                    pageMenu = false
                    onRemovePage(page)
                },
                onChangePhoto =
                    edit?.let {
                        {
                            pageMenu = false
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        }
                    },
                onRemovePhoto =
                    edit?.takeIf { onPhoto }?.let { actions ->
                        {
                            pageMenu = false
                            actions.onRemovePhoto()
                        }
                    },
                onClose = { pageMenu = false },
            )
        }
    }
}

private fun ClassicSlot.containsPoint(point: Offset): Boolean = point.x in left..right && point.y in top..bottom

internal enum class ClassicEdge { NONE, PREVIOUS, NEXT }

@Composable
private fun hoverWash(): Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)

/**
 * The side edge turns the page only while the finger is still in the row it
 * picked up. Dropping below that row is for another row or the fixed bar.
 */
internal fun classicPageEdge(
    fingerX: Float,
    fingerY: Float,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    rowTop: Float,
    rowBottom: Float,
    edgePx: Float,
    overDock: Boolean,
): ClassicEdge {
    if (overDock) return ClassicEdge.NONE
    if (fingerY < top || fingerY > bottom) return ClassicEdge.NONE
    if (fingerY < rowTop || fingerY > rowBottom) return ClassicEdge.NONE
    if (fingerX > right - edgePx) return ClassicEdge.NEXT
    if (fingerX < left + edgePx) return ClassicEdge.PREVIOUS
    return ClassicEdge.NONE
}

/** A press that starts on an edge is not a drag onto it. The finger has to leave that edge first. */
internal fun classicEdgeReady(
    pressEdge: ClassicEdge,
    edge: ClassicEdge,
    ready: Boolean = false,
): Boolean = ready || edge != pressEdge

internal fun classicRowCount(
    icons: Int,
    columns: Int,
): Int = if (icons <= 0) 1 else (icons + columns - 1) / columns

@Composable
private fun PageGrid(
    edit: ClassicEditActions?,
    cells: List<HomeCell>,
    page: Int,
    pageCount: Int,
    pinnedCount: Int,
    pinLimit: Int,
    pageColumns: Int,
    locked: Boolean,
    onPhoto: Boolean,
    draggingId: String?,
    armedId: String?,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
    fitNames: List<String> = emptyList(),
    onPageFit: (Int) -> Unit = {},
    onOverflow: (() -> Unit)? = null,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wordWidth = rememberLabelWordWidth()
        // Options shows how many columns fit for every name on every screen, not just the chosen count.
        val fit =
            visibleColumns(
                availableWidthDp = maxWidth.value,
                fontScale = LocalDensity.current.fontScale,
                chosenColumns = PageColumns.FOUR.count,
                names = fitNames,
                textInsetDp = if (onPhoto) 12f else 0f,
                wordWidthDp = wordWidth,
            )
        LaunchedEffect(fit) { onPageFit(fit) }
        val columns =
            visibleColumns(
                availableWidthDp = maxWidth.value,
                fontScale = LocalDensity.current.fontScale,
                chosenColumns = pageColumns,
                names = cells.map { it.label },
                textInsetDp = if (onPhoto) 12f else 0f,
                wordWidthDp = wordWidth,
            )
        val icon = iconSizeDp(cellWidthDp(maxWidth.value, columns)).dp
        val scroll = rememberScrollState()
        // Plan 028: a page that would scroll sends its last icon to the next page; nothing hides below the fold.
        LaunchedEffect(scroll.maxValue, cells.size, draggingId, columns) {
            if (onOverflow != null && draggingId == null && scroll.maxValue > 0 && cells.size > columns) onOverflow()
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll, enabled = draggingId == null),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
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
                            armed = armedId == cell.id,
                            slots = slots,
                            onDrop = onDrop,
                            iconSize = icon,
                            modifier = Modifier.weight(1f),
                            edit = edit,
                        )
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/**
 * Thin filled dots drawn close together, like an ordinary launcher's (JC, 2026-12-29: outlined and 56 apart looked
 * rough). What is touched is not the dot: the row splits into one equal share per page, far wider than 56, so a tap
 * left of center goes to the page on the left. With «Hoy» (plan 025) its sun takes the first dot's place.
 */
@Composable
private fun PageDots(
    count: Int,
    current: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    todayFirst: Boolean = false,
) {
    if (count <= 1) return
    Box(modifier.fillMaxWidth().height(MinTouchTarget)) {
        Row(Modifier.fillMaxSize()) {
            repeat(count) { index ->
                val label =
                    if (todayFirst && index == 0) {
                        stringResource(R.string.today_title)
                    } else {
                        stringResource(R.string.classic_screen, index + 1)
                    }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics {
                            contentDescription = label
                            selected = index == current
                        }.clickable { onSelect(index) },
                )
            }
        }
        Row(
            modifier = Modifier.align(Alignment.Center).clearAndSetSemantics {},
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(count) { index ->
                val on = index == current
                val scheme = MaterialTheme.colorScheme
                val color = if (on) scheme.onBackground else scheme.onSurfaceVariant
                if (todayFirst && index == 0) {
                    Icon(
                        painterResource(R.drawable.ic_tile_today),
                        contentDescription = null,
                        modifier = Modifier.size(Space.md),
                        tint = color,
                    )
                } else {
                    Box(
                        Modifier
                            .height(Space.xs)
                            .width(if (on) Space.lg else Space.xs)
                            .background(color, CircleShape),
                    )
                }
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
    onChangePhoto: (() -> Unit)? = null,
    onRemovePhoto: (() -> Unit)? = null,
) {
    val atMax = !canAdd
    NonnoSheet(
        title = stringResource(R.string.classic_pages_title),
        onClose = onClose,
        closeLabel = stringResource(R.string.classic_pages_close),
        actions = {
            if (canAdd) WideButton(stringResource(R.string.classic_add_screen), onAdd, filled = false)
            if (canRemove) WideButton(stringResource(R.string.classic_remove_this), onRemove, filled = false)
            if (onChangePhoto !=
                null
            ) {
                WideButton(stringResource(R.string.classic_photo_change), onChangePhoto, filled = false)
            }
            if (onRemovePhoto !=
                null
            ) {
                WideButton(stringResource(R.string.classic_photo_remove), onRemovePhoto, filled = false)
            }
        },
    ) {
        Text(
            stringResource(if (atMax) R.string.classic_pages_full else R.string.classic_pages_body),
            style = NonnoType.body,
        )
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
    modifier: Modifier = Modifier,
    armed: Boolean = false,
    slots: SnapshotStateMap<String, ClassicSlot>,
    onDrop: (String, ClassicDrop) -> Unit,
    iconSize: Dp,
    edit: ClassicEditActions? = null,
) {
    val fix = stringResource(R.string.classic_fix)
    val removeLabel = stringResource(R.string.classic_drop_remove)
    val uninstallLabel = stringResource(R.string.classic_drop_uninstall)
    val unfix = stringResource(R.string.classic_unfix)
    val previous = stringResource(R.string.classic_previous)
    val next = stringResource(R.string.classic_next)
    DisposableEffect(cell.id) {
        onDispose { slots.remove(cell.id) }
    }
    ClassicCell(
        cell = cell,
        // The fixed bar is already a plate. A second one would stack and hide the photo.
        onPhoto = onPhoto && !pinned,
        iconSize = iconSize,
        clicks = locked,
        modifier =
            modifier
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInRoot()
                    slots[cell.id] =
                        ClassicSlot(cell.id, bounds.left, bounds.top, bounds.right, bounds.bottom, pinned)
                }.then(
                    if (armed) {
                        Modifier.background(hoverWash(), RoundedCornerShape(Radius.icon))
                    } else {
                        Modifier
                    },
                ).graphicsLayer { alpha = if (dragging) 0.35f else 1f }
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
                    if (edit != null) {
                        actions +=
                            CustomAccessibilityAction(removeLabel) {
                                edit.onHide(cell.id)
                                true
                            }
                        if (edit.canUninstall(cell.id)) {
                            actions +=
                                CustomAccessibilityAction(uninstallLabel) {
                                    edit.onUninstall(cell.id)
                                    true
                                }
                        }
                    }
                    customActions = actions
                },
    )
}

/**
 * Real width of one word in the icon-name font, in dp, at the current text size.
 * The average-letter guess let "Messages" break into "Message / s" on a 411 dp phone.
 */
@Composable
private fun rememberLabelWordWidth(): (String) -> Float {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = if (LocalCleanLook.current) NonnoType.iconNameClean else NonnoType.iconName
    return remember(measurer, density, style) {
        val cache = HashMap<String, Float>()
        val measure: (String) -> Float = { word ->
            cache.getOrPut(word) {
                with(density) {
                    measurer
                        .measure(word, style, softWrap = false, maxLines = 1)
                        .size.width
                        .toDp()
                        .value
                }
            }
        }
        measure
    }
}

/** What an unlocked classic home can do beyond moving icons. */
class ClassicEditActions(
    val onHide: (String) -> Unit,
    val canUninstall: (String) -> Boolean,
    val onUninstall: (String) -> Unit,
    val onPickPhoto: (Uri) -> Unit,
    val onRemovePhoto: () -> Unit,
)

private enum class EditTarget { REMOVE, UNINSTALL }

private fun editTarget(
    point: Offset,
    remove: Rect?,
    uninstall: Rect?,
): EditTarget? =
    when {
        remove?.contains(point) == true -> EditTarget.REMOVE
        uninstall?.contains(point) == true -> EditTarget.UNINSTALL
        else -> null
    }

/** Drop zones between the page and the fixed row while an icon is lifted. Icon and words, no hidden meaning. */
@Composable
private fun EditTargets(
    visible: Boolean,
    canUninstall: Boolean,
    overRemove: Boolean,
    overUninstall: Boolean,
    onRemoveBounds: (Rect?) -> Unit,
    onUninstallBounds: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut(),
    ) {
        DisposableEffect(Unit) {
            onDispose {
                onRemoveBounds(null)
                onUninstallBounds(null)
            }
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = Space.xs),
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            EditTarget(
                label = stringResource(R.string.classic_drop_remove),
                icon = R.drawable.ic_drop_remove,
                danger = false,
                over = overRemove,
                onBounds = onRemoveBounds,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            if (canUninstall) {
                EditTarget(
                    label = stringResource(R.string.classic_drop_uninstall),
                    icon = R.drawable.ic_drop_uninstall,
                    danger = true,
                    over = overUninstall,
                    onBounds = onUninstallBounds,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

/**
 * A raised card from the design system. Under the finger it fills in (danger fills red)
 * and grows a little, so the drop target is clear without relying on color alone.
 */
@Composable
private fun EditTarget(
    label: String,
    icon: Int,
    danger: Boolean,
    over: Boolean,
    onBounds: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    val colors = MaterialTheme.colorScheme
    val accent = if (danger) colors.error else colors.primary
    val container =
        when {
            over && danger -> colors.error
            over -> surfaces.selected
            danger -> surfaces.danger
            else -> surfaces.raised
        }
    val content =
        when {
            over && danger -> colors.onError
            danger -> colors.error
            else -> surfaces.onRaised
        }
    val scale by animateFloatAsState(if (over) 1.04f else 1f, label = "dropTargetScale")
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.heightIn(min = Measure.row)
                .shadow(Elevation.raised, shape)
                .background(container, shape)
                .border(if (over) StrokeSelected else Stroke, accent, shape)
                .onGloballyPositioned { onBounds(it.boundsInRoot()) }
                .padding(horizontal = Space.sm, vertical = Space.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xxs, Alignment.CenterVertically),
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(Measure.mark),
            colorFilter = ColorFilter.tint(content),
        )
        Text(
            label,
            style = NonnoType.body.copy(fontWeight = FontWeight.Bold, hyphens = Hyphens.None),
            color = content,
            textAlign = TextAlign.Center,
        )
    }
}
