package xyz.cocuylabs.nonno.family

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.TelecomManager
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationManagerCompat

internal data class DeviceSnapshot(
    val notificationsOn: Boolean,
    val callScreeningOn: Boolean?,
    val locationOn: Boolean,
    val homeApp: String,
    val screeningApp: String,
    val dialerApp: String,
)

internal fun deviceSnapshot(
    context: Context,
    locationOn: Boolean,
): DeviceSnapshot {
    val atLeastQ = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
    return DeviceSnapshot(
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled(),
        callScreeningOn = callScreeningHeld(context),
        locationOn = locationOn,
        homeApp = homePackage(context),
        screeningApp = if (atLeastQ) screeningPackage(context) else "",
        dialerApp = dialerPackage(context),
    )
}

internal fun callScreeningHeld(context: Context): Boolean? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    val roles = context.getSystemService(RoleManager::class.java) ?: return null
    if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) return null
    return roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}

private fun homePackage(context: Context): String {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val pkg =
        context.packageManager
            .resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
            ?: return ""
    if (pkg == "android" || pkg.endsWith("ResolverActivity")) return ""
    return appLabel(context, pkg)
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun screeningPackage(context: Context): String {
    val roles = context.getSystemService(RoleManager::class.java) ?: return ""
    if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) return ""
    val holder = hiddenHolders(roles, RoleManager.ROLE_CALL_SCREENING).firstOrNull()
    if (holder != null) return appLabel(context, holder)
    return if (roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
        context.getString(xyz.cocuylabs.nonno.R.string.options_default_nonno)
    } else {
        ""
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun hiddenHolders(
    roles: RoleManager,
    role: String,
): List<String> =
    runCatching {
        val method =
            runCatching { RoleManager::class.java.getMethod("getRoleHolders", String::class.java) }
                .getOrElse { RoleManager::class.java.getDeclaredMethod("getRoleHolders", String::class.java) }
        method.isAccessible = true
        (method.invoke(roles, role) as? List<*>)?.filterIsInstance<String>().orEmpty()
    }.getOrDefault(emptyList())

private fun dialerPackage(context: Context): String {
    val pkg =
        runCatching { context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage }.getOrNull()
    if (pkg.isNullOrEmpty()) return ""
    return appLabel(context, pkg)
}

/** True when that app may install unknown packages. Null when this phone will not say. */
internal fun installsFrom(
    context: Context,
    packageName: String,
): Boolean? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    return runCatching {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return null
        val uid = context.packageManager.getApplicationInfo(packageName, 0).uid
        unknownInstallAllowed(appOps, uid, packageName)
    }.getOrNull()
}

@RequiresApi(Build.VERSION_CODES.Q)
@Suppress("DEPRECATION")
private fun unknownInstallAllowed(
    appOps: AppOpsManager,
    uid: Int,
    packageName: String,
): Boolean = appOps.unsafeCheckOpNoThrow(OP_REQUEST_INSTALL_PACKAGES, uid, packageName) == AppOpsManager.MODE_ALLOWED

private const val OP_REQUEST_INSTALL_PACKAGES = "android:request_install_packages"

private fun appLabel(
    context: Context,
    packageName: String,
): String {
    if (packageName == context.packageName) return context.getString(xyz.cocuylabs.nonno.R.string.options_default_nonno)
    return runCatching {
        val info = context.packageManager.getApplicationInfo(packageName, 0)
        context.packageManager.getApplicationLabel(info).toString()
    }.getOrDefault("")
}

/**
 * Apps that can read or control the screen, read notifications, or manage the phone.
 * No permission is needed for any of these reads. Each one fails on its own and then
 * reports nothing, so a phone that refuses one check still gets the others (CRITICAL 6).
 */
internal fun specialAccessApps(context: Context): List<AccessApp> {
    val grants =
        accessibilityGrants(context) + deviceAdminGrants(context) + notificationListenerGrants(context)
    return runCatching { SpecialAccess.flag(grants, context.packageName) }.getOrDefault(emptyList())
}

private fun accessibilityGrants(context: Context): List<AccessGrant> =
    runCatching {
        val manager = context.getSystemService(AccessibilityManager::class.java) ?: return emptyList()
        manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).mapNotNull { info ->
            val app = info.resolveInfo?.serviceInfo?.applicationInfo ?: return@mapNotNull null
            val label = runCatching { app.loadLabel(context.packageManager).toString() }.getOrDefault("")
            AccessGrant(app.packageName, label, AccessKind.SCREEN, app.flags)
        }
    }.getOrDefault(emptyList())

private fun deviceAdminGrants(context: Context): List<AccessGrant> =
    runCatching {
        val manager = context.getSystemService(DevicePolicyManager::class.java) ?: return emptyList()
        manager.activeAdmins.orEmpty().map { grantFor(context, it.packageName, AccessKind.ADMIN) }
    }.getOrDefault(emptyList())

// Android's own list of allowed listeners, read through AndroidX. The setting is @Readable on
// Android 12+, so no permission is needed; if a later Android closes it, this reports nothing.
private fun notificationListenerGrants(context: Context): List<AccessGrant> =
    runCatching {
        NotificationManagerCompat.getEnabledListenerPackages(context).map {
            grantFor(context, it, AccessKind.NOTIFICATIONS)
        }
    }.getOrDefault(emptyList())

private fun grantFor(
    context: Context,
    packageName: String,
    kind: AccessKind,
): AccessGrant {
    val info = runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.getOrNull()
    val label = info?.let { runCatching { it.loadLabel(context.packageManager).toString() }.getOrNull() }
    return AccessGrant(packageName, label.orEmpty(), kind, info?.flags)
}
