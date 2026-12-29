package xyz.cocuylabs.nonno.apps

/**
 * Plan 026: the helper tapped «Instalar una app», behind the PIN. For half an hour, in this same run of Nonno, an app
 * that arrives waiting opens its card when the helper comes back, instead of waiting in a notification. Approving it
 * still asks for the PIN (rule 9, JC). An app the person installs alone never opens anything: there is no session.
 */
internal object InstallSession {
    const val WINDOW_MILLIS = 30 * 60_000L

    @Volatile private var startedAt = 0L

    @Volatile private var before: Set<String> = emptySet()

    fun start(
        pending: Set<String>,
        nowMillis: Long,
    ) {
        before = pending
        startedAt = nowMillis
    }

    /** What arrived since «Instalar una app», the first in name order; empty outside a session. */
    fun arrived(
        pending: Set<String>,
        nowMillis: Long,
    ): List<String> = arrivedSince(before, pending, startedAt, nowMillis)

    fun end() {
        startedAt = 0L
        before = emptySet()
    }

    fun arrivedSince(
        before: Set<String>,
        pending: Set<String>,
        startedAt: Long,
        nowMillis: Long,
    ): List<String> {
        if (startedAt == 0L || nowMillis < startedAt || nowMillis - startedAt > WINDOW_MILLIS) return emptyList()
        return (pending - before).sorted()
    }
}
