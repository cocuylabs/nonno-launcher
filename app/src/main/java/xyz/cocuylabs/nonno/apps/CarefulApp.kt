package xyz.cocuylabs.nonno.apps

/** Apps the helper opens from Nonno only after the PIN and the scam warning. */
enum class CarefulApp { PLAY_STORE, FACEBOOK, BROWSER, FILES, SETTINGS }

const val PLAY_STORE_PACKAGE = "com.android.vending"
val FACEBOOK_PACKAGES = listOf("com.facebook.katana", "com.facebook.lite")

// Brave too (plan 025: suggested for «Noticias»): without it a Brave button opened with no warning.
val BROWSER_PACKAGES =
    listOf("com.android.chrome", "org.mozilla.firefox", "com.sec.android.app.sbrowser", BRAVE_PACKAGE)
const val BRAVE_PACKAGE = "com.brave.browser"
val FILES_PACKAGES =
    listOf("com.google.android.apps.nbu.files", "com.google.android.documentsui", "com.android.documentsui")

/** Chrome, Facebook, and Files can be allowed to install APKs. Nonno only opens the system switch. */
enum class UnknownSourceApp { CHROME, FACEBOOK, FILES }

fun unknownSourcePackage(
    app: UnknownSourceApp,
    installed: Set<String>,
): String? =
    when (app) {
        UnknownSourceApp.CHROME -> "com.android.chrome".takeIf { it in installed }
        UnknownSourceApp.FACEBOOK -> FACEBOOK_PACKAGES.firstOrNull { it in installed }
        UnknownSourceApp.FILES -> FILES_PACKAGES.firstOrNull { it in installed }
    }
