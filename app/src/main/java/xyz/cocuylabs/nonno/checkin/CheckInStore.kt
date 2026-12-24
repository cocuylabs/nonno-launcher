package xyz.cocuylabs.nonno.checkin

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.callscreening.RiskLevel
import java.time.LocalDate

data class CheckInState(
    val hour: Int = -1,
    val weekly: Boolean = false,
    val doneOn: LocalDate? = null,
    val doneWeek: String? = null,
    val counts: WeekCounts? = null,
    val lastCounts: WeekCounts? = null,
)

/** «Estoy bien» and the weekly summary (plan 015): settings, what was sent, and this week's counts. */
class CheckInStore(
    context: Context,
) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<CheckInState> = _state.asStateFlow()

    fun setHour(hour: Int) {
        val clean = hour.takeIf { it in CheckInRules.HOURS } ?: -1
        prefs.edit { putInt(KEY_HOUR, clean) }
        update(_state.value.copy(hour = clean))
    }

    fun setWeekly(on: Boolean) {
        prefs.edit { putBoolean(KEY_WEEKLY, on) }
        update(_state.value.copy(weekly = on))
    }

    fun markDailyDone(today: LocalDate) {
        prefs.edit { putString(KEY_DONE_ON, today.toString()) }
        update(_state.value.copy(doneOn = today))
        CheckInNotifier.cancel(app)
    }

    fun markSummaryDone(today: LocalDate) {
        val week = CheckInRules.weekOf(today)
        prefs.edit { putString(KEY_DONE_WEEK, week) }
        update(_state.value.copy(doneWeek = week))
        CheckInNotifier.cancel(app)
    }

    /** From the call filter, after the phone already rings. Counts only, never the number (D3). */
    fun countCall(
        known: Boolean,
        level: RiskLevel,
        quieted: Boolean,
    ) {
        val today = LocalDate.now()
        if (!known) count(CountEvent.UNKNOWN_CALL, today)
        if (level == RiskLevel.ORANGE || level == RiskLevel.RED) count(CountEvent.WARNED_CALL, today)
        if (quieted) count(CountEvent.QUIETED_CALL, today)
    }

    fun countNewApps(
        howMany: Int,
        today: LocalDate = LocalDate.now(),
    ) {
        if (howMany > 0) count(CountEvent.NEW_APP, today, howMany)
    }

    private fun count(
        event: CountEvent,
        today: LocalDate,
        times: Int = 1,
    ) {
        val (current, last) = CheckInRules.record(_state.value.counts, event, today, times)
        prefs.edit {
            putString(KEY_COUNTS, current.encode())
            if (last != null) putString(KEY_LAST, last.encode())
        }
        _state.value = _state.value.copy(counts = current, lastCounts = last ?: _state.value.lastCounts)
    }

    private fun update(next: CheckInState) {
        _state.value = next
        CheckInAlarms.schedule(app, next)
    }

    private fun read(): CheckInState =
        runCatching {
            CheckInState(
                hour = prefs.getInt(KEY_HOUR, -1).takeIf { it in CheckInRules.HOURS } ?: -1,
                weekly = prefs.getBoolean(KEY_WEEKLY, false),
                doneOn = prefs.getString(KEY_DONE_ON, null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                doneWeek = prefs.getString(KEY_DONE_WEEK, null),
                counts = WeekCounts.decode(prefs.getString(KEY_COUNTS, null)),
                lastCounts = WeekCounts.decode(prefs.getString(KEY_LAST, null)),
            )
        }.getOrDefault(CheckInState())

    private companion object {
        const val PREFS = "nonno_checkin"
        const val KEY_HOUR = "hour"
        const val KEY_WEEKLY = "weekly"
        const val KEY_DONE_ON = "done_on"
        const val KEY_DONE_WEEK = "done_week"
        const val KEY_COUNTS = "counts"
        const val KEY_LAST = "last_counts"
    }
}
