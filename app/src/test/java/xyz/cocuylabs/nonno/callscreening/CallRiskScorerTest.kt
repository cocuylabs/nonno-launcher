package xyz.cocuylabs.nonno.callscreening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CallRiskScorerTest {
    private val scorer = CallRiskScorer(homeCallingCode = "1")

    @Test
    fun contactIsGreen() {
        val risk = scorer.score(CallSignal(number = "+13055550100", inContacts = true))
        assertEquals(RiskLevel.GREEN, risk.level)
    }

    @Test
    fun ordinaryUnknownLocalNumberIsGreenNotBlocked() {
        val risk = scorer.score(CallSignal(number = "+13055550100"))
        assertEquals(RiskLevel.GREEN, risk.level)
        assertTrue(risk.reasons.isEmpty())
    }

    @Test
    fun foreignNumberIsYellow() {
        val risk = scorer.score(CallSignal(number = "+5691234567"))
        assertEquals(RiskLevel.YELLOW, risk.level)
        assertTrue(RiskReason.INTERNATIONAL_NUMBER in risk.reasons)
    }

    @Test
    fun missingNumberIsYellow() {
        assertEquals(RiskLevel.YELLOW, scorer.score(CallSignal(number = null)).level)
        assertEquals(RiskLevel.YELLOW, scorer.score(CallSignal(number = "")).level)
    }

    @Test
    fun failedVerificationIsOrange() {
        val risk = scorer.score(CallSignal("+13055550100", verification = CallerVerification.FAILED))
        assertEquals(RiskLevel.ORANGE, risk.level)
    }

    @Test
    fun failedVerificationOnPremiumNumberIsRed() {
        val risk = scorer.score(CallSignal("+19005550100", verification = CallerVerification.FAILED))
        assertEquals(RiskLevel.RED, risk.level)
    }

    @Test
    fun contactsWinEvenIfVerificationFailed() {
        val risk =
            scorer.score(CallSignal("+13055550100", verification = CallerVerification.FAILED, inContacts = true))
        assertEquals(RiskLevel.GREEN, risk.level)
    }
}
