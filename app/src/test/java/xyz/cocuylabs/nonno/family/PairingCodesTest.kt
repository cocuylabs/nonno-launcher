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

    @Test
    fun aHelperClockAFewSecondsAheadStillMatches() {
        val now = ApprovalCodes.WINDOW_MILLIS * 6 - 10_000L
        val ahead = ApprovalCodes.code(secret, now + 15_000L)
        val twoAhead = ApprovalCodes.code(secret, now + (2 * ApprovalCodes.WINDOW_MILLIS))
        assertTrue(ApprovalCodes.matches(secret, ahead, now))
        assertFalse(ApprovalCodes.matches(secret, twoAhead, now))
    }

    @Test
    fun theNextWindowDoesNotMatchEarly() {
        val now = ApprovalCodes.WINDOW_MILLIS * 6 - (5 * 60 * 1000L)
        val next = ApprovalCodes.code(secret, ApprovalCodes.WINDOW_MILLIS * 6)
        assertFalse(ApprovalCodes.matches(secret, next, now))
        val edge = ApprovalCodes.WINDOW_MILLIS * 6 - ApprovalCodes.MAX_SKEW_MILLIS
        assertTrue(ApprovalCodes.matches(secret, next, edge))
        assertFalse(ApprovalCodes.matches(secret, next, edge - 1))
    }
}

class HelperNumbersTest {
    @Test
    fun aStoredNumberReadsInGroups() {
        assertEquals("+1 650 253 0000", HelperNumbers.display("+16502530000"))
        assertEquals("+55 11 91234 5678", HelperNumbers.display("+5511912345678"))
        assertEquals("not a number", HelperNumbers.display("not a number"))
        // A call dialed locally comes without its country code: it is read in the phone's region.
        assertEquals("+56 9 6123 4567", HelperNumbers.display("961234567", "CL"))
        assertEquals("+1 650 253 0000", HelperNumbers.display("6502530000", "US"))
        // A UK number that arrived without its «+» is not a US number: it is shown as it came.
        assertEquals("442079460958", HelperNumbers.display("442079460958", "US"))
    }

    @Test
    fun nationalUsNumberBecomesE164() {
        assertEquals("+16502530000", HelperNumbers.toE164("6502530000"))
        assertEquals("+16502530000", HelperNumbers.toE164("+1 650 253 0000"))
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
    private val now = 1_700_000_000_000L

    @Test
    fun anActiveBanQuietsEvenASavedContactTheHelperAdded() {
        val bans = listOf(ban("+16502530000"))
        assertEquals(CallQuiet.QUIET_BAN, quiet(bans = bans, level = RiskLevel.YELLOW, digits = "6502530000"))
        // Plan 001, D4: the helper saw the contact's name when adding it.
        assertEquals(
            CallQuiet.QUIET_BAN,
            quiet(bans = bans, level = RiskLevel.RED, digits = "6502530000", inContacts = true),
        )
        assertEquals(CallQuiet.RING, quiet(risky = true, level = RiskLevel.RED, inContacts = true), "risky opt-in")
        assertEquals(CallQuiet.RING, quiet(bans = bans, level = RiskLevel.RED, digits = ""))
    }

    @Test
    fun riskyOptInQuietsOnlyOrangeAndRed() {
        assertEquals(CallQuiet.RING, quiet(level = RiskLevel.ORANGE))
        assertEquals(CallQuiet.QUIET_RISKY, quiet(risky = true, level = RiskLevel.ORANGE))
        assertEquals(CallQuiet.QUIET_RISKY, quiet(risky = true, level = RiskLevel.RED))
        assertEquals(CallQuiet.RING, quiet(risky = true, level = RiskLevel.YELLOW))
    }

    @Test
    fun safeguardsRing() {
        val bans = listOf(ban("+16502530000"))
        assertEquals(CallQuiet.QUIET_BAN, quiet(bans = bans, contactsKnown = false), "the list does not need contacts")
        assertEquals(CallQuiet.RING, quiet(risky = true, level = RiskLevel.RED, contactsKnown = false))
        assertEquals(CallQuiet.RING, quiet(bans = bans, whitelist = setOf("+16502530000")))
        assertEquals(CallQuiet.RING, quiet(bans = bans, emergency = true, digits = "911"))
        assertEquals(CallQuiet.RING, quiet(risky = true, level = RiskLevel.RED, emergency = true, digits = "911"))
        val expired = listOf(ban("+16502530000", until = now - 1))
        assertEquals(CallQuiet.RING, quiet(bans = expired))
    }

    @Test
    fun durationAndLogStayLocal() {
        assertEquals(0L, BanList.untilMillis(now, BanSpan.FOREVER))
        assertEquals(now + 30 * BanList.DAY_MILLIS, BanList.untilMillis(now, BanSpan.MONTH))
        val stored = ban("+16502530000", until = now + BanList.DAY_MILLIS).copy(silencedCount = 2)
        assertEquals(stored, BanList.decode(BanList.encode(stored)))
        assertNull(BanList.decode("nope"))
        val migrated = BanList.migrate(setOf("+16502530000", "not-a-number"))
        assertEquals(listOf(NumberBan("+16502530000", 0L, 0L, 0)), migrated)

        val (next, matched) = BanList.noteCall(listOf(stored, ban("+19995550100")), "6502530000", now)
        assertEquals("+16502530000", matched?.e164)
        assertEquals(3, next.first { it.e164 == "+16502530000" }.silencedCount)
        assertEquals(0, next.first { it.e164 == "+19995550100" }.silencedCount)

        val calls = (1..BanList.LOG_CAP + 5).map { SilencedCall("+$it", it.toLong(), "RED") }
        val capped = calls.fold(emptyList<SilencedCall>()) { log, call -> BanList.prependLog(log, call) }
        assertEquals(BanList.LOG_CAP, capped.size)
    }

    @Test
    fun emergencyShortNumbersAlwaysRing() {
        assertTrue(HelperNumbers.isEmergency("911"))
        assertTrue(HelperNumbers.isEmergency("112"))
        assertTrue(HelperNumbers.isEmergency("988"))
        assertFalse(HelperNumbers.isEmergency("6502530000"))
        assertFalse(HelperNumbers.isEmergency(""))
    }

    private fun ban(
        e164: String,
        until: Long = 0L,
    ) = NumberBan(e164, bannedAtMillis = now, untilMillis = until, silencedCount = 0)

    private fun quiet(
        risky: Boolean = false,
        bans: List<NumberBan> = emptyList(),
        whitelist: Set<String> = emptySet(),
        contactsKnown: Boolean = true,
        inContacts: Boolean = false,
        emergency: Boolean = false,
        level: RiskLevel = RiskLevel.YELLOW,
        digits: String = "6502530000",
    ) = quietCall(risky, bans, whitelist, contactsKnown, inContacts, emergency, null, level, digits, now)
}
