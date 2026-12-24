package xyz.cocuylabs.nonno.family

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhoneStatusMessageTest {
    private val words =
        StatusWords(
            title = "Phone status from Nonno",
            version = "Nonno: %1\$s",
            android = "Android: %1\$s",
            homeYes = "Home app: Nonno",
            homeNo = "Home app: not Nonno",
            callsOn = "Call checks: on",
            callsOff = "Call checks: off",
            callsNone = "Call checks: not available",
            notificationsOn = "Notifications: on",
            notificationsOff = "Notifications: off",
            storage = "Free space: %1\$d%%",
            storageUnknown = "Free space: unknown",
            accessNone = "Apps with special access: none",
            accessSome = "Apps with special access: %1\$s",
            trustedApp = "%1\$s (trusted)",
            battery = "Battery: %1\$d %%",
            batteryUnknown = "Battery: unknown",
            soundOn = "Sound: on",
            soundOff = "Sound: silent",
        )

    private val healthy =
        PhoneStatus(
            nonnoVersion = "0.1.0",
            androidVersion = "15",
            nonnoIsHome = true,
            callScreeningOn = true,
            notificationsOn = true,
            freePercent = 42,
            accessApps = emptyList(),
            trusted = emptySet(),
            batteryPercent = 80,
            soundOn = true,
        )

    @Test
    fun everyRequestedLineIsThere() {
        val text = PhoneStatusMessage.build(healthy, words, Locale.US)
        assertEquals(
            listOf(
                "Phone status from Nonno",
                "Nonno: 0.1.0",
                "Android: 15",
                "Home app: Nonno",
                "Call checks: on",
                "Notifications: on",
                "Free space: 42%",
                "Battery: 80 %",
                "Sound: on",
                "Apps with special access: none",
            ),
            text.lines(),
        )
    }

    @Test
    fun problemsAndFlaggedAppsAreSpelledOut() {
        val status =
            healthy.copy(
                nonnoIsHome = false,
                callScreeningOn = null,
                notificationsOn = false,
                freePercent = null,
                accessApps =
                    listOf(
                        AccessApp("com.anydesk.anydeskandroid", "AnyDesk", setOf(AccessKind.SCREEN)),
                        AccessApp("com.example.watch", "Watch", setOf(AccessKind.NOTIFICATIONS)),
                    ),
                trusted = setOf("com.example.watch"),
            )
        val lines = PhoneStatusMessage.build(status, words, Locale.US).lines()
        assertTrue("Home app: not Nonno" in lines)
        assertTrue("Call checks: not available" in lines)
        assertTrue("Notifications: off" in lines)
        assertTrue("Free space: unknown" in lines)
        assertTrue("Apps with special access: AnyDesk, Watch (trusted)" in lines)
    }

    @Test
    fun theMessageCarriesNoPhoneNumber() {
        val text = PhoneStatusMessage.build(healthy, words, Locale.US)
        assertFalse(text.contains('+'))
        assertFalse(Regex("\\d{7,}").containsMatchIn(text))
    }

    @Test
    fun freePercentRoundsDownAndRejectsNonsense() {
        assertEquals(33, PhoneStatusMessage.freePercent(1, 3))
        assertEquals(100, PhoneStatusMessage.freePercent(5, 4))
        assertNull(PhoneStatusMessage.freePercent(1, 0))
        assertNull(PhoneStatusMessage.freePercent(-1, 10))
    }
}
