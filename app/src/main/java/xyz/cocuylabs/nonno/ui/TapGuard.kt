package xyz.cocuylabs.nonno.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

/** «Ignorar toques repetidos» (plan 012): off by default (D2). */
enum class TapGuard(
    val windowMillis: Long,
) {
    OFF(0),
    HALF_SECOND(500),
    ONE_SECOND(1000),
    ;

    companion object {
        fun fromName(name: String?): TapGuard = entries.firstOrNull { it.name == name } ?: OFF

        /**
         * Whether a tap at [now] counts. The first tap always does (rule 4: an SOS is never lost); only a tap that
         * comes too soon after the last one that counted is ignored. With TalkBack, every tap counts (rule 12).
         */
        fun counts(
            lastCounted: Long?,
            now: Long,
            window: Long,
            talkBack: Boolean,
        ): Boolean = talkBack || window <= 0 || lastCounted == null || now - lastCounted >= window || now < lastCounted
    }
}

/** The window in force on this screen, already 0 with TalkBack on. */
val LocalTapWindow = compositionLocalOf { 0L }

/** One clock for all of Nonno: a tremor tap that lands on the next button is a repeat too. */
private var lastCounted: Long? = null

/** True when a tap now counts under [window], and then it becomes the last one that counted. */
internal fun takeTap(window: Long): Boolean {
    val now = SystemClock.uptimeMillis()
    if (!TapGuard.counts(lastCounted, now, window, talkBack = false)) return false
    lastCounted = now
    return true
}

/** Wraps a click so a repeated tap inside the helper's window does nothing. Used by the shared pieces only. */
@Composable
fun guarded(onClick: () -> Unit): () -> Unit {
    val window = LocalTapWindow.current
    if (window <= 0L) return onClick
    return remember(onClick, window) { { if (takeTap(window)) onClick() } }
}

@Composable
internal fun guardedToggle(onChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val window = LocalTapWindow.current
    if (window <= 0L) return onChange
    return remember(onChange, window) { { checked -> if (takeTap(window)) onChange(checked) } }
}
