package xyz.cocuylabs.nonno.phone

import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings

/**
 * MIUI (Xiaomi, Redmi, POCO) adds two permissions of its own, off for a new app: «Mostrar en pantalla de bloqueo» and
 * «Abrir nuevas ventanas mientras se ejecuta en segundo plano». Without them the call screen does not open by itself
 * over the lock screen or another app; only the notification shows (plan 003, seen on a Xiaomi, 2026-12-29). Android
 * cannot grant them; the helper turns them on in MIUI's own screen, which this opens.
 */
internal object XiaomiCallAccess {
    private const val OP_SHOW_WHEN_LOCKED = 10020
    private const val OP_BACKGROUND_START = 10021
    private const val EDITOR_ACTION = "miui.intent.action.APP_PERM_EDITOR"
    private const val EDITOR_PACKAGE = "com.miui.securitycenter"
    private const val EDITOR_CLASS = "com.miui.permcenter.permissions.PermissionsEditorActivity"

    fun isXiaomi(): Boolean = Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)

    /**
     * True only when MIUI says one of the two is off. Any doubt (another phone, an op MIUI renamed, reflection
     * refused) reads as false, so no other phone ever sees the step.
     */
    fun missing(context: Context): Boolean {
        if (!isXiaomi()) return false
        return listOf(OP_SHOW_WHEN_LOCKED, OP_BACKGROUND_START).any { allowed(context, it) == false }
    }

    /** MIUI's permission screen for Nonno, or the app's Android settings when this MIUI has no such screen. */
    fun open(context: Context) {
        val editor =
            Intent(EDITOR_ACTION)
                .setClassName(EDITOR_PACKAGE, EDITOR_CLASS)
                .putExtra("extra_pkgname", context.packageName)
        val details =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        for (intent in listOf(editor, details)) {
            try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: ActivityNotFoundException) {
                // Try the next screen.
            } catch (_: SecurityException) {
                // MIUI may refuse its screen to other apps; the app's settings still lead there.
            }
        }
    }

    // MIUI's own ops have no public name, so AppOpsManager's int overload is the only way to read them.
    private fun allowed(
        context: Context,
        op: Int,
    ): Boolean? =
        runCatching {
            val ops = context.getSystemService(AppOpsManager::class.java) ?: return null
            val check =
                AppOpsManager::class.java.getMethod(
                    "checkOpNoThrow",
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType,
                    String::class.java,
                )
            val mode = check.invoke(ops, op, Process.myUid(), context.packageName) as? Int ?: return null
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrNull()
}
