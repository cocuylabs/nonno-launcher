package xyz.cocuylabs.nonno.phone

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CallScreenWatchTest {
    @Test
    fun aRingingCallWithoutTheScreenIsBlocked() {
        assertEquals(ScreenCheck.BLOCKED, CallScreenWatch.check(ringing = true, screenShown = false))
        assertEquals(ScreenCheck.OPENED, CallScreenWatch.check(ringing = true, screenShown = true))
    }

    @Test
    fun aCallNoLongerRingingSaysNothing() {
        // Answered from the notification or ended in the first seconds: no sign either way.
        assertEquals(ScreenCheck.UNKNOWN, CallScreenWatch.check(ringing = false, screenShown = false))
        assertEquals(ScreenCheck.UNKNOWN, CallScreenWatch.check(ringing = false, screenShown = true))
    }

    @Test
    fun theNoteStaysUntilALaterCallOpensTheScreen() {
        assertFalse(CallScreenWatch.needsHelp(blockedAt = 0L, openedAt = 0L))
        assertFalse(CallScreenWatch.needsHelp(blockedAt = 0L, openedAt = 500L))
        assertTrue(CallScreenWatch.needsHelp(blockedAt = 1_000L, openedAt = 0L))
        assertTrue(CallScreenWatch.needsHelp(blockedAt = 2_000L, openedAt = 1_000L))
        assertFalse(CallScreenWatch.needsHelp(blockedAt = 1_000L, openedAt = 2_000L))
    }
}
