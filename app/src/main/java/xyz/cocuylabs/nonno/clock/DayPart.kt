package xyz.cocuylabs.nonno.clock

import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import xyz.cocuylabs.nonno.R

/** «Jueves por la tarde» (plan 011): the part of the day next to the weekday, for someone who loses track. */
enum class DayPart(
    @param:StringRes val withWeekday: Int,
) {
    EARLY(R.string.day_part_early),
    MORNING(R.string.day_part_morning),
    AFTERNOON(R.string.day_part_afternoon),
    NIGHT(R.string.day_part_night),
    ;

    companion object {
        /** 0–6 early morning, 6–12 morning, 12–19 afternoon, 19–24 night (plan 011, step 1). */
        fun of(hour: Int): DayPart =
            when (hour) {
                in 0..5 -> EARLY
                in 6..11 -> MORNING
                in 12..18 -> AFTERNOON
                else -> NIGHT
            }
    }
}

internal val LocalDayPart = staticCompositionLocalOf { false }
