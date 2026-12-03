package xyz.cocuylabs.nonno.callscreening

internal data class SeenCall(
    val digits: String,
    val atMillis: Long,
)

internal object CallRepetition {
    const val REPEAT_WINDOW_MILLIS = 30L * 60L * 1000L
    const val PREFIX_WINDOW_MILLIS = 60L * 60L * 1000L
    const val PREFIX_LENGTH = 7
    const val REPEAT_THRESHOLD = 3
    const val CLUSTER_THRESHOLD = 3

    fun repeated(
        digits: String,
        atMillis: Long,
        previous: List<SeenCall>,
    ): Boolean {
        val cutoff = atMillis - REPEAT_WINDOW_MILLIS
        val prior = previous.count { it.digits == digits && it.atMillis >= cutoff }
        return prior + 1 >= REPEAT_THRESHOLD
    }

    fun prefixCluster(
        digits: String,
        atMillis: Long,
        previous: List<SeenCall>,
    ): Boolean {
        if (digits.length < PREFIX_LENGTH) return false
        val prefix = digits.take(PREFIX_LENGTH)
        val cutoff = atMillis - PREFIX_WINDOW_MILLIS
        val distinct =
            previous
                .filter {
                    it.atMillis >= cutoff && it.digits.length >= PREFIX_LENGTH && it.digits.startsWith(prefix)
                }.map { it.digits }
                .toSet() + digits
        return distinct.size >= CLUSTER_THRESHOLD
    }
}
