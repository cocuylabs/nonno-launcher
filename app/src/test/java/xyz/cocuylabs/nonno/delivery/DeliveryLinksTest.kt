package xyz.cocuylabs.nonno.delivery

import xyz.cocuylabs.nonno.family.PairingPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeliveryLinksTest {
    private val secret = PairingPayload.newSecret()
    private val now = 1_700_000_000_000L

    @Test
    fun aSignedLinkOpensTheWindowItClaims() {
        val until = DeliveryLinks.untilFor(2, now)
        val link = DeliveryLinks.link(secret, 2, until)
        val request = assertNotNull(DeliveryLinks.parse(link))
        assertEquals(2, request.hours)
        assertTrue(DeliveryLinks.accepts(secret, request, now))
    }

    @Test
    fun aBadSignatureAnExpiredTimeOrALongerWindowIsRejected() {
        val until = DeliveryLinks.untilFor(1, now)
        val request = assertNotNull(DeliveryLinks.parse(DeliveryLinks.link(secret, 1, until)))
        assertFalse(DeliveryLinks.accepts(PairingPayload.newSecret(), request, now))
        assertFalse(DeliveryLinks.accepts(secret, request, until))
        val stretched = request.copy(untilMillis = until + 60 * 60 * 1000L)
        assertFalse(DeliveryLinks.accepts(secret, stretched, now))
        val flipped = request.signature.replaceRange(0, 1, if (request.signature[0] == 'a') "b" else "a")
        assertFalse(DeliveryLinks.accepts(secret, request.copy(signature = flipped), now))
    }

    @Test
    fun fiveMinutesOfClockSkewIsAcceptedAndMoreIsNot() {
        val until = DeliveryLinks.untilFor(1, now) + 4 * 60 * 1000L
        val request = assertNotNull(DeliveryLinks.parse(DeliveryLinks.link(secret, 1, until)))
        assertTrue(DeliveryLinks.accepts(secret, request, now))
        val late = request.copy(untilMillis = DeliveryLinks.untilFor(1, now) + 6 * 60 * 1000L)
        assertFalse(DeliveryLinks.accepts(secret, late, now))
    }

    @Test
    fun onlyTheThreeDurationsParse() {
        assertNull(DeliveryLinks.parse("nonno://delivery?hours=3&until=10&sig=ab"))
        assertNull(DeliveryLinks.parse("https://example.com/delivery?hours=1&until=10&sig=ab"))
        assertNull(DeliveryLinks.parse("nonno://delivery"))
        assertEquals("", DeliveryLinks.link("not-a-secret", 1, now))
    }
}
