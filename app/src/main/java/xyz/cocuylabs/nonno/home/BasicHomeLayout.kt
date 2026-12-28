package xyz.cocuylabs.nonno.home

/** Where a basic-home button sits: in the grid, or as a quiet line. */
internal enum class TileWeight { HALF, ROW }

internal data class BasicHomeLayout(
    val grid: List<String>,
    val quiet: List<String>,
)

/**
 * Quiet rows, when the flag is on, hold delivery, storage, and Help, in the helper's order. Everything else stays
 * in the free grid. An open delivery window stays where its button is, with its end time as the name.
 */
internal fun placeBasicHome(
    ids: List<String>,
    quietRows: Boolean,
): BasicHomeLayout {
    val quietIds =
        if (quietRows) {
            setOf(HomeTiles.DELIVERY, HomeTiles.STORAGE, HomeTiles.HELP)
        } else {
            emptySet()
        }
    return BasicHomeLayout(
        grid = ids.filter { it !in quietIds },
        quiet = ids.filter { it in quietIds },
    )
}
