package xyz.cocuylabs.nonno.family

import xyz.cocuylabs.nonno.callscreening.RiskLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Plan 001: the helper silences or rejects a number by hand; emergencies and the helper always ring. */
class RejectNumbersTest {
    private val now = 1_800_000_000_000L
    private val helper = "+16505550123"

    private fun ban(
        e164: String = "+16502530000",
        action: BanAction = BanAction.REJECT,
        until: Long = 0L,
    ) = NumberBan(e164, now, until, 0, action)

    private fun quiet(
        bans: List<NumberBan>,
        digits: String = "6502530000",
        emergency: Boolean = false,
        whitelist: Set<String> = emptySet(),
        risky: Boolean = false,
        level: RiskLevel = RiskLevel.YELLOW,
        inContacts: Boolean = false,
    ) = quietCall(risky, bans, whitelist, true, inContacts, emergency, helper, level, digits, now)

    @Test
    fun aRejectedNumberIsRejectedAndASilencedOneSilenced() {
        assertEquals(CallQuiet.REJECT_BAN, quiet(listOf(ban())))
        assertEquals(CallQuiet.QUIET_BAN, quiet(listOf(ban(action = BanAction.SILENCE))))
        assertEquals(CallQuiet.REJECT_BAN, quiet(listOf(ban()), inContacts = true), "a contact the helper added")
    }

    @Test
    fun emergencyHelperAndAlwaysRingNeverStop() {
        assertEquals(CallQuiet.RING, quiet(listOf(ban("+1911")), digits = "911", emergency = true))
        assertEquals(CallQuiet.RING, quiet(listOf(ban(helper)), digits = "6505550123"), "the paired helper")
        assertEquals(CallQuiet.RING, quiet(listOf(ban()), whitelist = setOf("+16502530000")))
        assertEquals(CallQuiet.RING, quiet(listOf(ban(until = now - 1))), "expired")
        assertEquals(CallQuiet.RING, quiet(listOf(ban()), digits = ""), "hidden number")
    }

    @Test
    fun anotherNumberOfTheSameLengthIsNotOnTheList() {
        assertFalse(HelperNumbers.sameDigits("+16502530000", "+16502539999"))
        assertTrue(HelperNumbers.sameDigits("+16502530000", "+16502530000"))
        assertTrue(HelperNumbers.sameDigits("+16502530000", "6502530000"), "with and without the country code")
        assertEquals(CallQuiet.RING, quiet(listOf(ban()), digits = "16502539999"), "a different number in full format")
        assertEquals(CallQuiet.REJECT_BAN, quiet(listOf(ban()), digits = "16502530000"))
    }

    @Test
    fun theRiskyOptInOnlySilencesNeverRejects() {
        assertEquals(CallQuiet.QUIET_RISKY, quiet(emptyList(), risky = true, level = RiskLevel.RED))
        val answer = screeningAnswer(CallQuiet.QUIET_RISKY)
        assertFalse(answer.reject)
        assertFalse(answer.disallow)
        assertTrue(answer.silence)
    }

    @Test
    fun onlyARejectOnTheListStopsTheCall() {
        assertEquals(ScreeningAnswer(false, false, false, false), screeningAnswer(CallQuiet.RING))
        assertEquals(ScreeningAnswer(false, false, true, false), screeningAnswer(CallQuiet.QUIET_BAN))
        val reject = screeningAnswer(CallQuiet.REJECT_BAN)
        assertTrue(reject.disallow && reject.reject)
        assertTrue(reject.skipNotification)
    }

    @Test
    fun oldAndNewRecordsReadBack() {
        assertEquals(
            NumberBan("+16502530000", 5L, 0L, 2),
            BanList.decode("+16502530000\t5\t0\t2"),
            "a 0.3.0 record is a silence",
        )
        val withNote = NumberBan("+16502530000", 5L, 9L, 3, BanAction.REJECT, "says\tit is\nthe bank \\ every day", 7L)
        val read = BanList.decode(BanList.encode(withNote))
        assertEquals(BanList.cleanNote(withNote.note), read?.note)
        assertEquals(BanAction.REJECT, read?.action)
        assertEquals(7L, read?.lastCallMillis)
    }

    @Test
    fun aCorruptRecordIsDropped() {
        assertNull(BanList.decode("+16502530000\t5\t0\t2\tBLOCK\t0\t"), "unknown action")
        assertNull(BanList.decode("+16502530000\t5\t0\t2\tREJECT\t-1\tx"), "negative last call")
        assertNull(BanList.decode("+16502530000\t5\t0"), "too few fields")
    }

    @Test
    fun theNoteIsOneLineAndShort() {
        assertEquals("a b c", BanList.cleanNote(" a\tb\n c "))
        assertEquals(BanList.NOTE_MAX, BanList.cleanNote("x".repeat(200)).length)
    }

    @Test
    fun aCallUpdatesTheCountAndTheLastCall() {
        val (next, matched) = BanList.noteCall(listOf(ban()), "6502530000", now + 10)
        assertEquals(1, matched?.silencedCount)
        assertEquals(now + 10, next.single().lastCallMillis)
    }

    @Test
    fun theLogKeepsWhatWasDone() {
        val call = SilencedCall("+16502530000", now, "RED", BanAction.REJECT)
        assertEquals(call, BanList.decodeLog(BanList.encodeLog(call)))
        assertEquals(BanAction.SILENCE, BanList.decodeLog("+16502530000\t5\tRED")?.action, "an old log line")
    }
}
