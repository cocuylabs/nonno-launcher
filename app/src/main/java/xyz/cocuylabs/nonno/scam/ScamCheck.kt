package xyz.cocuylabs.nonno.scam

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** «¿Esto es una estafa?» (plan 006): five yes-or-no questions. One yes is enough. */
internal object ScamCheck {
    const val QUESTIONS = 5

    /** Never «it is safe» (D3, rule 11): at most «no signs we can see». */
    enum class Result { SIGNS, NO_SIGNS_SEEN }

    fun result(answers: List<Boolean>): Result = if (answers.any { it }) Result.SIGNS else Result.NO_SIGNS_SEEN
}

/** The card of the week: changes every Monday and goes through all of them before one repeats. */
internal object WeeklyCard {
    const val CARDS = 12

    /** The Monday of 2024-01-01's week; any fixed Monday works, it only anchors the count. */
    private val ANCHOR: LocalDate = LocalDate.of(2024, 1, 1)

    fun index(
        today: LocalDate,
        cards: Int = CARDS,
    ): Int {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weeks = ChronoUnit.WEEKS.between(ANCHOR, monday)
        return Math.floorMod(weeks, cards.toLong()).toInt()
    }
}
