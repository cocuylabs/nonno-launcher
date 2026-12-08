package xyz.cocuylabs.nonno.family

import android.content.pm.ApplicationInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpecialAccessTest {
    private val system = ApplicationInfo.FLAG_SYSTEM
    private val updatedSystem = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP

    @Test
    fun appsThatShipWithThePhoneAreNotThirdParty() {
        assertFalse(SpecialAccess.isThirdParty(system))
        assertFalse(SpecialAccess.isThirdParty(updatedSystem))
        assertFalse(SpecialAccess.isThirdParty(ApplicationInfo.FLAG_UPDATED_SYSTEM_APP))
    }

    @Test
    fun installedAppsAndUnseenAppsAreThirdParty() {
        assertTrue(SpecialAccess.isThirdParty(0))
        assertTrue(SpecialAccess.isThirdParty(null))
    }

    @Test
    fun talkBackIsNotFlaggedButARemoteAppIs() {
        val grants =
            listOf(
                AccessGrant("com.google.android.marvin.talkback", "TalkBack", AccessKind.SCREEN, updatedSystem),
                AccessGrant("com.anydesk.anydeskandroid", "AnyDesk", AccessKind.SCREEN, 0),
            )
        val flagged = SpecialAccess.flag(grants, "xyz.cocuylabs.nonno")
        assertEquals(listOf("com.anydesk.anydeskandroid"), flagged.map { it.packageName })
    }

    @Test
    fun oneAppWithSeveralGrantsIsListedOnce() {
        val grants =
            listOf(
                AccessGrant("com.example.cleaner", "", AccessKind.NOTIFICATIONS, 0),
                AccessGrant("com.example.cleaner", "Cleaner", AccessKind.SCREEN, 0),
            )
        val flagged = SpecialAccess.flag(grants, "xyz.cocuylabs.nonno")
        assertEquals(1, flagged.size)
        assertEquals("Cleaner", flagged[0].label)
        assertEquals(setOf(AccessKind.SCREEN, AccessKind.NOTIFICATIONS), flagged[0].kinds)
    }

    @Test
    fun nonnoItselfAndBlankNamesAreIgnored() {
        val grants =
            listOf(
                AccessGrant("xyz.cocuylabs.nonno", "Nonno", AccessKind.NOTIFICATIONS, 0),
                AccessGrant("", "", AccessKind.ADMIN, null),
            )
        assertTrue(SpecialAccess.flag(grants, "xyz.cocuylabs.nonno").isEmpty())
    }

    @Test
    fun anAppWithNoLabelShowsItsPackageName() {
        val flagged =
            SpecialAccess.flag(listOf(AccessGrant("com.example.hidden", "", AccessKind.ADMIN, null)), "self")
        assertEquals("com.example.hidden", flagged.single().label)
    }

    @Test
    fun trustedAppsAreLeftOut() {
        val apps =
            listOf(
                AccessApp("a", "A", setOf(AccessKind.SCREEN)),
                AccessApp("b", "B", setOf(AccessKind.SCREEN)),
            )
        assertEquals(listOf("b"), SpecialAccess.untrusted(apps, setOf("a")).map { it.packageName })
    }

    @Test
    fun theNoticeShowsEachAppOnceAndAgainAfterItLostAccess() {
        val first = SpecialAccess.review(untrusted = setOf("a"), noticed = emptySet())
        assertEquals(setOf("a"), first.toShow)
        val dismissed = first.stillNoticed + first.toShow
        val again = SpecialAccess.review(untrusted = setOf("a"), noticed = dismissed)
        assertTrue(again.toShow.isEmpty())
        val gone = SpecialAccess.review(untrusted = emptySet(), noticed = again.stillNoticed)
        assertTrue(gone.stillNoticed.isEmpty())
        val back = SpecialAccess.review(untrusted = setOf("a"), noticed = gone.stillNoticed)
        assertEquals(setOf("a"), back.toShow)
    }

    @Test
    fun aNoticeThatWasNeverClosedComesBack() {
        val first = SpecialAccess.review(untrusted = setOf("a"), noticed = emptySet())
        val next = SpecialAccess.review(untrusted = setOf("a"), noticed = first.stillNoticed)
        assertEquals(setOf("a"), next.toShow)
    }
}
