package xyz.cocuylabs.nonno.scam

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ScamCheckTest {
    @Test
    fun oneYesIsEnough() {
        assertEquals(ScamCheck.Result.SIGNS, ScamCheck.result(listOf(false, false, true, false, false)))
        assertEquals(ScamCheck.Result.NO_SIGNS_SEEN, ScamCheck.result(List(5) { false }))
    }

    @Test
    fun theCardStaysAllWeekAndChangesOnMonday() {
        val monday = LocalDate.of(2026, 12, 21)
        val sunday = LocalDate.of(2026, 12, 27)
        val next = LocalDate.of(2026, 12, 28)
        assertEquals(WeeklyCard.index(monday), WeeklyCard.index(sunday))
        assertEquals((WeeklyCard.index(monday) + 1) % WeeklyCard.CARDS, WeeklyCard.index(next))
    }

    @Test
    fun everyCardShowsBeforeOneRepeats() {
        val start = LocalDate.of(2026, 1, 5)
        val seen = (0 until WeeklyCard.CARDS).map { WeeklyCard.index(start.plusWeeks(it.toLong())) }.toSet()
        assertEquals(WeeklyCard.CARDS, seen.size)
    }

    @Test
    fun datesBeforeTheAnchorStillWork() {
        assertEquals(true, WeeklyCard.index(LocalDate.of(2020, 3, 3)) in 0 until WeeklyCard.CARDS)
        assertEquals(WeeklyCard.CARDS, SCAM_CARDS.size, "one card per week slot")
    }
}
