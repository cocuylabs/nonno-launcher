package xyz.cocuylabs.nonno.home

/** Saved home-button order. An empty order means the default has never been changed. */
data class StoredHomeTiles(
    val order: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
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
        return StoredHomeTiles(withPhone + arrived, hidden)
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
        )
    }

    fun show(
        layout: StoredHomeTiles,
        id: String,
    ): StoredHomeTiles {
        if (id == PHONE) return layout.copy(hidden = layout.hidden - PHONE)
        val order = if (id in layout.order) layout.order else layout.order + id
        return StoredHomeTiles(order, layout.hidden - id)
    }

    fun drop(
        layout: StoredHomeTiles,
        id: String,
    ): StoredHomeTiles =
        StoredHomeTiles(
            order = layout.order.filter { it != id },
            hidden = layout.hidden - id,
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
}
