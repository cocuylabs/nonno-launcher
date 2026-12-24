package xyz.cocuylabs.nonno.family

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.core.app.NotificationManagerCompat
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.home.PhoneReading
import xyz.cocuylabs.nonno.home.readPhone
import java.util.Locale

/** What the remote helper needs to see. No phone numbers and no location, on purpose. */
internal data class PhoneStatus(
    val nonnoVersion: String,
    val androidVersion: String,
    val nonnoIsHome: Boolean,
    /** Null when this Android has no call-screening role. */
    val callScreeningOn: Boolean?,
    val notificationsOn: Boolean,
    /** Null when the phone would not say. */
    val freePercent: Int?,
    val accessApps: List<AccessApp>,
    val trusted: Set<String>,
    /** Null when the phone would not say (plan 004). */
    val batteryPercent: Int? = null,
    /** Null when the phone would not say. */
    val soundOn: Boolean? = null,
)

/** Localized templates, so the builder stays plain Kotlin and testable. */
internal data class StatusWords(
    val title: String,
    val version: String,
    val android: String,
    val homeYes: String,
    val homeNo: String,
    val callsOn: String,
    val callsOff: String,
    val callsNone: String,
    val notificationsOn: String,
    val notificationsOff: String,
    val storage: String,
    val storageUnknown: String,
    val accessNone: String,
    val accessSome: String,
    val trustedApp: String,
    val battery: String,
    val batteryUnknown: String,
    val soundOn: String,
    val soundOff: String,
)

internal object PhoneStatusMessage {
    fun build(
        status: PhoneStatus,
        words: StatusWords,
        locale: Locale,
    ): String {
        val apps =
            status.accessApps.map { app ->
                if (app.packageName in status.trusted) words.trustedApp.format(locale, app.label) else app.label
            }
        return listOf(
            words.title,
            words.version.format(locale, status.nonnoVersion),
            words.android.format(locale, status.androidVersion),
            if (status.nonnoIsHome) words.homeYes else words.homeNo,
            when (status.callScreeningOn) {
                true -> words.callsOn
                false -> words.callsOff
                null -> words.callsNone
            },
            if (status.notificationsOn) words.notificationsOn else words.notificationsOff,
            status.freePercent?.let { words.storage.format(locale, it) } ?: words.storageUnknown,
            status.batteryPercent?.let { words.battery.format(locale, it) } ?: words.batteryUnknown,
            when (status.soundOn) {
                true -> words.soundOn
                false -> words.soundOff
                null -> null
            },
            if (apps.isEmpty()) words.accessNone else words.accessSome.format(locale, apps.joinToString(", ")),
        ).filterNotNull().joinToString("\n")
    }

    /** Whole percent, rounded down. Null when the totals make no sense. */
    fun freePercent(
        freeBytes: Long,
        totalBytes: Long,
    ): Int? {
        if (totalBytes <= 0 || freeBytes < 0) return null
        return (freeBytes.coerceAtMost(totalBytes) * PERCENT / totalBytes).toInt()
    }

    private const val PERCENT = 100L
}

/** Reads the phone. Each read that fails gives the safe "off / unknown" answer (CRITICAL 6). */
internal fun phoneStatusMessage(
    context: Context,
    accessApps: List<AccessApp>,
    trusted: Set<String>,
): String {
    val phone = runCatching { readPhone(context) }.getOrDefault(PhoneReading())
    val storage =
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            PhoneStatusMessage.freePercent(stat.availableBytes, stat.totalBytes)
        }.getOrNull()
    val status =
        PhoneStatus(
            nonnoVersion = BuildConfig.VERSION_NAME,
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            nonnoIsHome = runCatching { nonnoIsHome(context) }.getOrDefault(false),
            callScreeningOn = runCatching { callScreeningHeld(context) }.getOrNull(),
            notificationsOn =
                runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }.getOrDefault(false),
            freePercent = storage,
            accessApps = accessApps,
            trusted = trusted,
            batteryPercent = phone.batteryPercent,
            soundOn = phone.silent?.let { silent -> !silent && phone.doNotDisturb != true },
        )
    val words =
        StatusWords(
            title = context.getString(R.string.status_line_title),
            version = context.getString(R.string.status_line_version),
            android = context.getString(R.string.status_line_android),
            homeYes = context.getString(R.string.status_line_home_yes),
            homeNo = context.getString(R.string.status_line_home_no),
            callsOn = context.getString(R.string.status_line_calls_on),
            callsOff = context.getString(R.string.status_line_calls_off),
            callsNone = context.getString(R.string.status_line_calls_none),
            notificationsOn = context.getString(R.string.status_line_notifications_on),
            notificationsOff = context.getString(R.string.status_line_notifications_off),
            storage = context.getString(R.string.status_line_storage),
            storageUnknown = context.getString(R.string.status_line_storage_unknown),
            accessNone = context.getString(R.string.status_line_access_none),
            accessSome = context.getString(R.string.status_line_access_some),
            trustedApp = context.getString(R.string.status_line_trusted_app),
            battery = context.getString(R.string.status_battery),
            batteryUnknown = context.getString(R.string.status_battery_unknown),
            soundOn = context.getString(R.string.status_sound_on),
            soundOff = context.getString(R.string.status_sound_off),
        )
    return PhoneStatusMessage.build(status, words, context.resources.configuration.locales[0])
}

internal fun nonnoIsHome(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roles = context.getSystemService(RoleManager::class.java) ?: return false
        return roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME)
    }
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
    return resolved?.activityInfo?.packageName == context.packageName
}
