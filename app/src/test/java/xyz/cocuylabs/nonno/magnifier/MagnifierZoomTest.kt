package xyz.cocuylabs.nonno.magnifier

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MagnifierZoomTest {
    @Test
    fun aCameraThatCannotZoomStaysAtOne() {
        assertEquals(listOf(1f), MagnifierZoom.steps(1f))
        assertEquals(listOf(1f), MagnifierZoom.steps(Float.NaN))
        assertEquals(1f, MagnifierZoom.closer(1f, 1f))
        assertFalse(MagnifierZoom.canGoCloser(1f, 1f))
        assertFalse(MagnifierZoom.canGoFarther(1f))
    }

    @Test
    fun theStepsEndAtTheCamerasMaximum() {
        assertEquals(listOf(1f, 2f, 3f, 4f, 5f), MagnifierZoom.steps(5f))
        assertEquals(listOf(1f, 2f, 3f, 4f, 6f, 8f), MagnifierZoom.steps(10f), "never past 8×")
        assertEquals(listOf(1f, 1.5f), MagnifierZoom.steps(1.5f))
    }

    @Test
    fun closerAndFartherMoveOneStep() {
        assertEquals(2f, MagnifierZoom.closer(1f, 8f))
        assertEquals(6f, MagnifierZoom.closer(4f, 8f))
        assertEquals(8f, MagnifierZoom.closer(8f, 8f), "already at the end")
        assertEquals(4f, MagnifierZoom.farther(6f, 8f))
        assertEquals(1f, MagnifierZoom.farther(1f, 8f))
        assertEquals(2f, MagnifierZoom.closer(1.4f, 8f), "a ratio between steps goes to the next one")
        assertTrue(MagnifierZoom.canGoCloser(4f, 8f))
        assertFalse(MagnifierZoom.canGoCloser(8f, 8f))
        assertTrue(MagnifierZoom.canGoFarther(2f))
    }
}
