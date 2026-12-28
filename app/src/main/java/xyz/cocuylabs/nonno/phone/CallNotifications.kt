package xyz.cocuylabs.nonno.phone

import android.Manifest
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
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.ContactBook
import xyz.cocuylabs.nonno.family.ContactMatch
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeRegion

/**
 * The call's notification (plan 003): a ringing call fills the screen, also on a locked phone (JC, 2026-12-25:
 * only this screen may show over the lock screen), with «Contestar» and «Colgar»; a call in progress stays as an
 * ongoing notification that opens the call screen. Without the notification permission the call screen still
 * opens by itself on a phone in use, and Android still rings.
 */
internal object CallNotifications {
    private const val CHANNEL_RINGING = "calls_ringing"
    private const val CHANNEL_ONGOING = "calls_ongoing"
    private const val ID = 3001

    /**
     * [screenShown]: Nonno's call screen is in front. A ringing call then goes on the quiet channel, so Android does
     * not drop its banner over «Te están llamando» and the caller's name (seen on a Xiaomi in use, 2026-12-28).
     */
    fun update(
        context: Context,
        view: CallView?,
        screenShown: Boolean,
    ) {
        val manager = NotificationManagerCompat.from(context)
        if (view == null || view.phase == CallPhase.ENDED) {
            manager.cancel(ID)
            return
        }
        if (!allowed(context)) return
        ensureChannels(context)
        // Moving a ringing call to the quiet channel: the old banner goes first, or Android may keep it up.
        if (view.phase == CallPhase.RINGING && screenShown) manager.cancel(ID)
        val caller =
            Person
                .Builder()
                .setName(callerName(context, view))
                .setImportant(true)
                .build()
        val open = CallActivity.pending(context, answer = false)
        val notification =
            if (view.phase == CallPhase.RINGING) {
                NotificationCompat
                    .Builder(context, if (screenShown) CHANNEL_ONGOING else CHANNEL_RINGING)
                    .setSmallIcon(R.drawable.ic_stat_nonno)
                    .setContentTitle(caller.name)
                    .setContentText(context.getString(R.string.call_incoming))
                    .setCategory(NotificationCompat.CATEGORY_CALL)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setOngoing(true)
                    .setContentIntent(open)
                    .apply { if (!screenShown) setFullScreenIntent(open, true) }
                    .setStyle(
                        NotificationCompat.CallStyle.forIncomingCall(
                            caller,
                            CallActionReceiver.pending(context, CallActionReceiver.DECLINE),
                            CallActivity.pending(context, answer = true),
                        ),
                    ).build()
            } else {
                NotificationCompat
                    .Builder(context, CHANNEL_ONGOING)
                    .setSmallIcon(R.drawable.ic_stat_nonno)
                    .setContentTitle(caller.name)
                    .setContentText(context.getString(R.string.call_in_progress))
                    .setCategory(NotificationCompat.CATEGORY_CALL)
                    .setOngoing(true)
                    .setContentIntent(open)
                    .apply {
                        if (view.connectedAtMillis > 0L) setWhen(view.connectedAtMillis).setUsesChronometer(true)
                    }.addAction(
                        R.drawable.ic_stat_nonno,
                        context.getString(R.string.call_hang_up),
                        CallActionReceiver.pending(context, CallActionReceiver.HANG_UP),
                    ).build()
            }
        try {
            manager.notify(ID, notification)
        } catch (_: SecurityException) {
            // The permission went away between the check and now; the call screen still opens and Android rings.
        }
    }

    /** The saved contact's name, the number, or «Número oculto». A failed lookup shows the number (rule 6). */
    fun callerName(
        context: Context,
        view: CallView,
    ): String {
        val number = view.number ?: return context.getString(R.string.call_hidden_number)
        val match = runCatching { ContactBook.lookup(context, number) }.getOrDefault(ContactMatch.Unknown)
        return (match as? ContactMatch.Named)?.name ?: HelperNumbers.display(number, HomeRegion.numberRegion(context))
    }

    private fun allowed(context: Context): Boolean {
        val granted =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_RINGING,
                context.getString(R.string.call_channel_ringing),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                // Telecom already plays the ringtone; a second sound from the notification would clash with it.
                setSound(null, null)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ONGOING,
                context.getString(R.string.call_channel_ongoing),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }
}

/** «Colgar» from the notification. «Contestar» opens the call screen instead, which answers. */
class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        when (intent.action) {
            DECLINE -> CallBook.decline()
            HANG_UP -> CallBook.hangUp()
        }
    }

    internal companion object {
        const val DECLINE = "xyz.cocuylabs.nonno.call.DECLINE"
        const val HANG_UP = "xyz.cocuylabs.nonno.call.HANG_UP"

        fun pending(
            context: Context,
            action: String,
        ): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                action.hashCode(),
                Intent(context, CallActionReceiver::class.java).setAction(action),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
