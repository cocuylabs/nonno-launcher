package xyz.cocuylabs.nonno.checkin

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CheckInRulesTest {
    private val thursday = LocalDate.parse("2026-12-24")
    private val monday = LocalDate.parse("2026-12-28")

    @Test
    fun countsAddUpWithinAWeekAndRollOver() {
        val (one, _) = CheckInRules.record(null, CountEvent.UNKNOWN_CALL, thursday)
        val (two, _) = CheckInRules.record(one, CountEvent.WARNED_CALL, thursday)
        assertEquals(WeekCounts(CheckInRules.weekOf(thursday), unknownCalls = 1, warnedCalls = 1), two)
        val (fresh, last) = CheckInRules.record(two, CountEvent.NEW_APP, monday, times = 2)
        assertEquals(2, fresh.newApps)
        assertEquals(0, fresh.unknownCalls)
        assertEquals(two, last)
        assertEquals(two, CheckInRules.lastWeek(fresh, last, monday))
    }

    @Test
    fun anOldOrMissingWeekIsZero() {
        val old = WeekCounts("2020-W01", unknownCalls = 9)
        assertEquals(WeekCounts(CheckInRules.weekOf(thursday)), CheckInRules.lastWeek(old, null, monday))
    }

    @Test
    fun theDailyBandShowsTwoHoursUntilDone() {
        val at = { h: Int -> LocalDateTime.of(thursday, java.time.LocalTime.of(h, 30)) }
        assertFalse(CheckInRules.dailyShows(at(8), 9, null))
        assertTrue(CheckInRules.dailyShows(at(9), 9, null))
        assertTrue(CheckInRules.dailyShows(at(10), 9, thursday.minusDays(1)))
        assertFalse(CheckInRules.dailyShows(at(11), 9, null))
        assertFalse(CheckInRules.dailyShows(at(9), 9, thursday))
        assertFalse(CheckInRules.dailyShows(at(9), -1, null))
    }

    @Test
    fun theSummaryOnlyOnMonday() {
        assertTrue(CheckInRules.summaryShows(LocalDateTime.of(monday, java.time.LocalTime.of(10, 0)), 10, null))
        assertFalse(CheckInRules.summaryShows(LocalDateTime.of(thursday, java.time.LocalTime.of(10, 0)), 10, null))
        assertFalse(
            CheckInRules.summaryShows(
                LocalDateTime.of(monday, java.time.LocalTime.of(10, 0)),
                10,
                CheckInRules.weekOf(monday),
            ),
        )
    }

    @Test
    fun theNextReminder() {
        val zone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(LocalDateTime.of(thursday, java.time.LocalTime.of(9, 0)), zone)
        assertEquals(18, CheckInRules.nextAt(now, 18)?.hour)
        assertEquals(thursday.plusDays(1), CheckInRules.nextAt(now, 9)?.toLocalDate())
        assertNull(CheckInRules.nextAt(now, -1))
    }

    @Test
    fun brokenCountsAreDropped() {
        val counts = WeekCounts("2026-W52", 1, 2, 3, 4)
        assertEquals(counts, WeekCounts.decode(counts.encode()))
        assertNull(WeekCounts.decode("2026-W52|1|x|3|4"))
        assertNull(WeekCounts.decode("2026-W52|1|-2|3|4"))
        assertNull(WeekCounts.decode(null))
    }
}
