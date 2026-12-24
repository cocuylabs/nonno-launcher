package xyz.cocuylabs.nonno.medicine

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
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Two inexact alarms at the next reminder, without the exact-alarm permission (plan 010 step 2): a 10-minute
 * window, and one allowed while idle for Doze. The idle one alone may come up to an hour late, after the band
 * is gone (seen on Android 14). Whichever comes first notifies; the other finds the dose already notified.
 * A reboot or a change of time or zone sets them again.
 */
internal object MedicineAlarms {
    const val ACTION_DUE = "xyz.cocuylabs.nonno.MEDICINE_DUE"

    fun scheduleNext(
        context: Context,
        medicines: List<Medicine>,
    ) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val windowed = pending(context, REQUEST_WINDOW)
        val idle = pending(context, REQUEST_IDLE)
        alarm.cancel(windowed)
        alarm.cancel(idle)
        val next = MedicineSchedule.next(medicines, ZonedDateTime.now())?.toInstant()?.toEpochMilli() ?: return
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
            Intent(context, MedicineAlarmReceiver::class.java).setAction(ACTION_DUE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private const val REQUEST_WINDOW = 21
    private const val REQUEST_IDLE = 22
    private val WINDOW_MILLIS = TimeUnit.MINUTES.toMillis(10)
}

class MedicineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val store = (context.applicationContext as NonnoApp).container.medicines
        val list = store.medicines.value
        if (intent.action == MedicineAlarms.ACTION_DUE) {
            MedicineSchedule
                .due(list, ZonedDateTime.now(), store.taken.value)
                .lastOrNull()
                ?.takeIf { store.markNotified(it) }
                ?.let { MedicineNotifier.show(context, it) }
        }
        MedicineAlarms.scheduleNext(context, list)
    }
}

internal object MedicineNotifier {
    private const val CHANNEL_ID = "medicine"
    private const val NOTIFICATION_ID = 1010

    fun show(
        context: Context,
        dose: Dose,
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
                context.getString(R.string.medicine_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ),
        )
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val title = context.getString(R.string.medicine_due, dose.medicine.name)
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_nonno)
                .setContentTitle(title)
                .setContentText(context.getString(R.string.medicine_due_body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setTimeoutAfter(TimeUnit.MINUTES.toMillis(MedicineSchedule.SHOWN_MINUTES))
                .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
