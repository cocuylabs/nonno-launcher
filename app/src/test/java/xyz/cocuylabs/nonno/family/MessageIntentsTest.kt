package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals

class MessageIntentsTest {
    @Test
    fun smsKeepsThePlusForAUsHelper() {
        assertEquals("+12025550143", MessageIntents.smsAddress("+12025550143"))
    }

    @Test
    fun smsKeepsThePlusForAChileanHelper() {
        assertEquals("+56912345678", MessageIntents.smsAddress("+56912345678"))
    }

    @Test
    fun smsDropsSpacesAndDashesButNotTheCountry() {
        assertEquals("+56912345678", MessageIntents.smsAddress("+56 9 1234-5678"))
    }

    @Test
    fun whatsAppUsesBareDigitsForBothCountries() {
        assertEquals("12025550143", MessageIntents.whatsAppDigits("+12025550143"))
        assertEquals("56912345678", MessageIntents.whatsAppDigits("+56912345678"))
    }

    @Test
    fun storedNumbersComeOutAsE164WithTheCountry() {
        val chile = HelperNumbers.toE164("+56 9 6123 4567", "US")
        assertEquals("+56961234567", chile)
        assertEquals("+56961234567", chile?.let(MessageIntents::smsAddress))
        val us = HelperNumbers.toE164("(202) 555-0143", "US")
        assertEquals("+12025550143", us?.let(MessageIntents::smsAddress))
    }

    @Test
    fun theDialerGetsTheCountryCodeToo() {
        assertEquals("+56961234567", MessageIntents.telAddress("+56 9 6123 4567"))
        assertEquals("+12025550143", MessageIntents.telAddress("+12025550143"))
    }
}
