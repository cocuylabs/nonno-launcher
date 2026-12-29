package xyz.cocuylabs.nonno.home

/** Saved home-button order. An empty order means the default has never been changed. */
data class StoredHomeTiles(
    val order: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    /** Classic screens. Basic ignores this and uses [order]. */
    val pageCount: Int = 1,
    /** Classic icons that stay on every screen, in dock order. */
    val pinned: List<String> = emptyList(),
    /** Classic icons that are not pinned, one list per screen. Empty means "not arranged yet". */
    val pages: List<List<String>> = emptyList(),
)

/** How the fixed apps sit under the classic screens. The helper picks one in Options. */
enum class FixedLayout(
    val columns: Int,
    val rows: Int,
) {
    LINE_4(columns = 4, rows = 1),
    GRID_4(columns = 4, rows = 2),
    ;

    val capacity: Int get() = columns * rows

    companion object {
        fun fromName(
            raw: String?,
            fallback: FixedLayout = LINE_4,
        ): FixedLayout =
            when (raw) {
                // The fixed row used to offer two columns. Rows are the only choice now; columns are what fits.
                "LINE_2" -> LINE_4

                "GRID_2" -> GRID_4

                else -> entries.firstOrNull { it.name == raw } ?: fallback
            }
    }
}

/** What the classic home measured: icons per dock row and columns per screen that fit right now. */
data class ClassicFit(
    val dockColumns: Int,
    val pageColumns: Int,
)

/** How many columns a classic screen uses. Rows are however many fit. */
enum class PageColumns(
    val count: Int,
) {
    FOUR(4),
    THREE(3),
    TWO(2),
    ONE(1),
    ;

    companion object {
        fun fromStored(raw: String?): PageColumns =
            when (raw) {
                FOUR.name, "4", "LINE_4", "GRID_4" -> FOUR
                THREE.name, "3" -> THREE
                TWO.name, "2", "LINE_2", "GRID_2" -> TWO
                ONE.name, "1" -> ONE
                else -> FOUR
            }
    }
}

/** Where a classic icon was dropped. */
sealed interface ClassicDrop {
    data class Before(
        val page: Int,
        val beforeId: String,
    ) : ClassicDrop

    data class End(
        val page: Int,
    ) : ClassicDrop

    data class BeforePinned(
        val beforeId: String,
    ) : ClassicDrop

    data object Pin : ClassicDrop
}

/** A slot on the classic home, in root coordinates, used only to decide a drop. */
data class ClassicSlot(
    val id: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val pinned: Boolean,
)

sealed interface HomeTile {
    data object Phone : HomeTile

    data object Messages : HomeTile

    data object Camera : HomeTile

    data object Photos : HomeTile

    data object Family : HomeTile

    data object Sos : HomeTile

    data object Delivery : HomeTile

    data object Storage : HomeTile

    data object Help : HomeTile

    data object Favorites : HomeTile

    data object ScamCheck : HomeTile

    data object Torch : HomeTile

    data object Magnifier : HomeTile

    /** Plan 025: a button on the basic home; on the classic it is the first page instead. */
    data object Today : HomeTile

    data object News : HomeTile

    data class App(
        val packageName: String,
    ) : HomeTile
}

/**
 * Which buttons show, and in what order.
 * Any button can be turned off. Each one sits on a screen or stays fixed.
 * There is no maximum until JC confirms one.
 */
object HomeTiles {
    const val PHONE = "phone"
    const val MESSAGES = "messages"
    const val CAMERA = "camera"
    const val PHOTOS = "photos"
    const val FAMILY = "family"
    const val SOS = "sos"
    const val DELIVERY = "delivery"
    const val STORAGE = "storage"
    const val HELP = "help"
    const val FAVORITES = "favorites"
    const val SCAM_CHECK = "scam_check"
    const val TORCH = "torch"
    const val MAGNIFIER = "magnifier"
    const val TODAY = "today"
    const val NEWS = "news"
    const val MAX_PAGES = 5
    const val MAX_PINNED = 8

    val DEFAULT: List<String> =
        listOf(PHONE, MESSAGES, CAMERA, PHOTOS, FAMILY, SOS, HELP)

    /** Nonno's own buttons that start hidden; the helper shows them from Tools or «Botones del inicio» (plan 022). */
    val OPTIONAL: List<String> = listOf(DELIVERY, STORAGE, FAVORITES, SCAM_CHECK, TORCH, MAGNIFIER, TODAY, NEWS)

    /** The factory home before plan 022, which still had Delivery and Storage. */
    private val BEFORE_TOOLS: List<String> =
        listOf(PHONE, MESSAGES, CAMERA, PHOTOS, FAMILY, SOS, DELIVERY, STORAGE, HELP)

