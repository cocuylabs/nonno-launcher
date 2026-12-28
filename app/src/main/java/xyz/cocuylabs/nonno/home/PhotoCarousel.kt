package xyz.cocuylabs.nonno.home

/**
 * The family photos as an ordered list (plan 021, D6): up to [MAX], one shown on the home screen each day.
 * Pure, so the order, the migration and the daily pick stay tested.
 */
internal object PhotoCarousel {
    const val MAX = 10

    /** The single photo file every Nonno before the carousel used; it becomes the first of the list (rule 13). */
    const val LEGACY = "home-background.jpg"

    private val NAME = Regex("""home-photo-[0-9a-z]{1,32}\.jpg|home-background\.jpg""")

    /**
     * The stored order, or the legacy photo alone when there is no order yet. Lines that are not a photo name,
     * repeats and names past [MAX] are dropped; [exists] drops a file that is gone (rule 6).
     */
    fun read(
        stored: List<String>?,
        exists: (String) -> Boolean,
    ): List<String> {
        val names = stored ?: listOf(LEGACY)
        return names
            .map { it.trim() }
            .filter { NAME.matches(it) }
            .distinct()
            .filter(exists)
            .take(MAX)
    }

    /** Which photo the home screen shows on [epochDay]: a new one each day, in the helper's order. */
    fun indexFor(
        count: Int,
        epochDay: Long,
    ): Int = if (count <= 0) -1 else Math.floorMod(epochDay, count.toLong()).toInt()

    /** [names] with the photo at [index] moved one place up (-1) or down (+1); out of range changes nothing. */
    fun move(
        names: List<String>,
        index: Int,
        delta: Int,
    ): List<String> {
        val target = index + delta
        if (index !in names.indices || target !in names.indices) return names
        return names.toMutableList().apply { add(target, removeAt(index)) }
    }

    /** The step after [index] in the full-size view, going round; with one photo it stays. */
    fun next(
        index: Int,
        count: Int,
    ): Int = if (count <= 0) 0 else Math.floorMod(index + 1, count)

    fun previous(
        index: Int,
        count: Int,
    ): Int = if (count <= 0) 0 else Math.floorMod(index - 1, count)

    fun isName(name: String): Boolean = NAME.matches(name)
}
