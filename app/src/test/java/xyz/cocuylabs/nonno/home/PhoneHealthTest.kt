package xyz.cocuylabs.nonno.home

import kotlin.test.Test
import kotlin.test.assertEquals

class PhoneHealthTest {
    private val all = PhoneNoticeToggles()

    @Test
    fun nothingKnownWarnsOfNothing() {
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(), all))
    }

    @Test
    fun airplaneComesFirstThenSilenceThenBattery() {
        val everything = PhoneReading(silent = true, airplane = true, batteryPercent = 5, charging = false)
        assertEquals(
            listOf(PhoneProblem.AIRPLANE, PhoneProblem.SILENT, PhoneProblem.LOW_BATTERY),
            PhoneHealth.problems(everything, all),
        )
    }

    @Test
    fun doNotDisturbTakesThePlaceOfSilence() {
        val dnd = PhoneReading(silent = true, doNotDisturb = true)
        assertEquals(listOf(PhoneProblem.DO_NOT_DISTURB), PhoneHealth.problems(dnd, all))
    }

    @Test
    fun theBatteryWarnsOnlyLowAndNotCharging() {
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(batteryPercent = 16, charging = false), all))
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(batteryPercent = 5, charging = true), all))
        assertEquals(
            emptyList(),
            PhoneHealth.problems(PhoneReading(batteryPercent = 5, charging = null), all),
            "unknown charging",
        )
        assertEquals(
            listOf(PhoneProblem.LOW_BATTERY),
            PhoneHealth.problems(PhoneReading(batteryPercent = 15, charging = false), all),
        )
    }

    @Test
    fun aSwitchedOffNoticeStaysQuiet() {
        val everything = PhoneReading(silent = true, airplane = true, batteryPercent = 5, charging = false)
        val none = PhoneNoticeToggles(silent = false, airplane = false, battery = false)
        assertEquals(emptyList(), PhoneHealth.problems(everything, none))
    }

    @Test
    fun theDeliveryKeepsItsPlaceUnderTheProblems() {
        val slots = PhoneProblem.entries.map { it.slot.ordinal }
        assertEquals(true, slots.all { it < xyz.cocuylabs.nonno.ui.features.BannerSlot.DELIVERY.ordinal })
    }
}
