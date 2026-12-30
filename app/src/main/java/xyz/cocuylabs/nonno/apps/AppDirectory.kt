package xyz.cocuylabs.nonno.apps

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.MediaStore
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.net.toUri

data class AppDescription(
    val packageName: String,
    val label: String,
    val origin: InstallOrigin,
    val installerLabel: String?,
)

/** What Nonno can see without QUERY_ALL_PACKAGES. Apps with no home-screen icon may be missing. */
internal class AppDirectory(
    private val context: Context,
) {
    fun launchablePackages(): Set<String>? =
        runCatching {
            val launcher = context.getSystemService(android.content.pm.LauncherApps::class.java) ?: return emptySet()
            launcher
                .getActivityList(null, Process.myUserHandle())
                .map { it.componentName.packageName }
                .toSet()
        }.getOrNull()

    fun describe(packageName: String): AppDescription? {
        val label = appLabel(packageName) ?: return null
        val installer = installerPackage(packageName)
        return AppDescription(
            packageName = packageName,
            label = label,
            origin = classifyInstall(installer, sourceKind(packageName)),
            installerLabel = installer?.let { appLabel(it) },
        )
    }

    fun seesEveryApp(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return true
        return holdsHomeRole()
    }

    fun factoryPackages(): Set<String> =
        setOfNotNull(
            resolvedPackage(Intent(Intent.ACTION_DIAL)),
            resolvedPackage(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)),
            resolvedPackage(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)),
            resolvedPackage(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)),
        )

    /**
     * Plan 025, what «Noticias» opens: Brave when it is here and not waiting for the helper, else the phone's own
     * browser. Null when neither can open. A picker for the helper can come later.
     */
    fun newsPackage(
        pending: Set<String>,
        chosen: String? = null,
    ): String? {
        val installed = launchablePackages() ?: return null
        return pickNews(chosen, installed, resolvedBrowserPackage(), pending)
    }

    /** Plan 027: the app's official Play listing, no referral; Play's own page in a browser when Play is missing. */
    fun openPlayListing(packageName: String): Boolean {
        val play =
            Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()).setPackage(PLAY_STORE_PACKAGE)
        val web = Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$packageName".toUri())
        return start(play.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) || start(web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun isInstalled(packageName: String): Boolean =
        runCatching { context.packageManager.getLaunchIntentForPackage(packageName) != null }.getOrDefault(false)

    /** Plan 026, «Usarla para Noticias»: a browser, or an app Android files under news. */
    fun isNewsCandidate(packageName: String): Boolean =
        runCatching {
            val browses =
                context.packageManager
                    .queryIntentActivities(
                        Intent(Intent.ACTION_VIEW, "https://example.com".toUri()).setPackage(packageName),
                        0,
                    ).isNotEmpty()
            browses ||
                context.packageManager.getApplicationInfo(packageName, 0).category == ApplicationInfo.CATEGORY_NEWS
        }.getOrDefault(false)

    fun carefulKind(packageName: String): CarefulApp? =
        when {
            packageName == PLAY_STORE_PACKAGE || packageName == "com.google.android.feedback" -> CarefulApp.PLAY_STORE
            packageName in FACEBOOK_PACKAGES -> CarefulApp.FACEBOOK
            packageName in FILES_PACKAGES || packageName == resolvedFilesPackage() -> CarefulApp.FILES
            packageName == "com.android.settings" -> CarefulApp.SETTINGS
            packageName in BROWSER_PACKAGES || packageName == resolvedBrowserPackage() -> CarefulApp.BROWSER
            else -> null
        }

    fun listedApps(state: AppWatchState): List<ListedApp> {
        val installed = launchablePackages() ?: return emptyList()
        val factory = factoryPackages()
        return sortListedApps(
            installed.map { packageName ->
                val described = describe(packageName)
                ListedApp(
                    packageName = packageName,
                    label = described?.label ?: packageName,
                    origin = described?.origin ?: InstallOrigin.UNKNOWN,
                    installerLabel = described?.installerLabel,
                    allowed = packageName in state.approved || packageName in factory,
                    asksPin = carefulKind(packageName) != null,
                    factory = packageName in factory,
                )
            },
        )
    }

    fun launchPackage(packageName: String): Boolean {
        val intent = packageIntent(packageName) ?: return false
        return start(intent)
    }

    /**
     * After the warning, the app that was touched: [packageName] when it is known, so a Brave button opens Brave and
     * not the phone's default browser.
     */
    fun launch(
        app: CarefulApp,
        packageName: String? = null,
        newTab: Boolean = false,
    ): Boolean {
        if (newTab && packageName != null && openNewTab(packageName)) return true
        val touched = packageName?.let { packageIntent(it) }
        if (touched != null) return start(touched.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val intent =
            when (app) {
                CarefulApp.PLAY_STORE -> packageIntent(PLAY_STORE_PACKAGE)
                CarefulApp.FACEBOOK -> FACEBOOK_PACKAGES.firstNotNullOfOrNull { packageIntent(it) }
                CarefulApp.BROWSER -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER)
                CarefulApp.FILES -> filesIntent()
                CarefulApp.SETTINGS -> Intent(Settings.ACTION_SETTINGS)
            } ?: return false
        return start(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun uninstall(packageName: String) {
        val intent =
            Intent(Intent.ACTION_DELETE)
                .setData("package:$packageName".toUri())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        start(intent)
    }

    fun firstInstalled(packages: List<String>): String? =
        packages.firstOrNull { packageName ->
            runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
        }

    fun unknownSourceIntent(packageName: String): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
            .setData(Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun filesIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val selector = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_FILES)
            if (selector.resolveActivity(context.packageManager) != null) return selector
        }
        return FILES_PACKAGES.firstNotNullOfOrNull { packageIntent(it) }
    }

    private fun packageIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun installerPackage(packageName: String): String? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(packageName)
            }
        }.getOrNull()

    private fun sourceKind(packageName: String): PackageSourceKind {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return PackageSourceKind.UNKNOWN_API
        return sourceKindAt33(packageName)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun sourceKindAt33(packageName: String): PackageSourceKind =
        runCatching {
            when (context.packageManager.getInstallSourceInfo(packageName).packageSource) {
                PackageInstaller.PACKAGE_SOURCE_STORE -> PackageSourceKind.STORE
                PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE -> PackageSourceKind.LOCAL_FILE
                PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE -> PackageSourceKind.DOWNLOADED_FILE
                PackageInstaller.PACKAGE_SOURCE_OTHER -> PackageSourceKind.OTHER
                else -> PackageSourceKind.UNSPECIFIED
            }
        }.getOrDefault(PackageSourceKind.UNSPECIFIED)

    private fun appLabel(packageName: String): String? =
        runCatching {
            val info: ApplicationInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(info).toString()
        }.getOrNull()

    @RequiresApi(Build.VERSION_CODES.R)
    private fun holdsHomeRole(): Boolean {
        val roles = context.getSystemService(RoleManager::class.java) ?: return false
        return roles.isRoleHeld(RoleManager.ROLE_HOME)
    }

    private fun resolvedBrowserPackage(): String? =
        resolvedPackage(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER))

    private fun resolvedFilesPackage(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return resolvedPackage(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_FILES))
    }

    private fun resolvedPackage(intent: Intent): String? =
        runCatching { intent.resolveActivity(context.packageManager)?.packageName }.getOrNull()

    /**
     * Plan 025: «Noticias» opens a browser on a new tab, where Brave keeps Brave News, through the browser's own
     * «New tab» shortcut. Only the default launcher may start another app's shortcut, and Nonno is it; anything else
     * (no such shortcut, not the launcher right now) is false and the app opens as usual.
     */
    private fun openNewTab(packageName: String): Boolean =
        runCatching {
            val launcher = context.getSystemService(LauncherApps::class.java) ?: return false
            if (!launcher.hasShortcutHostPermission()) return false
            val query =
                LauncherApps
                    .ShortcutQuery()
                    .setPackage(packageName)
                    .setQueryFlags(
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC,
                    )
            val shortcut =
                launcher.getShortcuts(query, Process.myUserHandle())?.firstOrNull { info ->
                    info.id.contains(NEW_TAB, ignoreCase = true) &&
                        !info.id.contains(PRIVATE, ignoreCase = true) &&
                        !info.id.contains(INCOGNITO, ignoreCase = true)
                } ?: return false
            launcher.startShortcut(shortcut, null, null)
            true
        }.getOrDefault(false)

    private fun start(intent: Intent): Boolean =
        runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)

    private companion object {
        // Chromium browsers call it «new-tab-shortcut» (Brave, Chrome); its private twin is left alone.
        const val NEW_TAB = "new-tab"
        const val PRIVATE = "private"
        const val INCOGNITO = "incognito"
    }
}

/**
 * What «Noticias» opens: the app the helper chose (plan 026), then Brave, then the phone's browser; whichever is here
 * and not waiting for the helper.
 */
internal fun pickNews(
    chosen: String?,
    installed: Set<String>,
    defaultBrowser: String?,
    pending: Set<String>,
): String? =
    listOfNotNull(chosen?.takeIf { it in installed }, BRAVE_PACKAGE.takeIf { it in installed }, defaultBrowser)
        .firstOrNull { it !in pending }
