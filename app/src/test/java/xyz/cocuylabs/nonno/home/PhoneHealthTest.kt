package xyz.cocuylabs.nonno.home

import xyz.cocuylabs.nonno.ui.features.BannerSlot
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
        val everything =
            PhoneReading(silent = true, airplane = true, batteryPercent = 5, charging = false, noInternet = true)
        val none = PhoneNoticeToggles(silent = false, airplane = false, battery = false, internet = false)
        assertEquals(emptyList(), PhoneHealth.problems(everything, none))
    }

    @Test
    fun noInternetWarnsOnlyWhenKnownAndNotInAirplaneMode() {
        assertEquals(listOf(PhoneProblem.NO_INTERNET), PhoneHealth.problems(PhoneReading(noInternet = true), all))
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(noInternet = false), all))
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(noInternet = null), all), "unknown")
        assertEquals(
            listOf(PhoneProblem.AIRPLANE),
            PhoneHealth.problems(PhoneReading(airplane = true, noInternet = true), all),
            "airplane mode says it already",
        )
        assertEquals(
            emptyList(),
            PhoneHealth.problems(PhoneReading(noInternet = true), PhoneNoticeToggles(internet = false)),
        )
    }

    @Test
    fun noInternetComesLastOfThePhoneProblems() {
        val everything = PhoneReading(silent = true, batteryPercent = 5, charging = false, noInternet = true)
        assertEquals(
            listOf(PhoneProblem.SILENT, PhoneProblem.LOW_BATTERY, PhoneProblem.NO_INTERNET),
            PhoneHealth.problems(everything, all),
        )
    }

    @Test
    fun theDeliveryKeepsItsPlaceUnderTheProblemsThatStopCalls() {
        val slots = (PhoneProblem.entries - PhoneProblem.NO_INTERNET).map { it.slot.ordinal }
        assertEquals(true, slots.all { it < BannerSlot.DELIVERY.ordinal })
    }

    @Test
    fun noInternetNeverHidesTheDeliveryOrTheCheckIn() {
        assertEquals(true, PhoneProblem.NO_INTERNET.slot.ordinal > BannerSlot.DELIVERY.ordinal)
        assertEquals(true, PhoneProblem.NO_INTERNET.slot.ordinal > BannerSlot.CHECK_IN.ordinal)
    }
}
