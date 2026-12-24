package xyz.cocuylabs.nonno.clock

import kotlin.test.Test
import kotlin.test.assertEquals

class DayPartTest {
    @Test
    fun theBandsOfTheDay() {
        assertEquals(DayPart.EARLY, DayPart.of(0))
        assertEquals(DayPart.EARLY, DayPart.of(5))
        assertEquals(DayPart.MORNING, DayPart.of(6))
        assertEquals(DayPart.MORNING, DayPart.of(11))
        assertEquals(DayPart.AFTERNOON, DayPart.of(12))
        assertEquals(DayPart.AFTERNOON, DayPart.of(18))
        assertEquals(DayPart.NIGHT, DayPart.of(19))
        assertEquals(DayPart.NIGHT, DayPart.of(23))
    }
}
