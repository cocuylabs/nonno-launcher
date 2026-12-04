package xyz.cocuylabs.nonno.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class FontScaleTest {
    @Test
    fun theProductStopsAtTwiceTheBaseSize() {
        assertEquals(1f, cappedFontScale(systemScale = 1f, nonnoScale = TextSize.NORMAL.scale))
        assertEquals(1.75f, cappedFontScale(systemScale = 1f, nonnoScale = TextSize.LARGEST.scale))
        assertEquals(1.875f, cappedFontScale(systemScale = 1.5f, nonnoScale = TextSize.LARGE.scale))
        assertEquals(MAX_FONT_SCALE, cappedFontScale(systemScale = 2f, nonnoScale = TextSize.NORMAL.scale))
        assertEquals(MAX_FONT_SCALE, cappedFontScale(systemScale = 2f, nonnoScale = TextSize.LARGEST.scale))
    }
}
