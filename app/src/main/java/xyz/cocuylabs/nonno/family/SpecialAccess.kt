package xyz.cocuylabs.nonno.family

import android.content.pm.ApplicationInfo

/** What an app was allowed to do that lets it read codes or act for the person. */
internal enum class AccessKind { SCREEN, NOTIFICATIONS, ADMIN }

/** One grant found on the phone. [appFlags] is null when Nonno cannot see the app. */
internal data class AccessGrant(
    val packageName: String,
    val label: String,
    val kind: AccessKind,
    val appFlags: Int?,
)

internal data class AccessApp(
    val packageName: String,
    val label: String,
    val kinds: Set<AccessKind>,
)

internal object SpecialAccess {
    private const val SYSTEM_FLAGS = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP

    /**
     * TalkBack and vendor tools ship with the phone, so they are not flagged.
     * An app Nonno cannot see is flagged: when in doubt, the person's safety wins (CRITICAL 1).
     */
    fun isThirdParty(appFlags: Int?): Boolean = appFlags == null || appFlags and SYSTEM_FLAGS == 0

    fun flag(
        grants: List<AccessGrant>,
        selfPackage: String,
    ): List<AccessApp> =
        grants
            .filter { it.packageName.isNotBlank() && it.packageName != selfPackage && isThirdParty(it.appFlags) }
            .groupBy { it.packageName }
            .map { (packageName, found) ->
                AccessApp(
                    packageName = packageName,
                    label =
                        found.firstNotNullOfOrNull { grant -> grant.label.takeIf { it.isNotBlank() } } ?: packageName,
                    kinds = found.map { it.kind }.toSortedSet(),
                )
            }.sortedBy { it.label.lowercase() }

    fun untrusted(
        apps: List<AccessApp>,
        trusted: Set<String>,
    ): List<AccessApp> = apps.filterNot { it.packageName in trusted }

    /**
     * Which untrusted apps the person has not been told about yet. An app that lost its access is
     * forgotten, so turning it on again shows the notice again. Apps are added to the noticed set
     * only once the person closes the notice, so a notice cut short comes back.
     */
    fun review(
        untrusted: Set<String>,
        noticed: Set<String>,
    ): AccessReview = AccessReview(toShow = untrusted - noticed, stillNoticed = noticed intersect untrusted)
}

internal data class AccessReview(
    val toShow: Set<String>,
    val stillNoticed: Set<String>,
)
