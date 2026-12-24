package xyz.cocuylabs.nonno.home

/** Where a basic-home button sits: in the grid, or as a quiet line. The open delivery goes to the home band. */
internal enum class TileWeight { HALF, ROW }

internal data class BasicHomeLayout(
    val banner: List<String>,
    val grid: List<String>,
    val quiet: List<String>,
)

/**
 * Open delivery leaves the grid and goes to the home band (`HomeBanner`). Quiet rows, when
 * the flag is on, hold delivery (if it is closed), storage, and Help, in the
 * helper's order. Everything else stays in the free grid.
 */
internal fun placeBasicHome(
    ids: List<String>,
    deliveryOpen: Boolean,
    quietRows: Boolean,
): BasicHomeLayout {
    val banner = if (deliveryOpen && HomeTiles.DELIVERY in ids) listOf(HomeTiles.DELIVERY) else emptyList()
    val rest = ids.filter { it !in banner }
    val quietIds =
        if (quietRows) {
            setOf(HomeTiles.DELIVERY, HomeTiles.STORAGE, HomeTiles.HELP)
        } else {
            emptySet()
        }
    return BasicHomeLayout(
        banner = banner,
        grid = rest.filter { it !in quietIds },
        quiet = rest.filter { it in quietIds },
    )
}