    /** Whether [id] is on the home screen now, for the «Mostrar en el inicio» rows. */
    fun isShown(
        stored: StoredHomeTiles,
        id: String,
    ): Boolean = id in reconcile(stored, emptySet()).order

    /**
     * Rule 13 (plan 022, D3): on a phone that updates, Delivery and Storage stay where they were. An untouched
     * layout gets the old factory order written down; a saved one keeps them unless the helper hid them.
     * A new install keeps [stored] as it is, so both start hidden.
     */
    fun keepAfterUpdate(
        stored: StoredHomeTiles,
        updated: Boolean,
    ): StoredHomeTiles {
        if (!updated) return stored
        val order = stored.order.ifEmpty { BEFORE_TOOLS }
        val missing = listOf(DELIVERY, STORAGE).filter { it !in order && it !in stored.hidden }
        return stored.copy(order = order + missing)
    }

    private const val APP_PREFIX = "app:"

    fun appId(packageName: String): String = APP_PREFIX + packageName

    /** The package behind an app icon, or null for Nonno's own buttons. */
    fun packageOf(id: String): String? =
        id.takeIf { it.startsWith(APP_PREFIX) }?.removePrefix(APP_PREFIX)?.takeIf { it.isNotEmpty() }

    fun reconcile(
        stored: StoredHomeTiles,
        extraPackages: Set<String>,
        pinLimit: Int = FixedLayout.LINE_4.capacity,
    ): StoredHomeTiles {
        val extras = extraPackages.map(::appId).toSet()
        val known = DEFAULT.toSet() + OPTIONAL + extras
        val source = stored.order.ifEmpty { DEFAULT }
        val hidden = stored.hidden.filter { it in known }.toSet() + OPTIONAL.filter { it !in source }
        val kept =
            source
                .filter { it in known && it !in hidden }
                .distinct()
        val missing = DEFAULT.filter { it !in kept && it !in hidden }
        val arrived =
            extras
                .filter { it !in source && it !in hidden }
                .sorted()
        val order = kept + missing + arrived
        return arrange(stored, order, hidden, pinLimit)
    }

    /**
     * Which classic slot the finger landed on. [x] and [y] are the finger, not the
     * center of the icon. A drop that is still inside the icon being dragged returns
     * null so a small slip does not reorder. The fixed band wins over the page once
     * the finger is inside it, including its empty slots.
     */
    fun resolveDrop(
        x: Float,
        y: Float,
        page: Int,
        draggedId: String,
        slots: List<ClassicSlot>,
        pinnedZone: ClassicSlot?,
    ): ClassicDrop? {
        fun contains(slot: ClassicSlot): Boolean = x in slot.left..slot.right && y in slot.top..slot.bottom
        if (pinnedZone != null && contains(pinnedZone)) {
            val pinnedHit = slots.firstOrNull { it.pinned && it.id != draggedId && contains(it) }
            return if (pinnedHit != null) ClassicDrop.BeforePinned(pinnedHit.id) else ClassicDrop.Pin
        }
        val own = slots.firstOrNull { it.id == draggedId }
        if (own != null && contains(own)) return null
        val hit = slots.firstOrNull { !it.pinned && it.id != draggedId && contains(it) }
        if (hit != null) return ClassicDrop.Before(page, hit.id)
        return ClassicDrop.End(page)
    }

    fun addPage(layout: StoredHomeTiles): StoredHomeTiles = addPageAfter(layout, filledPages(layout).lastIndex)

    /**
     * A classic page shows more than fits: its last icon moves to the start of the next page, a new one if needed, so
     * nothing hides below the fold (plan 028; on a Xiaomi a shown «Noticias» sat tenth on a page of nine). Called again
     * while the page still overflows. At the page limit nothing moves and the page scrolls, as before.
     */
    fun spill(
        layout: StoredHomeTiles,
        page: Int,
        pinLimit: Int = FixedLayout.LINE_4.capacity,
    ): StoredHomeTiles {
        val pages = filledPages(layout)
        val last = pages.getOrNull(page)?.lastOrNull() ?: return layout
        if (pages.getOrNull(page)?.size == 1) return layout
        val room = if (page + 1 < pages.size) layout else addPageAfter(layout, page)
        val next = filledPages(room).getOrNull(page + 1) ?: return layout
        val drop = next.firstOrNull()?.let { ClassicDrop.Before(page + 1, it) } ?: ClassicDrop.End(page + 1)
        return applyDrop(room, last, drop, pinLimit)
    }

