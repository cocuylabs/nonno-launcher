package xyz.cocuylabs.nonno.clock

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime

/** Emits the current local date-time now and then again at the start of every minute. */
interface ClockSource {
    fun minuteTicks(): Flow<LocalDateTime>
}

class SystemClockSource : ClockSource {
    override fun minuteTicks(): Flow<LocalDateTime> =
        flow {
            while (true) {
                val now = LocalDateTime.now()
                emit(now)
                val millisToNextMinute = (60 - now.second) * MILLIS_PER_SECOND - now.nano / NANOS_PER_MILLI
                delay(millisToNextMinute.coerceAtLeast(MIN_DELAY_MILLIS))
            }
        }

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
        const val NANOS_PER_MILLI = 1_000_000
        const val MIN_DELAY_MILLIS = 100L
    }
}
