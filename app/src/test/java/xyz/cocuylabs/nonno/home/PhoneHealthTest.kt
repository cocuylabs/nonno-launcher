package xyz.cocuylabs.nonno.home

import xyz.cocuylabs.nonno.apps.StorageSnapshot
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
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
    fun theProblemsThatStopCallsComeBeforeTheCheckIn() {
        val slots =
            (PhoneProblem.entries - PhoneProblem.NO_INTERNET - PhoneProblem.STORAGE_FULL).map {
                it.slot.ordinal
            }
        assertEquals(true, slots.all { it < HeaderSlot.CHECK_IN.ordinal })
    }

    @Test
    fun noInternetNeverHidesTheCheckIn() {
        assertEquals(true, PhoneProblem.NO_INTERNET.slot.ordinal > HeaderSlot.CHECK_IN.ordinal)
    }

    @Test
    fun callsWithNoWarningComeRightAfterAirplaneMode() {
        val reading = PhoneReading(airplane = true, callsUnwarned = true, silent = true)
        assertEquals(
            listOf(PhoneProblem.AIRPLANE, PhoneProblem.PROTECTION_OFF, PhoneProblem.SILENT),
            PhoneHealth.problems(reading, all),
        )
    }

    @Test
    fun anUnknownFilterNeverWarns() {
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(callsUnwarned = null), all))
        assertEquals(emptyList(), PhoneHealth.problems(PhoneReading(callsUnwarned = false), all))
    }

    @Test
    fun anAlmostFullPhoneWarnsLast() {
        val full = StorageSnapshot(freeBytes = 500L * MEGABYTE, totalBytes = 64L * GIGABYTE)
        val reading = PhoneReading(storage = full, noInternet = true)
        assertEquals(listOf(PhoneProblem.NO_INTERNET, PhoneProblem.STORAGE_FULL), PhoneHealth.problems(reading, all))
    }

    @Test
    fun eachNewNoticeHasItsOwnSwitch() {
        val full = StorageSnapshot(freeBytes = 0L, totalBytes = 64L * GIGABYTE)
        val reading = PhoneReading(callsUnwarned = true, storage = full)
        assertEquals(
            emptyList(),
            PhoneHealth.problems(reading, PhoneNoticeToggles(protection = false, storage = false)),
        )
    }

    @Test
    fun theNewNoticesKeepTheirPlaceInTheHeader() {
        val order = HeaderSlot.entries
        assertEquals(true, order.indexOf(HeaderSlot.PROTECTION_OFF) < order.indexOf(HeaderSlot.SILENT))
        assertEquals(true, order.indexOf(HeaderSlot.DANGER_APP) > order.indexOf(HeaderSlot.MEDICINE))
        assertEquals(true, order.indexOf(HeaderSlot.SPECIAL_ACCESS) < order.indexOf(HeaderSlot.CHECK_IN))
        assertEquals(true, order.indexOf(HeaderSlot.STORAGE_FULL) > order.indexOf(HeaderSlot.NO_INTERNET))
    }

    private companion object {
        const val MEGABYTE = 1024L * 1024L
        const val GIGABYTE = 1024L * MEGABYTE
    }
}
