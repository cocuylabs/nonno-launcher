package xyz.cocuylabs.nonno.callscreening

/**
 * The risk the filter gave the last calls, in memory only, so Nonno's call screen (plan 003) can show the same
 * warning as the notification. Nothing is written to disk; it is gone when Nonno closes (rule 10).
 */
internal object LastScreened {
    private const val KEEP_MILLIS = 10 * 60 * 1000L
    private const val MAX = 8
    private val entries = ArrayDeque<Triple<String, CallRisk, Long>>()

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
    }

    /** The risk for [digits] if the filter saw it in the last ten minutes. */
    @Synchronized
    fun get(
        digits: String,
        now: Long,
    ): CallRisk? =
        entries
            .firstOrNull { it.first == digits && now - it.third in 0..KEEP_MILLIS }
            ?.second
}
