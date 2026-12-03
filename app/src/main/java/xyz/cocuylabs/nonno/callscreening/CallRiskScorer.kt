package xyz.cocuylabs.nonno.callscreening

/**
 * Pure risk scoring for incoming calls. It only produces a risk level for warnings.
 * It never decides to reject a call; see [NonnoCallScreeningService].
 *
 * @param homeCallingCode country calling code (without "+") of the person's own country.
 */
class CallRiskScorer(
    private val homeCallingCode: String = "1",
) {
    fun score(signal: CallSignal): CallRisk {
        if (signal.inContacts == true) {
            return CallRisk(RiskLevel.GREEN, listOf(RiskReason.IN_CONTACTS))
        }

        val digits = signal.number.orEmpty().filter { it.isDigit() }
        val reasons = mutableListOf<RiskReason>()

        if (digits.isEmpty()) {
            reasons += RiskReason.NO_NUMBER
        } else {
            if (digits.length < MIN_PLAUSIBLE_DIGITS) reasons += RiskReason.SHORT_OR_MALFORMED_NUMBER
            if (isPremiumRate(digits)) reasons += RiskReason.PREMIUM_RATE_NUMBER
            if (isInternational(signal.number.orEmpty(), digits)) reasons += RiskReason.INTERNATIONAL_NUMBER
        }
        if (signal.verification == CallerVerification.FAILED) reasons += RiskReason.CALLER_VERIFICATION_FAILED

        val level =
            when {
                RiskReason.CALLER_VERIFICATION_FAILED in reasons && RiskReason.PREMIUM_RATE_NUMBER in reasons -> {
                    RiskLevel.RED
                }

                RiskReason.CALLER_VERIFICATION_FAILED in reasons || RiskReason.PREMIUM_RATE_NUMBER in reasons -> {
                    RiskLevel.ORANGE
                }

                reasons.isNotEmpty() -> {
                    RiskLevel.YELLOW
                }

                else -> {
                    RiskLevel.GREEN
                }
            }
        return CallRisk(level, reasons)
    }

    private fun isPremiumRate(digits: String): Boolean =
        PREMIUM_PREFIXES.any { digits.startsWith(it) } && (digits.length >= MIN_PLAUSIBLE_DIGITS)

    private fun isInternational(
        raw: String,
        digits: String,
    ): Boolean {
        val trimmed = raw.trim()
        val hasPlus = trimmed.startsWith("+")
        val hasIdd = trimmed.startsWith("00")
        if (!hasPlus && !hasIdd) return false
        val national = if (hasIdd) digits.removePrefix("00") else digits
        return !national.startsWith(homeCallingCode)
    }

    private companion object {
        const val MIN_PLAUSIBLE_DIGITS = 7

        // US/CA premium-rate style prefixes (1-900, 1-976) as a first, conservative list.
        val PREMIUM_PREFIXES = listOf("1900", "1976")
    }
}
