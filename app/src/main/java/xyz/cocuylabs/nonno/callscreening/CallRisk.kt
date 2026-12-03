package xyz.cocuylabs.nonno.callscreening

import java.time.LocalTime

enum class RiskLevel { GREEN, YELLOW, ORANGE, RED }

enum class RiskReason {
    IN_CONTACTS,
    NO_NUMBER,
    INTERNATIONAL_NUMBER,
    REPEATED_NUMBER,
    PREFIX_CLUSTER,
    LATE_NIGHT,
    SUSPECT_LIST,
    CALLER_VERIFICATION_FAILED,
    MARKED_DELIVERY,
    DELIVERY_WINDOW,
}

data class CallRisk(
    val level: RiskLevel,
    val reasons: List<RiskReason>,
    val score: Int,
    /** False for contacts and for calls with no visible number. Hidden numbers never reach the service. */
    val warns: Boolean,
)

enum class CallerVerification { PASSED, FAILED, NOT_VERIFIED }

/**
 * What we know about one incoming call. Counts come from numbers this app has already
 * screened, not from the system call log.
 */
data class CallSignal(
    val number: String?,
    val verification: CallerVerification = CallerVerification.NOT_VERIFIED,
    /** null = unknown. The MVP does not request the contacts permission. */
    val inContacts: Boolean? = null,
    /** Packaged suspect list is v1.1. The flag exists so a listed number is never discounted. */
    val onSuspectList: Boolean = false,
    val markedDelivery: Boolean = false,
    val deliveryWindowActive: Boolean = false,
    /** This call included, the same digits have shown up at least 3 times in 30 minutes. */
    val repeatedNumber: Boolean = false,
    /** At least 3 different numbers shared these first 7 digits in the last hour. */
    val prefixCluster: Boolean = false,
    val time: LocalTime = LocalTime.NOON,
)
