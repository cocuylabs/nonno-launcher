package xyz.cocuylabs.nonno.checkin

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.temporal.IsoFields

/** What the weekly summary counts (plan 015). Counts only: never a phone number (D3). */
enum class CountEvent { UNKNOWN_CALL, WARNED_CALL, QUIETED_CALL, NEW_APP }

data class WeekCounts(
    val week: String,
    val unknownCalls: Int = 0,
    val warnedCalls: Int = 0,
    val quietedCalls: Int = 0,
    val newApps: Int = 0,
) {
    fun plus(
        event: CountEvent,
        times: Int = 1,
    ): WeekCounts =
        when (event) {
            CountEvent.UNKNOWN_CALL -> copy(unknownCalls = unknownCalls + times)
            CountEvent.WARNED_CALL -> copy(warnedCalls = warnedCalls + times)
            CountEvent.QUIETED_CALL -> copy(quietedCalls = quietedCalls + times)
            CountEvent.NEW_APP -> copy(newApps = newApps + times)
        }

    fun encode(): String = listOf(week, unknownCalls, warnedCalls, quietedCalls, newApps).joinToString("|")

    companion object {
        /** A broken value is no counts at all (rule 6). */
        fun decode(raw: String?): WeekCounts? {
            val parts = raw?.split('|') ?: return null
            if (parts.size != 5 || parts[0].isBlank()) return null
            val numbers = parts.drop(1).map { it.toIntOrNull()?.takeIf { n -> n >= 0 } ?: return null }
            return WeekCounts(parts[0], numbers[0], numbers[1], numbers[2], numbers[3])
        }
    }
}

internal object CheckInRules {
    /** Plan 015: a reminder the person does not touch goes away on its own after two hours. */
    const val SHOWN_HOURS = 2

    /** The hours the helper picks from; -1 is off (D4). */
    val HOURS = listOf(-1, 9, 12, 18, 20)

    /** The weekly summary comes at the check-in hour, or at 10 when the daily check-in is off. */
    const val SUMMARY_DEFAULT_HOUR = 10

    fun weekOf(date: LocalDate): String =
        "%d-W%02d".format(date.get(IsoFields.WEEK_BASED_YEAR), date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))

    /** Adds [event] to this week's counts. A new week starts from zero and keeps the one before as last week. */
    fun record(
        current: WeekCounts?,
        event: CountEvent,
        today: LocalDate,
        times: Int = 1,
    ): Pair<WeekCounts, WeekCounts?> {
        val week = weekOf(today)
        val (base, last) =
            when {
                current == null -> WeekCounts(week) to null
                current.week == week -> current to null
                else -> WeekCounts(week) to current
            }
        return base.plus(event, times) to last
    }

    /** The counts of the week that just ended, if they are the ones kept. */
    fun lastWeek(
        current: WeekCounts?,
        last: WeekCounts?,
        today: LocalDate,
    ): WeekCounts {
        val wanted = weekOf(today.minusWeeks(1))
        return listOfNotNull(current, last).firstOrNull { it.week == wanted } ?: WeekCounts(wanted)
    }

    fun inWindow(
        now: LocalDateTime,
        hour: Int,
    ): Boolean = hour in 0..23 && now.hour >= hour && now.hour < hour + SHOWN_HOURS

    fun dailyShows(
        now: LocalDateTime,
        hour: Int,
        doneOn: LocalDate?,
    ): Boolean = inWindow(now, hour) && doneOn != now.toLocalDate()

    fun summaryShows(
        now: LocalDateTime,
        hour: Int,
        doneWeek: String?,
    ): Boolean = now.dayOfWeek == DayOfWeek.MONDAY && inWindow(now, hour) && doneWeek != weekOf(now.toLocalDate())

    /** The next [hour]:00 after [now]; null when [hour] is off. */
    fun nextAt(
        now: ZonedDateTime,
        hour: Int,
    ): ZonedDateTime? {
        if (hour !in 0..23) return null
        val today = now.toLocalDate().atTime(hour, 0).atZone(now.zone)
        return if (today.isAfter(now)) {
            today
        } else {
            now
                .toLocalDate()
                .plusDays(1)
                .atTime(hour, 0)
                .atZone(now.zone)
        }
    }
}
