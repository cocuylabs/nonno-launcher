package xyz.cocuylabs.nonno.callscreening

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CallWarningsTest {
    private val orange =
        CallRisk(
            RiskLevel.ORANGE,
            listOf(RiskReason.INTERNATIONAL_NUMBER, RiskReason.LATE_NIGHT),
            score = 3,
            warns = true,
        )

    @Test
    fun anUnknownRiskyNumberIsWarned() {
        assertTrue(warnsAbout(orange, savedContact = false, whitelisted = false, emergency = false))
    }

    @Test
    fun aSavedContactAnAlwaysRingNumberAndAnEmergencyNumberAreNotWarned() {
        assertFalse(warnsAbout(orange, savedContact = true, whitelisted = false, emergency = false))
        assertFalse(warnsAbout(orange, savedContact = false, whitelisted = true, emergency = false))
        assertFalse(warnsAbout(orange, savedContact = false, whitelisted = false, emergency = true))
    }

    @Test
    fun aRiskThatDoesNotWarnStaysQuiet() {
        val green = CallRisk(RiskLevel.GREEN, listOf(RiskReason.IN_CONTACTS), score = 0, warns = false)
        assertFalse(warnsAbout(green, savedContact = false, whitelisted = false, emergency = false))
    }
}
