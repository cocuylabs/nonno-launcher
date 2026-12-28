package xyz.cocuylabs.nonno.phone

import android.telecom.DisconnectCause
import kotlin.test.Test
import kotlin.test.assertEquals

class CallEndsTest {
    @Test
    fun aCallThatWentOutAndWasTalkedEndsNormally() {
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.REMOTE, outgoing = true, connected = true))
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.ERROR, outgoing = true, connected = true))
    }

    @Test
    fun anIncomingCallAlwaysEndsNormally() {
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.MISSED, outgoing = false, connected = false))
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.ERROR, outgoing = false, connected = false))
    }

    @Test
    fun stoppingYourOwnCallWhileItDialsIsNormal() {
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.LOCAL, outgoing = true, connected = false))
        assertEquals(CallEnd.NORMAL, CallEnds.of(DisconnectCause.CANCELED, outgoing = true, connected = false))
    }

    @Test
    fun nobodyAnsweringOrABusyLineIsNotAnswered() {
        assertEquals(CallEnd.NOT_ANSWERED, CallEnds.of(DisconnectCause.REMOTE, outgoing = true, connected = false))
        assertEquals(CallEnd.NOT_ANSWERED, CallEnds.of(DisconnectCause.BUSY, outgoing = true, connected = false))
        assertEquals(CallEnd.NOT_ANSWERED, CallEnds.of(DisconnectCause.REJECTED, outgoing = true, connected = false))
    }

    @Test
    fun aNetworkErrorIsACallThatNeverWentOut() {
        // Seen on a real Xiaomi with no prepaid balance: ERROR, telephony cause 36.
        assertEquals(CallEnd.FAILED, CallEnds.of(DisconnectCause.ERROR, outgoing = true, connected = false))
        assertEquals(CallEnd.FAILED, CallEnds.of(DisconnectCause.RESTRICTED, outgoing = true, connected = false))
        assertEquals(CallEnd.FAILED, CallEnds.of(DisconnectCause.UNKNOWN, outgoing = true, connected = false))
    }
}
