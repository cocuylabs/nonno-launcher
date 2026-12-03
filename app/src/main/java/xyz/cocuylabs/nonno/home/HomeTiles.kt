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

/** Where a classic icon was dropped. Phone cannot leave the first screen unless it is pinned. */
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

    data class App(
        val packageName: String,
    ) : HomeTile
}

/**
 * Which basic-mode buttons show, and in what order.
 * Phone cannot be removed. Help is not a tile: it stays at the bottom of the home screen.
 * There is no maximum until JC confirms one.
 */
object HomeTiles {
    const val PHONE = "phone"
    const val MESSAGES = "messages"
    const val CAMERA = "camera"
    const val PHOTOS = "photos"
    const val FAMILY = "family"
    const val MAX_PAGES = 5
    const val MAX_PINNED = 4

    val DEFAULT: List<String> = listOf(PHONE, MESSAGES, CAMERA, PHOTOS, FAMILY)

    private const val APP_PREFIX = "app:"

    fun appId(packageName: String): String = APP_PREFIX + packageName

    fun reconcile(
        stored: StoredHomeTiles,
        extraPackages: Set<String>,
    ): StoredHomeTiles {
        val extras = extraPackages.map(::appId).toSet()
        val known = DEFAULT.toSet() + extras
        val hidden = stored.hidden.filter { it in known && it != PHONE }.toSet()
        val source = stored.order.ifEmpty { DEFAULT }
        val kept =
            source
                .filter { it in known && it !in hidden }
                .distinct()
        val withPhone = if (PHONE in kept) kept else listOf(PHONE) + kept
        val arrived =
            extras
                .filter { it !in source && it !in hidden }
                .sorted()
        val order = withPhone + arrived
        return arrange(stored, order, hidden)
    }

    /**
     * Which classic slot the finger landed on.
     * A drop that is still inside the icon being dragged returns null so a small slip does not reorder.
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
        val own = slots.firstOrNull { it.id == draggedId }
        if (own != null && contains(own)) return null
        val hit = slots.firstOrNull { it.id != draggedId && contains(it) }
        if (hit != null) {
            return if (hit.pinned) ClassicDrop.BeforePinned(hit.id) else ClassicDrop.Before(page, hit.id)
        }
        if (pinnedZone != null && contains(pinnedZone)) return ClassicDrop.Pin
        return ClassicDrop.End(page)
    }

    fun addPage(layout: StoredHomeTiles): StoredHomeTiles {
        val pages = filledPages(layout)
        if (pages.size >= MAX_PAGES) return layout.copy(pages = pages, pageCount = pages.size)
        val next = pages + listOf(emptyList())
        return layout.copy(pages = next, pageCount = next.size)
    }

    fun removeLastPage(layout: StoredHomeTiles): StoredHomeTiles {
        val pages = filledPages(layout)
        if (pages.size <= 1) return layout.copy(pages = pages, pageCount = pages.size)
        val merged = pages[pages.lastIndex - 1] + pages.last()
        val next = parkPhone(pages.dropLast(2) + listOf(merged), layout.pinned)
        return layout.copy(pages = next, pageCount = next.size)
    }

    fun applyDrop(
        layout: StoredHomeTiles,
        id: String,
        drop: ClassicDrop,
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
                pinAt(layout, pages, id, drop.beforeId)
            }

            ClassicDrop.Pin -> {
                pinAt(layout, pages, id, null)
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
        if (id == PHONE || id !in layout.order) return layout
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
        if (id == PHONE) return layout.copy(hidden = layout.hidden - PHONE)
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
    ): StoredHomeTiles {
        val visible = order.toSet()
        val pinned =
            stored.pinned
                .filter { it in visible }
                .distinct()
                .take(MAX_PINNED)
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
        if (PHONE in pinned) return pages.map { page -> page.filter { it != PHONE } }
        val without = pages.map { page -> page.filter { it != PHONE } }
        if (without.isEmpty()) return listOf(listOf(PHONE))
        val first = without.first()
        val head = if (PHONE in first) first else listOf(PHONE) + first
        return listOf(head) + without.drop(1)
    }

    private fun moveTo(
        layout: StoredHomeTiles,
        pages: List<MutableList<String>>,
        id: String,
        page: Int,
        beforeId: String?,
    ): StoredHomeTiles {
        if (id == PHONE && page != 0) return layout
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
    ): StoredHomeTiles {
        val already = id in layout.pinned
        if (!already && layout.pinned.size >= MAX_PINNED) return layout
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
        val kept = pinned.take(MAX_PINNED)
        val parked = parkPhone(pages.map { it.toList() }, kept)
        return layout.copy(pinned = kept, pages = parked, pageCount = parked.size)
    }
}
