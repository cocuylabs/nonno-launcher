package xyz.cocuylabs.nonno.apps

/**
 * Which packages Nonno has already seen.
 * The first successful read only remembers what is already installed. It does not quarantine the phone.
 * Later installs, including ones from Play, stay pending until the helper approves them.
 */
data class AppWatchState(
    val seeded: Boolean = false,
    val known: Set<String> = emptySet(),
    val pending: Set<String> = emptySet(),
    val approved: Set<String> = emptySet(),
)

/** Turning an app on or off keeps it known. Off does not send it back to the new-app queue. */
fun allowApp(
    state: AppWatchState,
    packageName: String,
    allowed: Boolean,
): AppWatchState =
    state.copy(
        known = state.known + packageName,
        pending = state.pending - packageName,
        approved = if (allowed) state.approved + packageName else state.approved - packageName,
    )

data class ListedApp(
    val packageName: String,
    val label: String,
    val origin: InstallOrigin,
    val installerLabel: String?,
    val allowed: Boolean,
    val asksPin: Boolean,
    val factory: Boolean,
)

/** New and not-yet-allowed apps come first. Labels are compared in lowercase. */
fun sortListedApps(apps: List<ListedApp>): List<ListedApp> =
    apps.sortedWith(compareBy({ it.allowed }, { it.label.lowercase() }))

fun reconcileApps(
    state: AppWatchState,
    installed: Set<String>,
    selfPackage: String,
): AppWatchState {
    val present = installed - selfPackage
    if (!state.seeded) {
        // A re-seed after an update keeps what the helper already decided.
        return AppWatchState(
            seeded = true,
            known = present,
            pending = state.pending intersect present,
            approved = state.approved intersect present,
        )
    }
    val arrived = present - state.known
    return AppWatchState(
        seeded = true,
        // An uninstalled app is forgotten, so installing it again sends it back to the queue.
        known = present,
        pending = (state.pending + arrived) intersect present,
        approved = state.approved intersect present,
    )
}

/**
 * Five wrong codes lock for one minute. Each later lock doubles the wait, up to 30 minutes,
 * so a 4-digit PIN cannot be guessed while someone talks the person through it.
 */
data class AttemptGate(
    val failures: Int = 0,
    val lockedUntilMillis: Long = 0,
    val lockouts: Int = 0,
) {
    fun locked(nowMillis: Long): Boolean = nowMillis < lockedUntilMillis

    fun failed(
        nowMillis: Long,
        limit: Int = FAILURE_LIMIT,
        lockMillis: Long = LOCK_MILLIS,
    ): AttemptGate {
        if (locked(nowMillis)) return this
        val next = failures + 1
        if (next < limit) return copy(failures = next)
        val wait = (lockMillis shl lockouts.coerceIn(0, MAX_DOUBLINGS)).coerceAtMost(MAX_LOCK_MILLIS)
        return AttemptGate(failures = 0, lockedUntilMillis = nowMillis + wait, lockouts = lockouts + 1)
    }

    fun succeeded(): AttemptGate = AttemptGate()

    private companion object {
        const val FAILURE_LIMIT = 5
        const val LOCK_MILLIS = 60_000L
        const val MAX_LOCK_MILLIS = 30 * 60_000L
        const val MAX_DOUBLINGS = 5
    }
}
