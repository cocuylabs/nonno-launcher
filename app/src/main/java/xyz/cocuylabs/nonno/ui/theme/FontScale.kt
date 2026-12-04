package xyz.cocuylabs.nonno.ui.theme

/** Largest combined scale: the phone text size times the Nonno level. */
internal const val MAX_FONT_SCALE = 2f

/**
 * Caps the product so a large system size plus the largest Nonno level
 * cannot push body text past twice the base size.
 */
internal fun cappedFontScale(
    systemScale: Float,
    nonnoScale: Float,
): Float = (systemScale * nonnoScale).coerceAtMost(MAX_FONT_SCALE)
