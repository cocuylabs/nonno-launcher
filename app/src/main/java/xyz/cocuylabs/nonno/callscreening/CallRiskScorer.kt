package xyz.cocuylabs.nonno.callscreening

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.time.LocalTime

/**
 * Scores one visible incoming call using the point table in docs/PLAN.md.
 * The result is only a warning level. It never means "reject" or "silence".
 *
 * A score of 1 (night only) uses the yellow warning: orange starts at 2.
 * Failed verification and the suspect list stay at least orange, even inside a delivery window.
 * The suspect list is the FTC's ([ReportedNumbers]), only on a phone in the US.
 */
class CallRiskScorer(
    private val homeCallingCode: String?,
) {
    fun score(signal: CallSignal): CallRisk {
        if (signal.inContacts == true) {
            return CallRisk(RiskLevel.GREEN, listOf(RiskReason.IN_CONTACTS), score = 0, warns = false)
        }
        val digits = signal.number.orEmpty().filter { it.isDigit() }
        if (digits.isEmpty()) {
            return CallRisk(RiskLevel.GREEN, listOf(RiskReason.NO_NUMBER), score = 0, warns = false)
        }

        val reasons = mutableListOf<RiskReason>()
        var points = 0

        if (isForeign(signal.number.orEmpty())) {
            reasons += RiskReason.INTERNATIONAL_NUMBER
            points += 2
        }
        if (signal.repeatedNumber) {
            reasons += RiskReason.REPEATED_NUMBER
            points += 2
        }
        if (signal.prefixCluster) {
            reasons += RiskReason.PREFIX_CLUSTER
            points += 2
        }
        if (isNight(signal.time)) {
            reasons += RiskReason.LATE_NIGHT
            points += 1
        }
        if (signal.onSuspectList) {
            reasons += RiskReason.SUSPECT_LIST
            points += 3
        }
        if (signal.verification == CallerVerification.FAILED) {
            reasons += RiskReason.CALLER_VERIFICATION_FAILED
            points += 3
        }
        if (signal.markedDelivery) {
            reasons += RiskReason.MARKED_DELIVERY
            points -= 3
        }
        if (signal.deliveryWindowActive && !signal.onSuspectList) {
            reasons += RiskReason.DELIVERY_WINDOW
            points -= 2
        }

        val grave = signal.onSuspectList || signal.verification == CallerVerification.FAILED
        val level =
            when {
                signal.deliveryWindowActive && !grave && points < 2 -> RiskLevel.GREEN
                points >= 4 -> RiskLevel.RED
                points >= 2 || grave -> RiskLevel.ORANGE
                signal.markedDelivery -> RiskLevel.GREEN
                else -> RiskLevel.YELLOW
            }
        return CallRisk(level, reasons, points, warns = true)
    }

    /**
     * The level that decides whether «Silenciar riesgo» quiets the call: the same score without the FTC list. The
     * FTC does not verify reports and a spoofed number can be a real pharmacy's, so the list only warns (JC,
     * 2026-12-29).
     */
    fun quietLevel(signal: CallSignal): RiskLevel = score(signal.copy(onSuspectList = false)).level

    // An unknown home country must not turn every local call orange.
    private fun isForeign(raw: String): Boolean {
        val home = homeCallingCode ?: return false
        val country = internationalCallingCode(raw) ?: return false
        return country.toString() != home
    }

    private fun isNight(time: LocalTime): Boolean = !time.isBefore(NIGHT_START) || time.isBefore(MORNING)

    private companion object {
        val NIGHT_START: LocalTime = LocalTime.of(22, 0)
        val MORNING: LocalTime = LocalTime.of(8, 0)
    }
}

/** Country calling code for a number written with + or 00. National numbers return null. */
internal fun internationalCallingCode(raw: String): Int? {
    val trimmed = raw.trim()
    val e164 =
        when {
            trimmed.startsWith("+") -> trimmed
            trimmed.startsWith("00") -> "+" + trimmed.drop(2)
            else -> return null
        }
    return try {
        val code = PhoneNumberUtil.getInstance().parse(e164, "US").countryCode
        code.takeIf { it > 0 }
    } catch (_: NumberParseException) {
        null
    }
}
