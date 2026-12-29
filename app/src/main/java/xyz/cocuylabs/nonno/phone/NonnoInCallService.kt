package xyz.cocuylabs.nonno.phone

import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

/**
 * Nonno's call screen when it is the phone app (plan 003). Telecom binds this only while Nonno holds the phone
 * role, which the helper turns on. Telecom rings, as always; Nonno only draws the screen and the notification.
 * Everything here is wrapped: an error leaves the call to Android and never drops it (rule 3).
 */
class NonnoInCallService : InCallService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        CallBook.attach(this)
        scope.launch {
            combine(CallBook.current, CallBook.screenShown) { view, screen -> view to screen }
                .distinctUntilChangedBy { (view, screen) -> Triple(view?.phase, view?.number, screen) }
                .collect { (view, screen) ->
                    val shown = runCatching { CallNotifications.update(this@NonnoInCallService, view, screen) }
                    if (shown.isFailure) {
                        Log.i(
                            TAG,
                            "call notification failed: ${shown.exceptionOrNull()?.javaClass?.simpleName}",
                        )
                    }
                }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        CallBook.detach(this)
        val cleared = runCatching { CallNotifications.update(this, null, screenShown = false) }
        if (cleared.isFailure) Log.i(TAG, "call notification stayed")
        super.onDestroy()
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallBook.add(call)
        // The full-screen notification covers a locked phone; this covers a phone in use, where Android shows
        // only a small banner for it.
        val opened = runCatching { startActivity(CallActivity.intent(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        if (opened.isFailure) Log.i(TAG, "call screen did not open: ${opened.exceptionOrNull()?.javaClass?.simpleName}")
        if (CallBook.current.value?.phase == CallPhase.RINGING) watchScreen()
    }

    /** Some phones block the screen from opening by itself; the helper hears of it in Settings ([CallScreenWatch]). */
    private fun watchScreen() {
        scope.launch {
            delay(CallScreenWatch.CHECK_AFTER_MILLIS)
            val result =
                CallScreenWatch.check(
                    ringing = CallBook.current.value?.phase == CallPhase.RINGING,
                    screenShown = CallBook.screenShown.value,
                )
            CallScreenWatch.record(this@NonnoInCallService, result)
            if (result == ScreenCheck.BLOCKED) Log.i(TAG, "call screen blocked by this phone")
        }
    }

    override fun onCallRemoved(call: Call) {
        CallBook.remove(call)
        super.onCallRemoved(call)
    }

    @Deprecated("CallAudioState is how Android 8 to 13 report the speaker and the microphone.")
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        @Suppress("DEPRECATION")
        super.onCallAudioStateChanged(audioState)
        CallBook.audioChanged(audioState.route == CallAudioState.ROUTE_SPEAKER, audioState.isMuted)
    }

    private companion object {
        const val TAG = "NonnoInCall"
    }
}
