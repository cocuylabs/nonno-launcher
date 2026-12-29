package xyz.cocuylabs.nonno.ui.theme

/** Largest combined scale: the phone text size times the Nonno level. */
internal const val MAX_FONT_SCALE = 2f

/**
 * The call screen's own cap. Its text already starts large (the name at 36, the buttons at 28), and above this the
 * number, a warning's title and both buttons no longer fit one screen; a senior may never find what scrolls below
 * (JC, 2026-12-29).
 */
internal const val CALL_MAX_FONT_SCALE = 1.5f

/**
 * Caps the product so a large system size plus the largest Nonno level
 * cannot push body text past twice the base size.
 */
internal fun cappedFontScale(
    systemScale: Float,
    nonnoScale: Float,
    max: Float = MAX_FONT_SCALE,
): Float = (systemScale * nonnoScale).coerceAtMost(max)
