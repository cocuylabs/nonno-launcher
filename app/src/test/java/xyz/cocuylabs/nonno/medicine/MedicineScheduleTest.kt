package xyz.cocuylabs.nonno.medicine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MedicineScheduleTest {
    private val zone = ZoneId.of("America/New_York")
    private val pressure = Medicine("a", "la pastilla de la presión", listOf(8 * 60, 20 * 60))

    private fun time(
        date: String,
        hour: Int,
        minute: Int = 0,
    ) = ZonedDateTime.of(LocalDate.parse(date).atTime(hour, minute), zone)

    @Test
    fun aDoseShowsForAnHourThenGoesAway() {
        assertEquals(emptyList(), MedicineSchedule.due(listOf(pressure), time("2026-12-24", 7, 59), emptySet()))
        val due = MedicineSchedule.due(listOf(pressure), time("2026-12-24", 8, 30), emptySet())
        assertEquals(listOf(8 * 60), due.map { it.minute })
        assertEquals(emptyList(), MedicineSchedule.due(listOf(pressure), time("2026-12-24", 9, 0), emptySet()))
    }

    @Test
    fun theHoyPageShowsTheNextDoseOfToday() {
        // Morning: the 8:00 one; while it is still shown (until 9:00), still it; then the 20:00 one; after, nothing.
        assertEquals(
            8 * 60,
            MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 7, 0), emptySet())?.minute,
        )
        assertEquals(
            8 * 60,
            MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 8, 40), emptySet())?.minute,
        )
        assertEquals(
            20 * 60,
            MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 9, 0), emptySet())?.minute,
        )
        assertNull(MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 21, 0), emptySet()))
        // Marked taken, the next one shows.
        val morning = checkNotNull(MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 8, 5), emptySet()))
        assertEquals(
            20 * 60,
            MedicineSchedule.laterToday(listOf(pressure), time("2026-12-24", 8, 10), setOf(morning.key))?.minute,
        )
    }

    @Test
    fun takenDosesDoNotShow() {
        val dose = MedicineSchedule.due(listOf(pressure), time("2026-12-24", 8, 5), emptySet()).single()
        assertEquals(emptyList(), MedicineSchedule.due(listOf(pressure), time("2026-12-24", 8, 10), setOf(dose.key)))
    }

    @Test
    fun aDoseLateAtNightStillShowsAfterMidnight() {
        val late = Medicine("b", "la de dormir", listOf(23 * 60 + 30))
        assertEquals(1, MedicineSchedule.due(listOf(late), time("2026-12-25", 0, 15), emptySet()).size)
    }

    @Test
    fun onlyOnItsDays() {
        val mondays = pressure.copy(days = setOf(DayOfWeek.MONDAY))
        // 2026-12-24 is a Thursday; 2026-12-28 a Monday.
        assertEquals(emptyList(), MedicineSchedule.due(listOf(mondays), time("2026-12-24", 8, 5), emptySet()))
        assertEquals(time("2026-12-28", 8), MedicineSchedule.next(listOf(mondays), time("2026-12-24", 8, 5)))
    }

    @Test
    fun theNextAlarm() {
        assertEquals(time("2026-12-24", 20), MedicineSchedule.next(listOf(pressure), time("2026-12-24", 8, 0)))
        assertEquals(time("2026-12-25", 8), MedicineSchedule.next(listOf(pressure), time("2026-12-24", 21, 0)))
        assertNull(MedicineSchedule.next(emptyList(), time("2026-12-24", 8)))
    }

    @Test
    fun aTimeSkippedByDaylightSavingMovesForward() {
        val early = Medicine("c", "x", listOf(2 * 60 + 30))
        // 2026-03-08 02:30 does not exist in New York; the reminder fires at 03:30.
        val next = MedicineSchedule.next(listOf(early), time("2026-03-08", 1, 0))
        assertEquals(3, next?.hour)
    }

    @Test
    fun oldMarksArePruned() {
        val today = LocalDate.parse("2026-12-24")
        val kept =
            MedicineSchedule.prune(
                setOf("2026-12-24@a@480", "2026-12-23@a@480", "2026-12-01@a@480", "junk"),
                today,
            )
        assertEquals(setOf("2026-12-24@a@480", "2026-12-23@a@480"), kept)
    }

    @Test
    fun itReadsBackAndDropsBrokenLines() {
        val list =
            listOf(pressure, Medicine("d", "vitamina", listOf(9 * 60), setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)))
        assertEquals(list, MedicineSchedule.decode(MedicineSchedule.encode(list)))
        assertEquals(emptyList(), MedicineSchedule.decode("junk\nx\t\t\t\ny\tname\t9999\t"))
        assertEquals(emptyList(), MedicineSchedule.decode(null))
    }
}