    fun addPageAfter(
        layout: StoredHomeTiles,
        index: Int,
    ): StoredHomeTiles {
        val pages = filledPages(layout).toMutableList()
        if (pages.size >= MAX_PAGES) return layout.copy(pages = pages, pageCount = pages.size)
        val at = (index + 1).coerceIn(0, pages.size)
        pages.add(at, emptyList())
        return layout.copy(pages = pages, pageCount = pages.size)
    }

    fun removePage(
        layout: StoredHomeTiles,
        index: Int,
    ): StoredHomeTiles {
        val pages = filledPages(layout)
        if (pages.size <= 1 || index !in pages.indices) {
            return layout.copy(pages = pages, pageCount = pages.size)
        }
        val kept = pages.toMutableList()
        val icons = kept.removeAt(index)
        val target = if (index == 0) 0 else index - 1
        kept[target] = kept[target] + icons
        val parked = parkPhone(kept, layout.pinned)
        return layout.copy(pages = parked, pageCount = parked.size)
    }

    /** Drops a blank screen left behind when a drag opens one and the icon lands elsewhere. */
    fun withoutEmptyTail(layout: StoredHomeTiles): StoredHomeTiles {
        if (layout.pageCount <= 1) return layout
        val pages = filledPages(layout)
        if (pages.lastOrNull().isNullOrEmpty()) {
            return removeLastPage(layout.copy(pages = pages, pageCount = pages.size))
        }
        return layout
    }

    fun removeLastPage(layout: StoredHomeTiles): StoredHomeTiles {
        val pages = filledPages(layout)
        if (pages.size <= 1) return layout.copy(pages = pages, pageCount = pages.size)
        val merged = pages[pages.lastIndex - 1] + pages.last()
        val next = parkPhone(pages.dropLast(2) + listOf(merged), layout.pinned)
        return layout.copy(pages = next, pageCount = next.size)
    }

    fun removeEmptiedPages(
        before: StoredHomeTiles,
        after: StoredHomeTiles,
    ): StoredHomeTiles {
        val previous = filledPages(before)
        val next = filledPages(after)
        if (previous.size != next.size) return after.copy(pages = next, pageCount = next.size)
        val kept =
            next.filterIndexed { index, page ->
                page.isNotEmpty() || previous.getOrElse(index) { emptyList() }.isEmpty()
            }
        val pages = kept.ifEmpty { listOf(emptyList()) }
        return after.copy(pages = pages, pageCount = pages.size)
    }

    /**
     * What the screen shows when big text leaves fewer dock places than the helper chose:
     * the pins that fit stay in the dock, the rest appear at the end of the last screen.
     * Display only. The saved choice is untouched, so the icons return when the text shrinks.
     */
    fun <T> fitDock(
        pages: List<List<T>>,
        pinned: List<T>,
        places: Int,
    ): Pair<List<List<T>>, List<T>> {
        val limit = places.coerceIn(1, MAX_PINNED)
        if (pinned.size <= limit) return pages to pinned
        val overflow = pinned.drop(limit)
        val shownPages = if (pages.isEmpty()) listOf(overflow) else pages.dropLast(1) + listOf(pages.last() + overflow)
        return shownPages to pinned.take(limit)
    }

    fun applyDrop(
        layout: StoredHomeTiles,
        id: String,
        drop: ClassicDrop,
        pinLimit: Int = FixedLayout.LINE_4.capacity,
    ): StoredHomeTiles {
        if (id !in layout.order) return layout
        val pages = filledPages(layout).map { it.toMutableList() }
        return when (drop) {
            is ClassicDrop.Before -> {
                moveTo(layout, pages, id, drop.page, drop.beforeId)
            }

            is ClassicDrop.End -> {
                moveTo(layout, pages, id, drop.page, null)
            }

            is ClassicDrop.BeforePinned -> {
                pinAt(layout, pages, id, drop.beforeId, pinLimit)
            }

            ClassicDrop.Pin -> {
                pinAt(layout, pages, id, null, pinLimit)
            }
        }
    }

    fun move(
        order: List<String>,
        id: String,
        up: Boolean,
    ): List<String> {
        val index = order.indexOf(id)
        if (index < 0) return order
        val target = if (up) index - 1 else index + 1
        if (target !in order.indices) return order
        val next = order.toMutableList()
        val item = next.removeAt(index)
        next.add(target, item)
        return next
    }

    fun hide(
        layout: StoredHomeTiles,
        id: String,
    ): StoredHomeTiles {
        if (id !in layout.order) return layout
        return layout.copy(
            order = layout.order.filter { it != id },
            hidden = layout.hidden + id,
            pinned = layout.pinned.filter { it != id },
            pages = layout.pages.map { page -> page.filter { it != id } },
        )
    }

    fun show(
        layout: StoredHomeTiles,
        id: String,
    ): StoredHomeTiles {
        val order = if (id in layout.order) layout.order else layout.order + id
        return layout.copy(order = order, hidden = layout.hidden - id)
    }

