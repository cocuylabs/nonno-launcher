package xyz.cocuylabs.nonno.phone

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DialPolicyTest {
    private val helper = "+16502530000"
    private val favorites = listOf("+16505550101")

    private fun can(
        digits: String,
        phoneOnHome: Boolean = true,
        emergency: Boolean = false,
    ) = DialPolicy.canCall(digits, phoneOnHome, emergency, helper, favorites)

    @Test
    fun anEmergencyAlwaysGoes() {
        assertTrue(can("911", phoneOnHome = false, emergency = true), "Phone hidden")
        assertTrue(can("911", emergency = true))
    }

    @Test
    fun withPhoneHiddenOnlyTheHelperAndFavoritesGo() {
        assertTrue(can("6502530000", phoneOnHome = false), "the paired helper, without the country code")
        assertTrue(can("+16505550101", phoneOnHome = false), "a favorite")
        assertFalse(can("+16505559999", phoneOnHome = false), "anyone else")
        assertTrue(can("+16505559999"), "anyone, with Phone on the home screen")
    }

    @Test
    fun nothingTypedCallsNobody() {
        assertFalse(can(""))
        assertFalse(can("*#"))
        assertFalse(DialPolicy.canCall("+", true, false, null, emptyList()))
    }

    @Test
    fun theKeypadKeepsOnlyWhatACallUses() {
        assertEquals("+", DialPolicy.typed("", '+'))
        assertEquals("1", DialPolicy.typed("1", '+'), "a plus only first")
        assertEquals("12*#", "12*#".fold("") { s, c -> DialPolicy.typed(s, c) })
        assertEquals("", DialPolicy.typed("", 'a'))
        val full = "1".repeat(DialPolicy.MAX_TYPED)
        assertEquals(full, DialPolicy.typed(full, '2'))
        assertEquals("+16505550101", DialPolicy.fromLink("+1 (650) 555-0101"))
        assertEquals("911", DialPolicy.fromLink("911;phone-context=x"), "letters and separators are dropped")
    }

    @Test
    fun theNumberIsGroupedAsItIsTyped() {
        assertEquals("(650) 555-0101", DialPolicy.grouped("6505550101", "US"))
        assertEquals("+1 650-555-0101", DialPolicy.grouped("+16505550101", "US"))
        assertEquals("911", DialPolicy.grouped("911", "US"))
        assertEquals("", DialPolicy.grouped("", "US"))
    }

    @Test
    fun theCallClockReadsLikeAWatch() {
        assertEquals("0:00", CallClock.format(0))
        assertEquals("3:05", CallClock.format(185))
        assertEquals("1:02:09", CallClock.format(3729))
        assertEquals("0:00", CallClock.format(-5))
    }
}
