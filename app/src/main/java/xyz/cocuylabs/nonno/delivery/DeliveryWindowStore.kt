package xyz.cocuylabs.nonno.delivery

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.clock.ReminderAlarm

/** Local end time of the delivery window. Nothing here leaves the phone. */
class DeliveryWindowStore(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _until = MutableStateFlow(prefs.getLong(KEY_UNTIL, 0L))
    val until: StateFlow<Long> = _until.asStateFlow()

    fun currentUntil(nowMillis: Long): Long {
        val until = _until.value
        if (until != 0L && nowMillis >= until) {
            clear()
            return 0L
        }
        return until
    }

    fun start(untilMillis: Long) {
        prefs.edit {
            putLong(KEY_UNTIL, untilMillis)
            putBoolean(KEY_WARNED, false)
        }
        _until.value = untilMillis
        DeliveryAlarms.schedule(appContext, untilMillis)
    }

    fun clear() {
        prefs.edit {
            remove(KEY_UNTIL)
            remove(KEY_WARNED)
        }
        _until.value = 0L
        DeliveryAlarms.cancel(appContext)
        DeliveryNotifier.cancel(appContext)
    }

    fun ensureScheduled(nowMillis: Long = System.currentTimeMillis()) {
        val until = currentUntil(nowMillis)
        if (until != 0L) DeliveryAlarms.schedule(appContext, until)
    }

    /** Returns true the first time the ten-minute warning should be shown. */
    fun markWarned(): Boolean {
        if (prefs.getBoolean(KEY_WARNED, false)) return false
        prefs.edit { putBoolean(KEY_WARNED, true) }
        return true
    }

    private companion object {
        const val PREFS = "nonno_delivery"
        const val KEY_UNTIL = "until"
        const val KEY_WARNED = "warned"
    }
}

internal object DeliveryAlarms {
    const val ACTION_WARN = "xyz.cocuylabs.nonno.DELIVERY_WARN"
    const val ACTION_END = "xyz.cocuylabs.nonno.DELIVERY_END"

    fun schedule(
        context: Context,
        untilMillis: Long,
    ) {
        val now = System.currentTimeMillis()
        val warnAt = untilMillis - DeliveryLinks.WARN_BEFORE_MILLIS
        // Two alarms each (ReminderAlarm): the warning dedupes with markWarned, and ending twice is harmless.
        if (warnAt >
            now
        ) {
            ReminderAlarm.set(context, warnAt, pending(context, ACTION_WARN, 11), pending(context, ACTION_WARN, 13))
        }
        ReminderAlarm.set(context, untilMillis, pending(context, ACTION_END, 12), pending(context, ACTION_END, 14))
    }

    fun cancel(context: Context) {
        ReminderAlarm.cancel(
            context,
            pending(context, ACTION_WARN, 11),
            pending(context, ACTION_WARN, 13),
            pending(context, ACTION_END, 12),
            pending(context, ACTION_END, 14),
        )
    }

    private fun pending(
        context: Context,
        action: String,
        request: Int,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            request,
            Intent(context, DeliveryAlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
