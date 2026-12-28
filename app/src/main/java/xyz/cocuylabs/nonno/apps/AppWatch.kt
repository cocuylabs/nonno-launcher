package xyz.cocuylabs.nonno.apps

import android.app.role.RoleManager
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import android.util.Log
import androidx.annotation.RequiresApi
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R

/** Notices installs while Nonno is running, and catches up the next time it starts. */
internal class AppWatch(
    private val context: Context,
    private val store: QuarantineStore,
    private val directory: AppDirectory,
) {
    private var started = false

    fun start() {
        if (started) return
        started = true
        refresh(announce = true)
        val launcher = context.getSystemService(LauncherApps::class.java) ?: return
        launcher.registerCallback(callback)
    }

    fun refresh(announce: Boolean) {
        // Nonno only quarantines while it is the home app.
        if (!canSeeInstalledApps()) return
        val installed = directory.launchablePackages() ?: return
        val before = store.state().pending
        store.apply(reconcileApps(store.state(), installed, context.packageName))
        val pending = store.state().pending
        if (pending.isEmpty()) {
            NewAppNotifier.cancel(context)
            return
        }
        val arrived = pending - before
        if (announce) {
            val counted =
                runCatching { (context.applicationContext as NonnoApp).container.checkIn.countNewApps(arrived.size) }
            if (counted.isFailure) Log.i("NonnoAppWatch", "weekly count was not saved")
        }
        if (announce && arrived.isNotEmpty()) {
            val labels = arrived.associateWith { directory.describe(it)?.label }
            val warned = arrived.firstNotNullOfOrNull { app -> AppWarning.of(app, labels[app])?.let { app to it } }
            val name = labels[warned?.first ?: arrived.first()] ?: context.getString(R.string.apps_unknown_name)
            val title: String
            val text: String
            if (warned != null) {
                title = context.getString(warned.second.title, name)
                text = context.getString(warned.second.body)
            } else if (arrived.size == 1) {
                title = context.getString(R.string.apps_notice_title_one, name)
                text = context.getString(R.string.apps_notice_one)
            } else {
                title = context.resources.getQuantityString(R.plurals.apps_notice_many, arrived.size, arrived.size)
                text = context.getString(R.string.apps_notice_many_tap)
            }
            NewAppNotifier.show(context, title, text)
        }
    }

    private val callback =
        object : LauncherApps.Callback() {
            override fun onPackageRemoved(
                packageName: String?,
                user: UserHandle?,
            ) {
                refresh(announce = false)
            }

            override fun onPackageAdded(
                packageName: String?,
                user: UserHandle?,
            ) {
                refresh(announce = true)
            }

            override fun onPackageChanged(
                packageName: String?,
                user: UserHandle?,
            ) = Unit

            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) = Unit

            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) = Unit
        }

    private fun canSeeInstalledApps(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return true
        return holdsHomeRole()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun holdsHomeRole(): Boolean {
        val roles = context.getSystemService(RoleManager::class.java) ?: return false
        return roles.isRoleHeld(RoleManager.ROLE_HOME)
    }
}
