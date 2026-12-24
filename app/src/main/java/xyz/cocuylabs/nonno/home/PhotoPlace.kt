package xyz.cocuylabs.nonno.home

/**
 * Where the family photo shows on the home (plan 021): behind everything (F1, as before), on top in its frame
 * (F2, Basic only), or in a circle by the clock (F3, the default). The Classic home has its own pages, so a
 * frame there falls back to the clock.
 */
enum class PhotoPlace {
    BACKGROUND,
    FRAME,
    CLOCK,
    ;

    fun inClassic(): PhotoPlace = if (this == FRAME) CLOCK else this

    companion object {
        /**
         * A stored value, or the first choice for this phone: whoever already had a background photo keeps it
         * behind everything, so the home does not change on update (rule 13); everyone else gets the clock.
         */
        fun resolve(
            stored: String?,
            hadPhotoBefore: Boolean,
        ): PhotoPlace = entries.firstOrNull { it.name == stored } ?: if (hadPhotoBefore) BACKGROUND else CLOCK
    }
}

/** With the photo in its frame, the basic grid keeps its first four buttons; the rest stay in «Botones del inicio». */
internal const val FRAME_GRID_BUTTONS = 4
