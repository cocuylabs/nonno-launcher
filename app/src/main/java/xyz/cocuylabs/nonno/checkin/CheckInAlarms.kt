package xyz.cocuylabs.nonno.checkin

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.MainActivity
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/** The daily reminder hour, with the same two inexact alarms as the medicine reminders (plan 010). */
internal object CheckInAlarms {
    const val ACTION_DUE = "xyz.cocuylabs.nonno.CHECK_IN_DUE"
    private const val REQUEST_WINDOW = 31
    private const val REQUEST_IDLE = 32
    private val WINDOW_MILLIS = TimeUnit.MINUTES.toMillis(10)

    fun hourFor(state: CheckInState): Int =
        when {
            state.hour in 0..23 -> state.hour
            state.weekly -> CheckInRules.SUMMARY_DEFAULT_HOUR
            else -> -1
        }

    fun schedule(
        context: Context,
        state: CheckInState,
    ) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val windowed = pending(context, REQUEST_WINDOW)
        val idle = pending(context, REQUEST_IDLE)
        alarm.cancel(windowed)
        alarm.cancel(idle)
        val next = CheckInRules.nextAt(ZonedDateTime.now(), hourFor(state))?.toInstant()?.toEpochMilli() ?: return
        alarm.setWindow(AlarmManager.RTC_WAKEUP, next, WINDOW_MILLIS, windowed)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, idle)
    }

    private fun pending(
        context: Context,
        request: Int,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            request,
            Intent(context, CheckInAlarmReceiver::class.java).setAction(ACTION_DUE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}

class CheckInAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val container = (context.applicationContext as NonnoApp).container
        val state = container.checkIn.state.value
        val paired = container.pairingStore.record()?.helperE164 != null
        if (intent.action == CheckInAlarms.ACTION_DUE && paired) {
            val now = ZonedDateTime.now()
            val daily = state.hour in 0..23 && state.doneOn != now.toLocalDate()
            val summary =
                state.weekly && now.dayOfWeek == DayOfWeek.MONDAY &&
                    state.doneWeek != CheckInRules.weekOf(now.toLocalDate())
            when {
                daily -> CheckInNotifier.show(context, R.string.checkin_question)
                summary -> CheckInNotifier.show(context, R.string.summary_question)
            }
        }
        CheckInAlarms.schedule(context, state)
    }
}

internal object CheckInNotifier {
    private const val CHANNEL_ID = "check_in"
    private const val NOTIFICATION_ID = 1015

    fun show(
        context: Context,
        title: Int,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.checkin_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_nonno)
                .setContentTitle(context.getString(title))
                .setContentText(context.getString(R.string.checkin_open))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setTimeoutAfter(TimeUnit.HOURS.toMillis(CheckInRules.SHOWN_HOURS.toLong()))
                .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
