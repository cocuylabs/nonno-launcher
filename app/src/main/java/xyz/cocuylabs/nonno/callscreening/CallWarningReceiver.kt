package xyz.cocuylabs.nonno.callscreening

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/** Records "this is a delivery person" for 24 hours, or just closes the warning. */
class CallWarningReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val digits = intent.getStringExtra(CallWarningNotifier.EXTRA_DIGITS).orEmpty().filter { it.isDigit() }
        if (intent.action == CallWarningNotifier.ACTION_DELIVERY && digits.isNotEmpty()) {
            ScreenedCallLog(context).markDelivery(digits, System.currentTimeMillis())
        }
        NotificationManagerCompat.from(context).cancel(CallWarningNotifier.NOTIFICATION_ID)
    }
}
