package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Plan 019, D4: a measured list, not a free picker. Every text passes 7:1 on its ground and every border
 * 3:1, in light and dark, for each main color. A new color does not ship until this passes.
 */
class PaletteContrastTest {
    @Test
    fun everyTextPassesSevenToOne() {
        val failures =
            NonnoPalette.entries.flatMap { p ->
                listOf(
                    check(p, "name on the tone", p.ink, p.tone, TEXT),
                    check(p, "cream on the full color", Cream, p.full, TEXT),
                    check(p, "full color on cream", p.full, Cream, TEXT),
                    check(p, "ink on the soft tone", p.ink, p.soft, TEXT),
                    check(p, "navy on the soft tone", Navy, p.soft, TEXT),
                    check(p, "cream on the dark tone", Cream, p.toneNight, TEXT),
                    check(p, "night on the dark color", NightBackground, p.night, TEXT),
                    check(p, "dark color on night", p.night, NightBackground, TEXT),
                    check(p, "cream on the dark soft tone", Cream, p.softNight, TEXT),
                )
            } +
                listOf(
                    check(null, "cream on action", Cream, Action, TEXT),
                    check(null, "cream on danger", Cream, Danger, TEXT),
                    check(null, "night on dark action", NightBackground, NightAction, TEXT),
                    check(null, "night on dark danger", NightBackground, NightDanger, TEXT),
                    check(null, "navy on the warning tint", Navy, SurfaceWarning, TEXT),
                    check(null, "cream on the dark warning tint", Cream, NightWarning, TEXT),
                    check(null, "navy on the warning mark", Navy, Warning, TEXT),
                )
        assertEquals(emptyList(), failures.filterNotNull())
    }

    @Test
    fun everyBorderPassesThreeToOne() {
        val failures =
            NonnoPalette.entries.flatMap { p ->
                listOf(
                    check(p, "tile border on its tone", p.full, p.tone, BORDER),
                    check(p, "tile border on cream", p.full, Cream, BORDER),
                    check(p, "dark tile border on its tone", p.night, p.toneNight, BORDER),
                    check(p, "dark tile border on night", p.night, NightBackground, BORDER),
                )
            } +
                listOf(
                    check(null, "neutral edge on cream", CreamEdge, Cream, BORDER),
                    check(null, "dark edge on night", NightOutline, NightBackground, BORDER),
                )
        assertEquals(emptyList(), failures.filterNotNull())
    }

    @Test
    fun aMissingOrUnknownColorIsPetroleo() {
        assertEquals(NonnoPalette.PETROLEO, NonnoPalette.fromName(null))
        assertEquals(NonnoPalette.PETROLEO, NonnoPalette.fromName(""))
        assertEquals(NonnoPalette.PETROLEO, NonnoPalette.fromName("verde"))
        assertEquals(NonnoPalette.CIRUELA, NonnoPalette.fromName("CIRUELA"))
    }

    private fun check(
        palette: NonnoPalette?,
        what: String,
        fg: Color,
        bg: Color,
        min: Double,
    ): String? {
        val ratio = contrast(fg, bg)
        return if (ratio + EPSILON < min) "${palette?.name ?: "fixed"}: $what is ${"%.2f".format(ratio)}:1" else null
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double = if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }

    private companion object {
        const val TEXT = 7.0
        const val BORDER = 3.0
        const val EPSILON = 1e-9
    }
}
