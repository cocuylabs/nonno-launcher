package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeRegionTest {
    @Test
    fun simWinsOverNetwork() {
        assertEquals("BR", HomeRegion.pickRegion("br", "us"))
    }

    @Test
    fun networkIsUsedWhenTheSimSaysNothing() {
        assertEquals("CL", HomeRegion.pickRegion("", "cl"))
        assertEquals("CL", HomeRegion.pickRegion(null, " CL "))
    }

    @Test
    fun unknownOrEmptyRegionsGiveNull() {
        assertNull(HomeRegion.pickRegion(null, null))
        assertNull(HomeRegion.pickRegion("", ""))
        assertNull(HomeRegion.pickRegion("zz", "xx"))
    }

    @Test
    fun callingCodeFollowsTheRegion() {
        assertEquals("1", HomeRegion.callingCode("US"))
        assertEquals("55", HomeRegion.callingCode("BR"))
        assertNull(HomeRegion.callingCode(null))
        assertNull(HomeRegion.callingCode("ZZ"))
    }

    @Test
    fun aNationalNumberUsesThePhoneCountry() {
        assertEquals("+5511912345678", HelperNumbers.toE164("11 91234-5678", "BR"))
        assertNull(HelperNumbers.toE164("11 91234-5678", "US"))
    }

    @Test
    fun localEmergencyNumbersRingInTheirCountry() {
        kotlin.test.assertTrue(HelperNumbers.isEmergency("190", "BR"))
    }
}
