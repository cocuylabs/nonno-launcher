package xyz.cocuylabs.nonno.family

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import xyz.cocuylabs.nonno.callscreening.RiskLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CrockfordTest {
    @Test
    fun roundTripKeepsAll16Bytes() {
        val bytes = ByteArray(PairingPayload.SECRET_BYTES) { index -> (index * 7).toByte() }
        assertEquals(bytes.toList(), Crockford.decode(Crockford.encode(bytes)).toList())
    }

    @Test
    fun lookalikesDecodeAsTheSameSecret() {
        val zeros = "0".repeat(26)
        assertEquals(zeros, Crockford.normalize("O".repeat(26)))
        assertEquals(Crockford.decode(zeros).toList(), Crockford.decode("O".repeat(26)).toList())
        assertEquals("11", Crockford.normalize("IL"))
        assertEquals("V", Crockford.normalize("U"))
    }
}

class PairingPayloadTest {
    @Test
    fun qrTextAndGroupedLettersParseToTheSameSecret() {
        val secret = Crockford.encode(ByteArray(PairingPayload.SECRET_BYTES) { it.toByte() })
        val grouped = Crockford.group(secret).joinToString(" ")
        assertEquals(secret, PairingPayload.parse(PairingPayload.format(secret)))
        assertEquals(secret, PairingPayload.parse(grouped))
        assertEquals(secret, PairingPayload.parse("  ${PairingPayload.format(secret).lowercase()}  "))
    }

    @Test
    fun rejectsAShortOrForeignCode() {
        assertNull(PairingPayload.parse("nonno:1:ABCD"))
        assertNull(PairingPayload.parse("nonno:2:" + "A".repeat(26)))
        assertNull(PairingPayload.parse(""))
    }

    @Test
    fun qrWriterAcceptsThePayload() {
        val secret = Crockford.encode(ByteArray(PairingPayload.SECRET_BYTES))
        val matrix =
            QRCodeWriter().encode(
                PairingPayload.format(secret),
                BarcodeFormat.QR_CODE,
                64,
                64,
                mapOf(EncodeHintType.MARGIN to 1),
            )
        assertTrue(matrix.width > 0)
    }
}

class ApprovalCodesTest {
    private val secret = Crockford.encode(ByteArray(PairingPayload.SECRET_BYTES) { 3 })

    @Test
    fun codeIsStableInsideTheWindowAndChangesAfterIt() {
        val first = ApprovalCodes.code(secret, nowMillis = 1_000L)
        assertEquals(ApprovalCodes.LENGTH, first.length)
        assertEquals(first, ApprovalCodes.code(secret, nowMillis = ApprovalCodes.WINDOW_MILLIS - 1))
        assertTrue(first != ApprovalCodes.code(secret, nowMillis = ApprovalCodes.WINDOW_MILLIS))
    }

    @Test
    fun currentAndPreviousWindowsMatch() {
        val now = ApprovalCodes.WINDOW_MILLIS * 5
        val current = ApprovalCodes.code(secret, now)
        val previous = ApprovalCodes.code(secret, now - ApprovalCodes.WINDOW_MILLIS)
        val older = ApprovalCodes.code(secret, now - (2 * ApprovalCodes.WINDOW_MILLIS))
        assertTrue(ApprovalCodes.matches(secret, current, now))
        assertTrue(ApprovalCodes.matches(secret, previous, now))
        assertFalse(ApprovalCodes.matches(secret, older, now))
        val other = Crockford.encode(ByteArray(PairingPayload.SECRET_BYTES) { 9 })
        assertFalse(ApprovalCodes.matches(other, current, now))
        assertFalse(ApprovalCodes.matches(secret, "12345", now))
        assertEquals("", ApprovalCodes.code("nope", now))
    }
}

class HelperNumbersTest {
    @Test
    fun nationalUsNumberBecomesE164() {
        assertEquals("+16502530000", HelperNumbers.toE164("6502530000"))
        assertEquals("+16502530000", HelperNumbers.toE164("+1 650-253-0000"))
        assertEquals("+16502530000", HelperNumbers.toE164("0016502530000"))
    }

    @Test
    fun rejectsNumbersThatAreNotReal() {
        assertNull(HelperNumbers.toE164(""))
        assertNull(HelperNumbers.toE164("123"))
        assertNull(HelperNumbers.toE164("not a phone"))
    }

    @Test
    fun sameDigitsAllowsAMissingCountryCode() {
        assertTrue(HelperNumbers.sameDigits("+16502530000", "6502530000"))
        assertTrue(HelperNumbers.sameDigits("16502530000", "6502530000"))
        assertFalse(HelperNumbers.sameDigits("+16502530000", "6502530001"))
        assertFalse(HelperNumbers.sameDigits("12345", "9912345"))
    }
}

class CallPolicyTest {
    @Test
    fun silenceFollowsTheHelperChoiceAndNeverAContact() {
        val listed = policy(risky = false, numbers = setOf("+16502530000"))
        assertTrue(shouldSilenceCall(listed, RiskLevel.YELLOW, "6502530000", inContacts = false))
        assertFalse(shouldSilenceCall(listed, RiskLevel.RED, "6502530000", inContacts = true))
        assertFalse(shouldSilenceCall(listed, RiskLevel.RED, "", inContacts = false))

        val off = policy(risky = false, numbers = emptySet())
        assertFalse(shouldSilenceCall(off, RiskLevel.ORANGE, "6502530000", inContacts = false))

        val on = policy(risky = true, numbers = emptySet())
        assertTrue(shouldSilenceCall(on, RiskLevel.ORANGE, "6502530000", inContacts = false))
        assertTrue(shouldSilenceCall(on, RiskLevel.RED, "6502530000", inContacts = false))
        assertFalse(shouldSilenceCall(on, RiskLevel.YELLOW, "6502530000", inContacts = false))
    }

    private fun policy(
        risky: Boolean,
        numbers: Set<String>,
    ) = object : CallPolicy {
        override fun silenceRiskyLevels(): Boolean = risky

        override fun silencedNumbers(): Set<String> = numbers
    }
}
