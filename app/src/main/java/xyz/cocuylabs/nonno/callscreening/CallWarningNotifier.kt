package xyz.cocuylabs.nonno.callscreening

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.FamilyAlertActivity
import xyz.cocuylabs.nonno.phone.CallScreenWatch
import xyz.cocuylabs.nonno.phone.DialerRole
import xyz.cocuylabs.nonno.phone.XiaomiCallAccess

internal object CallWarningNotifier {
    const val CHANNEL_ID = "call_warnings"

    /**
     * With Nonno as the phone app its call screen already shows the warning, and the heads-up banner covered «Te
     * están llamando» (plan 003, seen on the emulator): the same warning then goes to the shade only, without a
     * banner or a sound over the ringtone.
     */
    const val QUIET_CHANNEL_ID = "call_warnings_quiet"
    const val NOTIFICATION_ID = 1001
    const val EXTRA_DIGITS = "digits"

    fun show(
        context: Context,
        risk: CallRisk,
        digits: String,
        deliveryUntilMillis: Long,
    ) {
        if (!risk.warns) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        ensureChannel(context)
        // Only when Nonno's screen really opens: a phone that blocked it (CallScreenWatch) or a Xiaomi missing its
        // two permissions shows the call only as a notification, and then the warning must still come down.
        val onCallScreen =
            runCatching {
                DialerRole.held(context) && !CallScreenWatch.blocked(context) && !XiaomiCallAccess.missing(context)
            }.getOrDefault(false)
        val message = message(context, risk, deliveryUntilMillis)
        val notification =
            NotificationCompat
                .Builder(context, if (onCallScreen) QUIET_CHANNEL_ID else CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_nonno)
                .setContentTitle(context.getString(titleRes(risk)))
                .setSubText(context.getString(levelRes(risk.level)))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(if (onCallScreen) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setAutoCancel(true)
                .apply {
                    if (risk.level != RiskLevel.GREEN) {
                        // Plan 022, D4: «It is a delivery» only matters when orange and red can be silenced.
                        if (silencing(context)) {
                            addAction(
                                R.drawable.ic_stat_nonno,
                                context.getString(R.string.call_action_delivery),
                                action(context, digits, ACTION_DELIVERY),
                            )
                        }
                        addAction(
                            R.drawable.ic_stat_nonno,
                            context.getString(R.string.call_action_unknown),
                            unknownAction(context, digits),
                        )
                    }
                }.build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun message(
        context: Context,
        risk: CallRisk,
        deliveryUntilMillis: Long,
    ): String {
        if (risk.level == RiskLevel.GREEN && RiskReason.DELIVERY_WINDOW in risk.reasons && deliveryUntilMillis > 0L) {
            val locale = context.resources.configuration.locales[0]
            return context.getString(R.string.call_warning_green, formatDeliveryTime(deliveryUntilMillis, locale))
        }
        val base = context.getString(messageRes(risk))
        // Only the reminder to ask: the word itself never goes in a notification, which shows on the lock screen.
        val hasWord =
            runCatching {
                (context.applicationContext as NonnoApp)
                    .container.secretWord.word.value != null
            }.getOrDefault(false)
        return if (hasWord &&
            risk.level != RiskLevel.GREEN
        ) {
            base + "\n" + context.getString(R.string.secret_word_in_warning)
        } else {
            base
        }
    }

    private fun silencing(context: Context): Boolean =
        runCatching {
            (context.applicationContext as NonnoApp)
                .container.familySettings.silenceRisky.value
        }.getOrDefault(false)

    // A number on the FTC list says who reported it, never that it is a scam (rule 11).
    fun titleRes(risk: CallRisk): Int =
        if (RiskReason.SUSPECT_LIST in risk.reasons) R.string.call_title_reported else levelTitleRes(risk)

    private fun levelTitleRes(risk: CallRisk): Int =
        when (risk.level) {
            RiskLevel.GREEN -> R.string.call_title_green
            RiskLevel.YELLOW -> R.string.call_title_yellow
            RiskLevel.ORANGE -> R.string.call_title_orange
            RiskLevel.RED -> R.string.call_title_red
        }

    private fun levelRes(level: RiskLevel): Int =
        when (level) {
            RiskLevel.GREEN -> R.string.call_level_expected
            RiskLevel.YELLOW -> R.string.call_level_notice
            RiskLevel.ORANGE -> R.string.call_level_alert
            RiskLevel.RED -> R.string.call_level_risk
        }

    fun messageRes(risk: CallRisk): Int =
        when {
            RiskReason.SUSPECT_LIST in risk.reasons -> R.string.call_warning_reported
            risk.level == RiskLevel.GREEN && RiskReason.MARKED_DELIVERY in risk.reasons -> R.string.call_warning_marked
            risk.level == RiskLevel.ORANGE -> R.string.call_warning_orange
            risk.level == RiskLevel.RED -> R.string.call_warning_red
            else -> R.string.call_warning_yellow
        }

    private fun action(
        context: Context,
        digits: String,
        actionName: String,
    ): PendingIntent {
        val intent =
            Intent(context, CallWarningReceiver::class.java)
                .setAction(actionName)
                .putExtra(EXTRA_DIGITS, digits)
        val requestCode = if (actionName == ACTION_DELIVERY) 1 else 2
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun unknownAction(
        context: Context,
        digits: String,
    ): PendingIntent {
        val intent =
            Intent(context, FamilyAlertActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_DIGITS, digits)
        return PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.call_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            )
        manager.createNotificationChannel(channel)
        manager.createNotificationChannel(
            NotificationChannel(
                QUIET_CHANNEL_ID,
                context.getString(R.string.call_channel_quiet_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    const val ACTION_DELIVERY = "xyz.cocuylabs.nonno.CALL_DELIVERY"
    const val ACTION_UNKNOWN = "xyz.cocuylabs.nonno.CALL_UNKNOWN"
}
