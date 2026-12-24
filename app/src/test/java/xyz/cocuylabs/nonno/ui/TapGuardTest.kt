package xyz.cocuylabs.nonno.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TapGuardTest {
    @Test
    fun theFirstTapAlwaysCounts() {
        assertTrue(TapGuard.counts(null, 10, 1000, talkBack = false))
    }

    @Test
    fun aRepeatInsideTheWindowIsIgnored() {
        assertFalse(TapGuard.counts(1000, 1400, 500, talkBack = false))
        assertTrue(TapGuard.counts(1000, 1500, 500, talkBack = false))
    }

    @Test
    fun offAndTalkBackLetEveryTapThrough() {
        assertTrue(TapGuard.counts(1000, 1001, 0, talkBack = false))
        assertTrue(TapGuard.counts(1000, 1001, 1000, talkBack = true))
    }

    @Test
    fun aClockThatWentBackDoesNotLockTheButtons() {
        assertTrue(TapGuard.counts(5000, 100, 1000, talkBack = false))
    }

    @Test
    fun aBrokenValueIsOff() {
        assertEquals(TapGuard.OFF, TapGuard.fromName("FOREVER"))
        assertEquals(TapGuard.OFF, TapGuard.fromName(null))
    }
}
