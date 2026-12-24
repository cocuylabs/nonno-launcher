package xyz.cocuylabs.nonno.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import java.util.concurrent.TimeUnit

/**
 * How Nonno sets a time-of-day alarm without the exact-alarm permission: one with a 10-minute window and one
 * allowed while idle, for Doze. The idle one alone may come up to an hour late (seen on Android 14). Receivers
 * must tolerate both arriving; whichever comes first does the work.
 */
internal object ReminderAlarm {
    private val WINDOW_MILLIS = TimeUnit.MINUTES.toMillis(10)

    fun set(
        context: Context,
        atMillis: Long,
        windowed: PendingIntent,
        idle: PendingIntent,
    ) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        alarm.setWindow(AlarmManager.RTC_WAKEUP, atMillis, WINDOW_MILLIS, windowed)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, idle)
    }

    fun cancel(
        context: Context,
        vararg pending: PendingIntent,
    ) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        pending.forEach(alarm::cancel)
    }
}
