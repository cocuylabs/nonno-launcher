package xyz.cocuylabs.nonno.apps

/** Where a newly installed app came from. Play is not treated as safe by itself. */
enum class InstallOrigin { PLAY_STORE, DOWNLOADED_FILE, LOCAL_FILE, OTHER_APP, UNKNOWN }

/** PackageInstaller.packageSource, or [UNKNOWN_API] before Android 13. */
enum class PackageSourceKind { UNSPECIFIED, STORE, LOCAL_FILE, DOWNLOADED_FILE, OTHER, UNKNOWN_API }

private val PLAY_PACKAGES = setOf(PLAY_STORE_PACKAGE, "com.google.android.feedback")

fun classifyInstall(
    installerPackage: String?,
    source: PackageSourceKind,
): InstallOrigin {
    val fromPlay = installerPackage in PLAY_PACKAGES
    return when (source) {
        PackageSourceKind.STORE -> {
            InstallOrigin.PLAY_STORE
        }

        PackageSourceKind.DOWNLOADED_FILE -> {
            InstallOrigin.DOWNLOADED_FILE
        }

        PackageSourceKind.LOCAL_FILE -> {
            InstallOrigin.LOCAL_FILE
        }

        PackageSourceKind.OTHER -> {
            if (fromPlay) InstallOrigin.PLAY_STORE else InstallOrigin.OTHER_APP
        }

        PackageSourceKind.UNSPECIFIED, PackageSourceKind.UNKNOWN_API -> {
            when {
                fromPlay -> InstallOrigin.PLAY_STORE
                installerPackage.isNullOrBlank() -> InstallOrigin.UNKNOWN
                else -> InstallOrigin.OTHER_APP
            }
        }
    }
}
