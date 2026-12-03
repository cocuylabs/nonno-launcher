package xyz.cocuylabs.nonno.delivery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import xyz.cocuylabs.nonno.NonnoApp

/** Warns ten minutes before the window ends, then closes it. A reboot schedules the same alarms again. */
class DeliveryAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val store = (context.applicationContext as NonnoApp).container.deliveryWindows
        val now = System.currentTimeMillis()
        val until = store.currentUntil(now)
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                if (until != 0L) DeliveryAlarms.schedule(context, until)
            }

            DeliveryAlarms.ACTION_END -> {
                store.clear()
            }

            DeliveryAlarms.ACTION_WARN -> {
                if (until != 0L && store.markWarned()) DeliveryNotifier.showEnding(context, until)
            }
        }
    }
}
