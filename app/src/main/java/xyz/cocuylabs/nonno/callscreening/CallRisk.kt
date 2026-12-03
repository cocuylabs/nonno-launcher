package xyz.cocuylabs.nonno.callscreening

enum class RiskLevel { GREEN, YELLOW, ORANGE, RED }

enum class RiskReason {
    IN_CONTACTS,
    CALLER_VERIFICATION_FAILED,
    PREMIUM_RATE_NUMBER,
    INTERNATIONAL_NUMBER,
    SHORT_OR_MALFORMED_NUMBER,
    NO_NUMBER,
}

data class CallRisk(
    val level: RiskLevel,
    val reasons: List<RiskReason>,
)

enum class CallerVerification { PASSED, FAILED, NOT_VERIFIED }

/** What we know about an incoming call. No raw data leaves the scorer. */
data class CallSignal(
    val number: String?,
    val verification: CallerVerification = CallerVerification.NOT_VERIFIED,
    /** null = unknown (we do not hold the contacts permission in the MVP). */
    val inContacts: Boolean? = null,
)