    fun drop(
        layout: StoredHomeTiles,
        id: String,
    ): StoredHomeTiles =
        layout.copy(
            order = layout.order.filter { it != id },
            hidden = layout.hidden - id,
            pinned = layout.pinned.filter { it != id },
            pages = layout.pages.map { page -> page.filter { it != id } },
        )

    fun toTile(id: String): HomeTile? =
        when (id) {
            PHONE -> {
                HomeTile.Phone
            }

            MESSAGES -> {
                HomeTile.Messages
            }

            CAMERA -> {
                HomeTile.Camera
            }

            PHOTOS -> {
                HomeTile.Photos
            }

            FAMILY -> {
                HomeTile.Family
            }

            SOS -> {
                HomeTile.Sos
            }

            DELIVERY -> {
                HomeTile.Delivery
            }

            STORAGE -> {
                HomeTile.Storage
            }

            HELP -> {
                HomeTile.Help
            }

            FAVORITES -> {
                HomeTile.Favorites
            }

            SCAM_CHECK -> {
                HomeTile.ScamCheck
            }

            TORCH -> {
                HomeTile.Torch
            }

            MAGNIFIER -> {
                HomeTile.Magnifier
            }

            TODAY -> {
                HomeTile.Today
            }

            NEWS -> {
                HomeTile.News
            }

            else -> {
                if (!id.startsWith(APP_PREFIX)) return null
                val packageName = id.removePrefix(APP_PREFIX)
                packageName.takeIf { it.isNotEmpty() }?.let { HomeTile.App(it) }
            }
        }

    private fun arrange(
        stored: StoredHomeTiles,
        order: List<String>,
        hidden: Set<String>,
        pinLimit: Int,
    ): StoredHomeTiles {
        val visible = order.toSet()
        val limit = pinLimit.coerceIn(1, MAX_PINNED)
        val pinned =
            stored.pinned
                .filter { it in visible }
                .distinct()
                .take(limit)
        val pageCount = stored.pageCount.coerceIn(1, MAX_PAGES)
        val seen = mutableSetOf<String>()
        val pages =
            MutableList(pageCount) { index ->
                stored.pages.getOrNull(index).orEmpty().filter { id ->
                    id in visible && id !in pinned && seen.add(id)
                }
            }
        val missing = order.filter { it !in pinned && it !in seen }
        pages[pages.lastIndex] = pages.last() + missing
        val parked = parkPhone(pages, pinned)
        return StoredHomeTiles(order, hidden, parked.size, pinned, parked)
    }

    private fun filledPages(layout: StoredHomeTiles): List<List<String>> {
        if (layout.pages.isNotEmpty()) return layout.pages
        return listOf(layout.order.filter { it !in layout.pinned })
    }

    private fun parkPhone(
        pages: List<List<String>>,
        pinned: List<String>,
    ): List<List<String>> {
        if (PHONE !in pinned) return pages
        return pages.map { page -> page.filter { it != PHONE } }
    }

    private fun moveTo(
        layout: StoredHomeTiles,
        pages: List<MutableList<String>>,
        id: String,
        page: Int,
        beforeId: String?,
    ): StoredHomeTiles {
        if (beforeId == id) return layout
        val target = page.coerceIn(0, pages.lastIndex)
        val pinned = layout.pinned.filter { it != id }
        pages.forEach { it.remove(id) }
        val dest = pages[target]
        val index =
            if (beforeId == null) {
                dest.size
            } else {
                dest.indexOf(beforeId).let { if (it < 0) dest.size else it }
            }
        dest.add(index, id)
        val parked = parkPhone(pages.map { it.toList() }, pinned)
        return layout.copy(pinned = pinned, pages = parked, pageCount = parked.size)
    }

    private fun pinAt(
        layout: StoredHomeTiles,
        pages: List<MutableList<String>>,
        id: String,
        beforeId: String?,
        pinLimit: Int,
    ): StoredHomeTiles {
        val limit = pinLimit.coerceIn(1, MAX_PINNED)
        val already = id in layout.pinned
        if (!already && layout.pinned.size >= limit) return layout
        if (beforeId == id) return layout
        pages.forEach { it.remove(id) }
        val pinned = layout.pinned.filter { it != id }.toMutableList()
        val index =
            if (beforeId == null) {
                pinned.size
            } else {
                pinned.indexOf(beforeId).let { if (it < 0) pinned.size else it }
            }
        pinned.add(index, id)
        val kept = pinned.take(limit)
        val parked = parkPhone(pages.map { it.toList() }, kept)
        return layout.copy(pinned = kept, pages = parked, pageCount = parked.size)
    }
}
