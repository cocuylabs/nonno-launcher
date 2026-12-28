package xyz.cocuylabs.nonno.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppCopiesTest {
    @Test
    fun theNamedCopiesMatch() {
        assertTrue(WhatsAppCopies.matches("com.gbwhatsapp", "GBWhatsApp"))
        assertTrue(WhatsAppCopies.matches("com.fmwhatsapp", "FM WhatsApp"))
        assertTrue(WhatsAppCopies.matches("com.whatsapp.plus", "WhatsApp Plus"))
        assertTrue(WhatsAppCopies.matches("com.example.wa", "WhatsApp+"))
        assertTrue(WhatsAppCopies.matches("com.yowhatsapp", "YOWhatsApp"))
        assertTrue(WhatsAppCopies.matches("com.example.aero", "WhatsApp Aero"))
    }

    @Test
    fun aFakeAppCalledWhatsAppMatches() {
        assertTrue(WhatsAppCopies.matches("com.example.messenger", "WhatsApp"))
        assertTrue(WhatsAppCopies.matches("com.example.business", "WhatsApp Business"))
    }

    @Test
    fun whatsAppsOwnAppsNeverMatch() {
        assertFalse(WhatsAppCopies.matches("com.whatsapp", "WhatsApp"))
        assertFalse(WhatsAppCopies.matches("com.whatsapp.w4b", "WhatsApp Business"))
        assertFalse(WhatsAppCopies.matches(" com.whatsapp ", "WhatsApp"))
    }

    @Test
    fun appsThatOnlyMentionWhatsAppDoNotMatch() {
        assertFalse(WhatsAppCopies.matches("com.example.saver", "Status Saver for WhatsApp"))
        assertFalse(WhatsAppCopies.matches("com.example.stickers", "Stickers para WhatsApp"))
        assertFalse(WhatsAppCopies.matches("com.example.dual", "Dual WhatsApp Cloner"))
        assertFalse(WhatsAppCopies.matches("com.example.web", "WhatsWeb Scanner"))
    }

    @Test
    fun noNameOrNoPackageDoesNotMatch() {
        assertFalse(WhatsAppCopies.matches("com.gbwhatsapp", null))
        assertFalse(WhatsAppCopies.matches("", "GBWhatsApp"))
        assertFalse(WhatsAppCopies.matches("com.example.mail", "Gmail"))
    }

    @Test
    fun theRemoteControlNoteComesFirst() {
        assertEquals(AppWarning.REMOTE_CONTROL, AppWarning.of("com.anydesk.anydeskandroid", "WhatsApp"))
        assertEquals(AppWarning.WHATSAPP_COPY, AppWarning.of("com.gbwhatsapp", "GBWhatsApp"))
        assertNull(AppWarning.of("com.whatsapp", "WhatsApp"))
    }
}
