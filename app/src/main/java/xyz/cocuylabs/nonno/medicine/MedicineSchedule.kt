package xyz.cocuylabs.nonno.medicine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** A reminder the helper set (plan 010), in the person's words. [days] empty means every day. */
data class Medicine(
    val id: String,
    val name: String,
    val minutes: List<Int>,
    val days: Set<DayOfWeek> = emptySet(),
)

/** One time a medicine is due. «Ya la tomé» marks this, never the medicine (D4: Nonno only reminds). */
data class Dose(
    val medicine: Medicine,
    val date: LocalDate,
    val minute: Int,
) {
    val key: String get() = "$date@${medicine.id}@$minute"
}

internal object MedicineSchedule {
    const val MAX = 12
    const val NAME_MAX = 40
    const val MINUTES_PER_DAY = 24 * 60

    /** A reminder stays in the Dynamic Header for an hour, then goes away on its own. */
    const val SHOWN_MINUTES = 60L

    fun takesOn(
        medicine: Medicine,
        date: LocalDate,
    ): Boolean = medicine.days.isEmpty() || date.dayOfWeek in medicine.days

    /** When [minute] of [date] really happens here; a time skipped by daylight saving moves forward. */
    fun at(
        date: LocalDate,
        minute: Int,
        zone: ZoneId,
    ): ZonedDateTime = date.atTime(LocalTime.of(minute / 60, minute % 60)).atZone(zone)

    /** The doses shown now: due less than an hour ago and not marked taken. The earliest first. */
    fun due(
        medicines: List<Medicine>,
        now: ZonedDateTime,
        taken: Set<String>,
    ): List<Dose> =
        listOf(now.toLocalDate().minusDays(1), now.toLocalDate())
            .flatMap { date -> doses(medicines, date) }
            .filter { dose ->
                val start = at(dose.date, dose.minute, now.zone)
                !now.isBefore(start) && now.isBefore(start.plusMinutes(SHOWN_MINUTES)) && dose.key !in taken
            }.sortedBy { at(it.date, it.minute, now.zone) }

    /**
     * Plan 025, the «Hoy» page: the next dose of today not marked taken, counting one still shown (due less than an
     * hour ago). Null when today has nothing left.
     */
    fun laterToday(
        medicines: List<Medicine>,
        now: ZonedDateTime,
        taken: Set<String>,
    ): Dose? =
        doses(medicines, now.toLocalDate())
            .filter { it.key !in taken && now.isBefore(at(it.date, it.minute, now.zone).plusMinutes(SHOWN_MINUTES)) }
            .minByOrNull { at(it.date, it.minute, now.zone) }

    /** The next time any reminder starts, strictly after [now], for the one alarm Nonno keeps. */
    fun next(
        medicines: List<Medicine>,
        now: ZonedDateTime,
    ): ZonedDateTime? =
        (0L..7L)
            .asSequence()
            .map { now.toLocalDate().plusDays(it) }
            .flatMap { date -> doses(medicines, date).map { at(it.date, it.minute, now.zone) } }
            .filter { it.isAfter(now) }
            .minOrNull()

    private fun doses(
        medicines: List<Medicine>,
        date: LocalDate,
    ): List<Dose> =
        medicines
            .filter { takesOn(it, date) }
            .flatMap { medicine -> medicine.minutes.map { Dose(medicine, date, it) } }

    /** Keeps the marks of today and yesterday only: nothing builds up, and the notice never needs older ones. */
    fun prune(
        taken: Set<String>,
        today: LocalDate,
    ): Set<String> {
        val keep = setOf(today.toString(), today.minusDays(1).toString())
        return taken.filter { it.substringBefore('@') in keep }.toSet()
    }

    fun clean(medicine: Medicine): Medicine? {
        val name =
            medicine.name
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(NAME_MAX)
        val minutes =
            medicine.minutes
                .filter { it in 0 until MINUTES_PER_DAY }
                .distinct()
                .sorted()
        if (name.isEmpty() || minutes.isEmpty() || medicine.id.isBlank()) return null
        return medicine.copy(name = name, minutes = minutes)
    }

    fun encode(list: List<Medicine>): String =
        list.joinToString("\n") { m ->
            listOf(
                m.id,
                m.name.replace('\t', ' ').replace('\n', ' '),
                m.minutes.joinToString(","),
                m.days
                    .map { it.value }
                    .sorted()
                    .joinToString(","),
            ).joinToString("\t")
        }

    /** A broken line is dropped, never thrown (rule 6). */
    fun decode(raw: String?): List<Medicine> =
        raw
            .orEmpty()
            .lineSequence()
            .mapNotNull { line ->
                val parts = line.split('\t')
                if (parts.size != 4) return@mapNotNull null
                val minutes = parts[2].split(',').mapNotNull { it.toIntOrNull() }
                val days = parts[3].split(',').mapNotNull { it.toIntOrNull()?.takeIf { d -> d in 1..7 } }
                clean(Medicine(parts[0], parts[1], minutes, days.map { DayOfWeek.of(it) }.toSet()))
            }.distinctBy { it.id }
            .take(MAX)
            .toList()
}
