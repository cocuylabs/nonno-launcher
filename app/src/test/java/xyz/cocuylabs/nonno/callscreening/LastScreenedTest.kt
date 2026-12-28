package xyz.cocuylabs.nonno.callscreening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LastScreenedTest {
    private fun risk(level: RiskLevel) = CallRisk(level, emptyList(), score = 0, warns = true)

    @Test
    fun anOrangeCallShowsForHalfAnHourThenGoes() {
        val at = 1_000_000_000L
        LastScreened.put("4420794609581", risk(RiskLevel.ORANGE), at)
        assertEquals("4420794609581" to at, LastScreened.recentRisky(at + 29 * MINUTE))
        assertNull(LastScreened.recentRisky(at + 31 * MINUTE))
    }

    @Test
    fun aYellowCallIsNotRisky() {
        val at = 2_000_000_000L
        LastScreened.put("6505550142", risk(RiskLevel.YELLOW), at)
        assertNull(LastScreened.recentRisky(at + MINUTE))
    }

    @Test
    fun closedStaysClosedUntilTheNumberCallsAgain() {
        val at = 3_000_000_000L
        LastScreened.put("4420794609582", risk(RiskLevel.RED), at)
        val shown = LastScreened.recentRisky(at + MINUTE)
        assertEquals("4420794609582" to at, shown)
        if (shown != null) LastScreened.close(shown)
        assertNull(LastScreened.recentRisky(at + 2 * MINUTE))
        LastScreened.put("4420794609582", risk(RiskLevel.RED), at + 5 * MINUTE)
        assertEquals("4420794609582" to at + 5 * MINUTE, LastScreened.recentRisky(at + 6 * MINUTE))
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
