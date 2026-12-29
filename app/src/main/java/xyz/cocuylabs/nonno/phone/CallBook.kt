package xyz.cocuylabs.nonno.phone

import android.content.Context
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/** What the call screen draws for one call (plan 003). */
internal data class CallView(
    val phase: CallPhase,
    val number: String?,
    val hidden: Boolean,
    val connectedAtMillis: Long,
    val incoming: Boolean,
    /** How it ended, once it has; a call the person made that never went out stays on screen (see [CallEnd]). */
    val end: CallEnd = CallEnd.NORMAL,
    val endedAtMillis: Long = 0L,
)

internal enum class CallPhase { RINGING, DIALING, ACTIVE, HOLDING, ENDED }

internal data class CallAudio(
    val speaker: Boolean = false,
    val muted: Boolean = false,
)

/**
 * The calls Telecom gave Nonno's [NonnoInCallService], in one place for the call screen and the notification.
 * Every action runs inside runCatching: a failed answer or hang-up leaves the call as Android has it, never lost
 * (rule 3). Android keeps ringing until the person answers or the caller gives up.
 */
internal object CallBook {
    private val calls = mutableListOf<Call>()

    // A call that ever rang is incoming. Android 10 and later also say the direction; Android 9 does not. Seeing
    // it only when Telecom handed the call over was not enough: on a Xiaomi a declined call read as one the person
    // made, and the screen said «No contestaron» (2026-12-29).
    private val rang = mutableSetOf<Call>()
    private val _current = MutableStateFlow<CallView?>(null)
    private val _audio = MutableStateFlow(CallAudio())
    private val _screenShown = MutableStateFlow(false)

    // Weak: Telecom owns the service's life; Nonno only borrows it for the speaker and the microphone.
    private var service: WeakReference<InCallService>? = null

    /** The call to show: a ringing one first, then the one in progress. Null when there is none. */
    val current: StateFlow<CallView?> = _current.asStateFlow()
    val audio: StateFlow<CallAudio> = _audio.asStateFlow()

    /** Nonno's call screen is in front: the ringing notification then stays quiet instead of covering it. */
    val screenShown: StateFlow<Boolean> = _screenShown.asStateFlow()

    fun screenShown(shown: Boolean) {
        _screenShown.value = shown
    }

    private val callback =
        object : Call.Callback() {
            override fun onStateChanged(
                call: Call,
                state: Int,
            ) = refresh()

            override fun onDetailsChanged(
                call: Call,
                details: Call.Details,
            ) = refresh()
        }

    fun attach(inCall: InCallService) {
        service = WeakReference(inCall)
    }

    fun detach(inCall: InCallService) {
        if (service?.get() === inCall) service = null
    }

    fun add(call: Call) {
        if (call in calls) return
        calls += call
        noteRinging(call)
        call.registerCallback(callback)
        refresh()
    }

    fun remove(call: Call) {
        val last = runCatching { view(call) }.getOrNull()
        call.unregisterCallback(callback)
        calls -= call
        rang -= call
        refresh()
        // Android forgets a call once it ends; the screen keeps the last one so it can say how it ended.
        if (_current.value == null && last != null) {
            _current.value = last.copy(phase = CallPhase.ENDED, endedAtMillis = System.currentTimeMillis())
        }
    }

    /** The call screen closed: nothing to show until the next call. */
    fun forgetEnded() {
        if (_current.value?.phase == CallPhase.ENDED) _current.value = null
    }

    /** «Volver a llamar» after a call that did not go out. False when Android refused it. */
    fun redial(context: Context): Boolean {
        val number = _current.value?.number ?: return false
        return DialerRole.place(context, number)
    }

    fun audioChanged(
        speaker: Boolean,
        muted: Boolean,
    ) {
        _audio.value = CallAudio(speaker, muted)
    }

    fun answer() = act("answer") { ringing()?.answer(VideoProfile.STATE_AUDIO_ONLY) }

    fun decline() = act("decline") { ringing()?.reject(false, null) }

    fun hangUp() = act("hang up") { shown()?.disconnect() }

    fun setMuted(muted: Boolean) = act("mute") { service?.get()?.setMuted(muted) }

    fun setSpeaker(on: Boolean) =
        act("speaker") {
            @Suppress("DEPRECATION") // requestCallEndpointChange needs the endpoint list, from Android 14 only.
            service?.get()?.setAudioRoute(
                if (on) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_WIRED_OR_EARPIECE,
            )
        }

    fun tone(key: Char) =
        act("tone") {
            val call = shown() ?: return@act
            call.playDtmfTone(key)
            call.stopDtmfTone()
        }

    private fun act(
        name: String,
        block: () -> Unit,
    ) {
        val done = runCatching(block)
        if (done.isFailure) Log.i(TAG, "$name failed: ${done.exceptionOrNull()?.javaClass?.simpleName}")
    }

    private fun ringing(): Call? = calls.firstOrNull { phaseOf(it) == CallPhase.RINGING }

    private fun shown(): Call? = ringing() ?: calls.lastOrNull { phaseOf(it) != CallPhase.ENDED } ?: calls.lastOrNull()

    private fun refresh() {
        calls.forEach(::noteRinging)
        _current.value = shown()?.let { view(it) }
    }

    private fun noteRinging(call: Call) {
        if (phaseOf(call) == CallPhase.RINGING) rang += call
    }

    private fun isIncoming(call: Call): Boolean {
        if (call in rang) return true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return runCatching { call.details.callDirection == Call.Details.DIRECTION_INCOMING }.getOrDefault(false)
    }

    private fun view(call: Call): CallView {
        val details = call.details
        val hidden =
            details.handlePresentation != TelecomManager.PRESENTATION_ALLOWED ||
                details.handle?.schemeSpecificPart.isNullOrBlank()
        val phase = phaseOf(call)
        return CallView(
            phase = phase,
            number = if (hidden) null else details.handle?.schemeSpecificPart,
            hidden = hidden,
            connectedAtMillis = details.connectTimeMillis,
            incoming = isIncoming(call),
            end =
                if (phase == CallPhase.ENDED) {
                    CallEnds.of(
                        details.disconnectCause?.code ?: DisconnectCause.UNKNOWN,
                        outgoing = !isIncoming(call),
                        connected = details.connectTimeMillis > 0L,
                    )
                } else {
                    CallEnd.NORMAL
                },
        )
    }

    /** A state Nonno does not know shows as a call in progress, with Colgar: never «Contestar» by mistake. */
    fun phaseOf(call: Call): CallPhase =
        when (stateOf(call)) {
            Call.STATE_RINGING -> CallPhase.RINGING
            Call.STATE_ACTIVE -> CallPhase.ACTIVE
            Call.STATE_HOLDING -> CallPhase.HOLDING
            Call.STATE_DISCONNECTED, Call.STATE_DISCONNECTING -> CallPhase.ENDED
            else -> CallPhase.DIALING
        }

    private fun stateOf(call: Call): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION") // Call.Details.state exists from Android 12 only.
            call.state
        }

    private const val TAG = "NonnoCalls"
}
