package xyz.cocuylabs.nonno.apps

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RemoteControlAppsTest {
    @Test
    fun knownRemoteSupportAppsMatch() {
        assertTrue(RemoteControlApps.matches("com.anydesk.anydeskandroid"))
        assertTrue(RemoteControlApps.matches("com.teamviewer.quicksupport.market"))
        assertTrue(RemoteControlApps.matches("com.teamviewer.host.market"))
        assertTrue(RemoteControlApps.matches("com.splashtop.sos"))
        assertTrue(RemoteControlApps.matches("com.zoho.assist.agent"))
        assertTrue(RemoteControlApps.matches("com.sand.airsos"))
        assertTrue(RemoteControlApps.matches("com.carriez.flutter_hbb"))
    }

    @Test
    fun vendorAddOnsMatch() {
        assertTrue(RemoteControlApps.matches("com.teamviewer.quicksupport.addon.universal"))
        assertTrue(RemoteControlApps.matches("com.teamviewer.quicksupport.addon.samsung"))
    }

    @Test
    fun controllerOnlyAppsDoNotMatch() {
        assertFalse(RemoteControlApps.matches("com.google.chromeremotedesktop"))
        assertFalse(RemoteControlApps.matches("com.teamviewer.teamviewer.market.mobile"))
        assertFalse(RemoteControlApps.matches("com.zoho.assist"))
    }

    @Test
    fun lookalikesAndOrdinaryAppsDoNotMatch() {
        assertFalse(RemoteControlApps.matches("com.anydesk.anydeskandroidx"))
        assertFalse(RemoteControlApps.matches("com.splashtop.sosfake"))
        assertFalse(RemoteControlApps.matches("com.whatsapp"))
        assertFalse(RemoteControlApps.matches(""))
    }
}
