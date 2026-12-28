package xyz.cocuylabs.nonno.phone

import android.telecom.DisconnectCause

/** How a call ended, for what the call screen says next (plan 003, after the Xiaomi test). */
internal enum class CallEnd {
    /** Talked and hung up, or the person stopped it: the screen closes by itself. */
    NORMAL,

    /** A call the person made rang and nobody answered, or the line was busy: «No contestaron». */
    NOT_ANSWERED,

    /** A call the person made never went out (no signal, no balance, a network error): «La llamada no salió». */
    FAILED,
}

internal object CallEnds {
    /**
     * Only a call the person made that never connected can be «no contestaron» or «no salió». An incoming call,
     * or one that was talked, always ends normally; so does one the person stopped while it was still dialing.
     */
    fun of(
        code: Int,
        outgoing: Boolean,
        connected: Boolean,
    ): CallEnd =
        when {
            !outgoing || connected -> {
                CallEnd.NORMAL
            }

            code == DisconnectCause.LOCAL || code == DisconnectCause.CANCELED -> {
                CallEnd.NORMAL
            }

            code == DisconnectCause.REMOTE || code == DisconnectCause.BUSY || code == DisconnectCause.REJECTED -> {
                CallEnd.NOT_ANSWERED
            }

            else -> {
                CallEnd.FAILED
            }
        }
}
