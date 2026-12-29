package xyz.cocuylabs.nonno.callscreening

import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CallRiskScorerTest {
    private val scorer = CallRiskScorer(homeCallingCode = "1")
    private val day = LocalTime.NOON

    @Test
    fun contactDoesNotWarn() {
        val risk = scorer.score(CallSignal("+13055550100", inContacts = true, time = day))
        assertEquals(RiskLevel.GREEN, risk.level)
        assertFalse(risk.warns)
    }

    @Test
    fun ordinaryUnknownNumberIsYellow() {
        val risk = scorer.score(CallSignal("+13055550100", time = day))
        assertEquals(RiskLevel.YELLOW, risk.level)
        assertEquals(0, risk.score)
        assertTrue(risk.warns)
    }

    @Test
    fun hiddenNumberIsNotScoredAsAWarning() {
        val risk = scorer.score(CallSignal(number = null, time = day))
        assertFalse(risk.warns)
        assertTrue(RiskReason.NO_NUMBER in risk.reasons)
    }

    @Test
    fun foreignNumberIsOrange() {
        val risk = scorer.score(CallSignal("+56912345678", time = day))
        assertEquals(RiskLevel.ORANGE, risk.level)
        assertEquals(2, risk.score)
        assertTrue(RiskReason.INTERNATIONAL_NUMBER in risk.reasons)
    }

    @Test
    fun aBrazilianPhoneTreatsLocalCallsAsLocal() {
        val risk = CallRiskScorer(homeCallingCode = "55").score(CallSignal("+5511912345678", time = day))
        assertEquals(RiskLevel.YELLOW, risk.level)
        assertFalse(RiskReason.INTERNATIONAL_NUMBER in risk.reasons)
    }

    @Test
    fun unknownHomeCountryNeverAddsInternationalPoints() {
        val risk = CallRiskScorer(homeCallingCode = null).score(CallSignal("+56912345678", time = day))
        assertEquals(RiskLevel.YELLOW, risk.level)
        assertEquals(0, risk.score)
    }

    @Test
    fun internationalPrefix00IsForeign() {
        val risk = scorer.score(CallSignal("00442079460958", time = day))
        assertEquals(RiskLevel.ORANGE, risk.level)
    }

    @Test
    fun nightAloneStaysYellow() {
        val risk = scorer.score(CallSignal("+13055550100", time = LocalTime.of(22, 0)))
        assertEquals(RiskLevel.YELLOW, risk.level)
        assertEquals(1, risk.score)
        assertEquals(RiskLevel.YELLOW, scorer.score(CallSignal("+13055550100", time = LocalTime.of(7, 59))).level)
        assertFalse(
            RiskReason.LATE_NIGHT in scorer.score(CallSignal("+13055550100", time = LocalTime.of(8, 0))).reasons,
        )
        assertFalse(
            RiskReason.LATE_NIGHT in scorer.score(CallSignal("+13055550100", time = LocalTime.of(21, 59))).reasons,
        )
    }

    @Test
    fun repeatedOrPrefixClusterIsOrange() {
        assertEquals(2, scorer.score(CallSignal("+13055550100", repeatedNumber = true, time = day)).score)
        assertEquals(RiskLevel.ORANGE, scorer.score(CallSignal("+13055550100", prefixCluster = true, time = day)).level)
    }

    @Test
    fun failedVerificationIsOrangeAndWithAnotherSignalIsRed() {
        val failed = scorer.score(CallSignal("+13055550100", verification = CallerVerification.FAILED, time = day))
        assertEquals(RiskLevel.ORANGE, failed.level)
        assertEquals(3, failed.score)
        val both =
            scorer.score(
                CallSignal("+56912345678", verification = CallerVerification.FAILED, time = day),
            )
        assertEquals(RiskLevel.RED, both.level)
        assertEquals(5, both.score)
    }

    @Test
    fun deliveryWindowTurnsAnOrdinaryCallGreenButNotAFailedVerification() {
        val window = scorer.score(CallSignal("+13055550100", deliveryWindowActive = true, time = day))
        assertEquals(RiskLevel.GREEN, window.level)
        assertTrue(window.warns)
        assertEquals(-2, window.score)
        val grave =
            scorer.score(
                CallSignal(
                    "+13055550100",
                    verification = CallerVerification.FAILED,
                    deliveryWindowActive = true,
                    time = day,
                ),
            )
        assertEquals(RiskLevel.ORANGE, grave.level)
    }

    @Test
    fun windowDoesNotDiscountASuspectNumber() {
        val risk =
            scorer.score(
                CallSignal("+13055550100", onSuspectList = true, deliveryWindowActive = true, time = day),
            )
        assertEquals(3, risk.score)
        assertEquals(RiskLevel.ORANGE, risk.level)
        assertFalse(RiskReason.DELIVERY_WINDOW in risk.reasons)
    }

    @Test
    fun theFtcListWarnsButNeverDecidesASilence() {
        // Reported only: orange to warn, yellow for «Silenciar riesgo», so the call still rings (JC, 2026-12-29).
        val reported = CallSignal("+12025550147", onSuspectList = true, time = day)
        assertEquals(RiskLevel.ORANGE, scorer.score(reported).level)
        assertEquals(RiskLevel.YELLOW, scorer.quietLevel(reported))
        // With a signal of its own the call stays orange to silence, as without the list.
        val repeated = reported.copy(repeatedNumber = true)
        assertEquals(RiskLevel.RED, scorer.score(repeated).level)
        assertEquals(RiskLevel.ORANGE, scorer.quietLevel(repeated))
    }

    @Test
    fun markedDeliveryLowersTheScore() {
        val risk = scorer.score(CallSignal("+13055550100", markedDelivery = true, time = day))
        assertEquals(RiskLevel.GREEN, risk.level)
        assertEquals(-3, risk.score)
        val grave =
            scorer.score(
                CallSignal(
                    "+13055550100",
                    markedDelivery = true,
                    verification = CallerVerification.FAILED,
                    time = day,
                ),
            )
        assertEquals(RiskLevel.ORANGE, grave.level)
    }
}

class CallRepetitionTest {
    @Test
    fun thirdCallInThirtyMinutesRepeats() {
        val now = 1_000_000L
        val previous =
            listOf(
                SeenCall("13055550100", now - 10 * 60_000),
                SeenCall("13055550100", now - 20 * 60_000),
            )
        assertTrue(CallRepetition.repeated("13055550100", now, previous))
        assertFalse(CallRepetition.repeated("13055550100", now, previous.take(1)))
    }

    @Test
    fun oldRepeatDoesNotCount() {
        val now = 1_000_000L
        val previous = listOf(SeenCall("13055550100", now - 31 * 60_000), SeenCall("13055550100", now - 40 * 60_000))
        assertFalse(CallRepetition.repeated("13055550100", now, previous))
    }

    @Test
    fun threeNumbersSharingSevenDigitsCluster() {
        val now = 5_000_000L
        val previous =
            listOf(
                SeenCall("13055550111", now - 10 * 60_000),
                SeenCall("13055550999", now - 20 * 60_000),
            )
        assertTrue(CallRepetition.prefixCluster("13055550000", now, previous))
        assertFalse(CallRepetition.prefixCluster("13055550000", now, previous.take(1)))
        assertFalse(CallRepetition.prefixCluster("123", now, previous))
    }
}
