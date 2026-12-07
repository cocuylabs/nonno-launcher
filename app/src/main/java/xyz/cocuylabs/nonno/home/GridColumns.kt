package xyz.cocuylabs.nonno.home

/** Gap between classic and basic cells. */
internal const val GRID_GAP_DP = 8f

/** bodyMedium is 20sp. The label never goes below that. */
internal const val CLASSIC_FONT_SP = 20f

/** bodyMedium line height. Two lines sit under the icon. */
internal const val CLASSIC_LINE_SP = 30f

/** labelLarge on a basic tile. */
internal const val BASIC_FONT_SP = 24f

/**
 * Average advance of Atkinson Hyperlegible Next, as a fraction of the font size.
 * Measured on the font: "Messages" is about 0.53 and "delivery" about 0.40.
 * 0.51 still sits above those words, and a 411 dp phone keeps a row of 4
 * after the screen padding. Wider guesses were dropping that column.
 */
internal const val LABEL_EM = 0.51f

internal const val ICON_PREFERRED_DP = 64f
internal const val ICON_MIN_DP = 48f

/**
 * No extra inset. The cell is the label width, and the em above is already
 * a hair wider than the real font. Four dp here was enough to turn a row of 4
 * into a row of 3 on a normal phone.
 */
internal const val LABEL_SAFETY_DP = 0f

internal fun labelWidthDp(
    text: String,
    fontSizeSp: Float,
    fontScale: Float,
    em: Float = LABEL_EM,
): Float = text.length * fontSizeSp * fontScale.coerceAtLeast(1f) * em

/**
 * True when [name] sits in [textWidthDp] on at most two lines
 * and no word is broken in the middle. [wordWidthDp] is the real width of a word in the
 * label font, already scaled; without it an average letter width is used.
 */
internal fun nameFits(
    name: String,
    textWidthDp: Float,
    fontSizeSp: Float = CLASSIC_FONT_SP,
    fontScale: Float = 1f,
    maxLines: Int = 2,
    em: Float = LABEL_EM,
    wordWidthDp: ((String) -> Float)? = null,
): Boolean {
    if (textWidthDp <= 0f) return false
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return true
    val scale = fontScale.coerceAtLeast(1f)
    val space = fontSizeSp * scale * em * 0.33f
    val widthOf = wordWidthDp ?: { word -> labelWidthDp(word, fontSizeSp, scale, em) }
    if (words.any { widthOf(it) > textWidthDp }) return false
    var lines = 1
    var used = 0f
    for (word in words) {
        val width = widthOf(word)
        if (used == 0f) {
            used = width
        } else if (used + space + width <= textWidthDp) {
            used += space + width
        } else {
            lines += 1
            if (lines > maxLines) return false
            used = width
        }
    }
    return true
}

internal fun cellWidthDp(
    availableWidthDp: Float,
    columns: Int,
    gapDp: Float = GRID_GAP_DP,
): Float {
    if (columns <= 1) return availableWidthDp
    return (availableWidthDp - gapDp * (columns - 1)) / columns
}

/**
 * Columns actually drawn. Never more than the helper chose.
 * Fewer when the longest name would break or the icon would drop below 48dp.
 * The saved choice is left alone and is used again when the text fits.
 */
internal fun visibleColumns(
    availableWidthDp: Float,
    fontScale: Float,
    chosenColumns: Int,
    names: List<String>,
    fontSizeSp: Float = CLASSIC_FONT_SP,
    gapDp: Float = GRID_GAP_DP,
    textInsetDp: Float = 0f,
    minIconDp: Float = ICON_MIN_DP,
    em: Float = LABEL_EM,
    wordWidthDp: ((String) -> Float)? = null,
): Int {
    val chosen = chosenColumns.coerceAtLeast(1)
    val scale = fontScale.coerceAtLeast(1f)
    for (columns in chosen downTo 1) {
        val cell = cellWidthDp(availableWidthDp, columns, gapDp)
        if (cell < minIconDp) continue
        val text = cell - textInsetDp - LABEL_SAFETY_DP
        if (names.all { nameFits(it, text, fontSizeSp, scale, em = em, wordWidthDp = wordWidthDp) }) return columns
    }
    return 1
}

/** Shrinks from 64dp toward 48dp when the cell is narrow. Never below 48dp. */
internal fun iconSizeDp(
    cellWidthDp: Float,
    preferredDp: Float = ICON_PREFERRED_DP,
    minDp: Float = ICON_MIN_DP,
): Float = cellWidthDp.coerceIn(minDp, preferredDp)
