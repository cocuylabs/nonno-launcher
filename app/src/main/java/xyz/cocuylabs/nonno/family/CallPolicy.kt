package xyz.cocuylabs.nonno.family

import xyz.cocuylabs.nonno.callscreening.RiskLevel

/** What the family helper has explicitly allowed. Never a reason to reject a call. */
internal interface CallPolicy {
    fun silenceRiskyLevels(): Boolean

    fun silencedNumbers(): Set<String>
}

/**
 * Orange and red go quiet only when the helper turned that on.
 * A number on the silence list goes quiet even at a lower level.
 * A known contact always rings. Hidden numbers have no digits, so they ring.
 */
internal fun shouldSilenceCall(
    policy: CallPolicy,
    level: RiskLevel,
    digits: String,
    inContacts: Boolean,
): Boolean {
    if (inContacts || digits.isEmpty()) return false
    if (policy.silencedNumbers().any { HelperNumbers.sameDigits(it, digits) }) return true
    if (!policy.silenceRiskyLevels()) return false
    return level == RiskLevel.ORANGE || level == RiskLevel.RED
}
