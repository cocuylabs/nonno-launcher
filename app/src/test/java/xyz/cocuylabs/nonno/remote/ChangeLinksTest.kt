package xyz.cocuylabs.nonno.remote

import xyz.cocuylabs.nonno.family.PairingPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChangeLinksTest {
    private val secret = PairingPayload.newSecret()
    private val now = 1_800_000_000_000L

    private fun request(
        kind: ChangeKind = ChangeKind.ACCEPT_NUMBER,
        value: String = "+16505550101",
        name: String = "",
        at: Long = now,
    ) = assertNotNull(ChangeLinks.parse(ChangeLinks.link(secret, kind, value, name, at)))

    @Test
    fun aSignedLinkIsAcceptedOnce() {
        val change = request()
        assertTrue(ChangeLinks.accepts(secret, change, now + 1000, lastCounter = 0))
        assertFalse(ChangeLinks.accepts(secret, change, now + 1000, lastCounter = change.counter), "used")
        assertFalse(ChangeLinks.accepts(secret, request(at = now - 10), now, lastCounter = now - 5), "older")
    }

    @Test
    fun anotherSecretOrATamperedLinkIsRefused() {
        val change = request()
        assertFalse(ChangeLinks.accepts(PairingPayload.newSecret(), change, now, 0))
        assertFalse(ChangeLinks.accepts(secret, change.copy(value = "+16505550199"), now, 0))
        assertFalse(ChangeLinks.accepts(secret, change.copy(kind = ChangeKind.REJECT_NUMBER), now, 0))
        assertFalse(ChangeLinks.accepts(secret, change.copy(untilMillis = change.untilMillis + 1), now, 0))
        assertFalse(ChangeLinks.accepts(secret, change.copy(signature = "00"), now, 0))
    }

    @Test
    fun anExpiredOrFutureLinkIsRefused() {
        val change = request()
        assertFalse(ChangeLinks.accepts(secret, change, change.untilMillis, 0))
        val future = request(at = now + ChangeLinks.SKEW_MILLIS + 60_000)
        assertFalse(ChangeLinks.accepts(secret, future, now, 0))
    }

    @Test
    fun aFavoriteCarriesItsNameEvenWithSymbols() {
        val change = request(ChangeKind.ADD_FAVORITE, name = "Ana María & Co: 100%")
        assertEquals("Ana María & Co: 100%", change.name)
        assertTrue(ChangeLinks.accepts(secret, change, now, 0))
    }

    @Test
    fun brokenDataIsRefusedAtTheDoor() {
        assertNull(ChangeLinks.parse("nonno://change?k=nuke&v=%2B1650&n=&c=1&until=2&sig=ab"))
        assertNull(ChangeLinks.parse("nonno://change?k=accept&v=hello&n=&c=1&until=2&sig=ab"))
        assertNull(ChangeLinks.parse("nonno://delivery?hours=1"))
        assertNull(ChangeLinks.parse("garbage"))
        assertEquals(
            "",
            ChangeLinks.link(secret, ChangeKind.ADD_FAVORITE, "+16505550101", "", now),
            "a favorite needs a name",
        )
        assertEquals(
            "",
            ChangeLinks.link(secret, ChangeKind.ALLOW_APP, "+16505550101", "", now),
            "an app needs a package",
        )
        assertNotNull(ChangeLinks.parse(ChangeLinks.link(secret, ChangeKind.ALLOW_APP, "com.example.app", "", now)))
    }
}
