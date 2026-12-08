package xyz.cocuylabs.nonno.apps

/**
 * Apps that let another person see or control this phone. Tech-support scammers call
 * and talk the person into installing one.
 *
 * Every id was checked on Google Play on 2026-12-08. Controller-only apps (Chrome Remote
 * Desktop, TeamViewer Remote Control, the Zoho Assist technician app) are left out: they
 * cannot share this phone, so the warning would not be true. RustDesk is not on Play.
 */
internal object RemoteControlApps {
    val PACKAGES =
        setOf(
            "com.anydesk.anydeskandroid",
            "com.teamviewer.quicksupport.market",
            "com.teamviewer.host.market",
            "com.sand.airdroid",
            "com.sand.airsos",
            "com.sand.airdroidbiz",
            "com.splashtop.sos",
            "com.zoho.assist.agent",
        )

    /** Add-ons live under the same vendor id, e.g. `com.teamviewer.quicksupport.addon.universal`. */
    private val FAMILIES = setOf("com.teamviewer.quicksupport")

    fun matches(packageName: String): Boolean {
        val name = packageName.trim()
        if (name.isEmpty()) return false
        if (name in PACKAGES) return true
        return (PACKAGES + FAMILIES).any { name.startsWith("$it.") }
    }
}
