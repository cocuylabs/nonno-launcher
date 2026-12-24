package xyz.cocuylabs.nonno.trial

import xyz.cocuylabs.nonno.trial.TrialRules.DAY_MILLIS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TrialRulesTest {
    private val start = 1_800_000_000_000L
    private val trial = TrialState(startedAtMillis = start, purchased = false)

    private fun day(n: Double) = start + (n * DAY_MILLIS).toLong()

    @Test
    fun sevenDaysCountDownAndStopAtZero() {
        assertEquals(7, TrialRules.daysLeft(trial, start))
        assertEquals(6, TrialRules.daysLeft(trial, day(1.0)))
        assertEquals(1, TrialRules.daysLeft(trial, day(6.5)))
        assertEquals(0, TrialRules.daysLeft(trial, day(7.0)))
        assertEquals(0, TrialRules.daysLeft(trial, day(40.0)))
    }

    @Test
    fun settingsLockOnlyAfterTheSeventhDay() {
        assertFalse(TrialRules.settingsLocked(trial, day(6.99)))
        assertTrue(TrialRules.settingsLocked(trial, day(7.0)))
    }

    @Test
    fun inDoubtNothingLocks() {
        assertFalse(TrialRules.settingsLocked(trial.copy(purchased = true), day(30.0)), "bought")
        assertFalse(TrialRules.settingsLocked(trial.copy(startedAtMillis = null), day(30.0)), "no start date")
        assertFalse(TrialRules.settingsLocked(trial, start - 90 * DAY_MILLIS), "clock set before the start")
        assertEquals(7, TrialRules.daysLeft(trial, start - DAY_MILLIS), "a clock moved back gives no time away")
    }

    @Test
    fun theBandWaitsForTheLastThreeDays() {
        assertFalse(TrialRules.bannerDue(trial, day(3.9)))
        assertTrue(TrialRules.bannerDue(trial, day(4.0)))
    }

    @Test
    fun theBandShowsAtMostDailyThenWeekly() {
        val shownDay5 = trial.copy(lastBannerMillis = day(5.0))
        assertFalse(TrialRules.bannerDue(shownDay5, day(5.5)))
        assertTrue(TrialRules.bannerDue(shownDay5, day(6.0)))
        val shownWeek4 = trial.copy(lastBannerMillis = day(25.0))
        assertFalse(TrialRules.bannerDue(shownWeek4, day(30.0)), "weekly after two weeks past the end")
        assertTrue(TrialRules.bannerDue(shownWeek4, day(32.0)))
    }

    @Test
    fun theBandNeverShowsWhenBoughtOrUnknown() {
        assertFalse(TrialRules.bannerDue(trial.copy(purchased = true), day(10.0)))
        assertFalse(TrialRules.bannerDue(trial.copy(startedAtMillis = null), day(10.0)))
    }

    @Test
    fun aClockMovedBackShowsTheBandAgainRatherThanHidingIt() {
        assertTrue(TrialRules.bannerDue(trial.copy(lastBannerMillis = day(9.0)), day(8.0)))
    }
}
