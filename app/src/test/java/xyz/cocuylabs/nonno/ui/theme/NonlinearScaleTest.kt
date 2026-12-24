package xyz.cocuylabs.nonno.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NonlinearScaleTest {
    @Test
    fun atNormalSizeNothingChanges() {
        assertEquals(32f, nonlinearSize(32f, 1f, TITLE_SCALE_SHARE))
        assertEquals(32f, nonlinearSize(32f, 0.85f, TITLE_SCALE_SHARE))
    }

    @Test
    fun aTitleGrowsLessThanBodyText() {
        val scale = 1.75f
        val shown = nonlinearSize(32f, scale, TITLE_SCALE_SHARE) * scale
        assertEquals(32f * (1f + 0.75f * TITLE_SCALE_SHARE), shown, 0.01f)
        assertTrue(shown > 32f, "it still grows")
        assertTrue(shown < 32f * scale, "but less than body text")
    }
}
