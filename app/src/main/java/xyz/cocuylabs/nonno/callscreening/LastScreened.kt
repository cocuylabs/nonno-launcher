package xyz.cocuylabs.nonno.callscreening

/**
 * The risk the filter gave the last calls, in memory only, so Nonno's call screen (plan 003) can show the same
 * warning as the notification, and the Dynamic Header can say a risky number just called. Nothing is written to
 * disk; it is gone when Nonno closes (rule 10).
 */
internal object LastScreened {
    private const val CALL_SCREEN_MILLIS = 10 * 60 * 1000L
    private const val HEADER_MILLIS = 30 * 60 * 1000L
    private const val MAX = 8
    private val entries = ArrayDeque<Triple<String, CallRisk, Long>>()
    private val seen = mutableSetOf<Pair<String, Long>>()

    @Synchronized
    fun put(
        digits: String,
        risk: CallRisk,
        now: Long,
    ) {
        if (digits.isEmpty()) return
        entries.removeAll { it.first == digits }
        entries.addFirst(Triple(digits, risk, now))
        while (entries.size > MAX) entries.removeLast()
        seen.retainAll { key -> entries.any { it.first == key.first && it.third == key.second } }
    }

    /** The risk for [digits] if the filter saw it in the last ten minutes. */
    @Synchronized
    fun get(
        digits: String,
        now: Long,
    ): CallRisk? =
        entries
            .firstOrNull { it.first == digits && now - it.third in 0..CALL_SCREEN_MILLIS }
            ?.second

    /** The latest orange or red call of the last half hour that the person has not closed, as (digits, time). */
    @Synchronized
    fun recentRisky(now: Long): Pair<String, Long>? =
        entries
            .firstOrNull { (digits, risk, at) ->
                (risk.level == RiskLevel.ORANGE || risk.level == RiskLevel.RED) &&
                    now - at in 0..HEADER_MILLIS &&
                    (digits to at) !in seen
            }?.let { it.first to it.third }

    /** «Entendido» on the notice: that call is not shown again. */
    @Synchronized
    fun close(call: Pair<String, Long>) {
        seen += call
    }
}
