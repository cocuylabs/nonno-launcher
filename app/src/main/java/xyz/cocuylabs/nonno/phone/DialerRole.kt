package xyz.cocuylabs.nonno.phone

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat

/**
 * Nonno as the phone app (plan 003), off from the factory: the helper turns it on behind the PIN, and Android
 * asks before it changes. The dialer screen stays switched off while Nonno does not hold the role, so a phone
 * number tapped in another app never offers Nonno as a choice.
 */
internal object DialerRole {
    fun held(context: Context): Boolean =
        runCatching {
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage == context.packageName
        }.getOrDefault(false)

    /** Android's own question, or null when this phone does not offer it. Turns the dialer screen on first. */
    fun request(context: Context): Intent? {
        setDialer(context, true)
        val intent =
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roles = context.getSystemService(RoleManager::class.java)
                    roles
                        ?.takeIf {
                            it.isRoleAvailable(
                                RoleManager.ROLE_DIALER,
                            )
                        }?.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                } else {
                    Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
                        .putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
                }
            }.getOrNull()
        if (intent == null) setDialer(context, false)
        return intent
    }

    /** After Android answers, or when Nonno opens: the dialer screen is on only while Nonno holds the role. */
    fun sync(context: Context): Boolean = setDialer(context, held(context))

    /** «Volver al teléfono del sistema»: Android's default-apps settings, where the person picks the phone app. */
    fun systemSettings(): Intent =
        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun canPlaceCalls(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

    /** Places the call through Android's Telecom, which also handles emergency numbers. False when it refused. */
    fun place(
        context: Context,
        number: String,
    ): Boolean {
        if (!canPlaceCalls(context)) return false
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return false
        return try {
            telecom.placeCall(Uri.fromParts("tel", number, null), Bundle())
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun setDialer(
        context: Context,
        on: Boolean,
    ): Boolean {
        val state =
            if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        return runCatching {
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context, DialerActivity::class.java),
                state,
                PackageManager.DONT_KILL_APP,
            )
        }.isSuccess
    }
}
