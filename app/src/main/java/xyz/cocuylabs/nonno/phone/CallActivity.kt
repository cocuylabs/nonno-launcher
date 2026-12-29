package xyz.cocuylabs.nonno.phone

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.ui.theme.CALL_MAX_FONT_SCALE
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/**
 * The call screen (plan 003). The only Nonno screen allowed over the lock screen (JC, 2026-12-25), so a ringing
 * phone can be answered with one tap and no swipe. It closes by itself a moment after the call ends.
 */
class CallActivity : ComponentActivity() {
    private var proximity: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        answerIfAsked(intent)
        val container = (application as NonnoApp).container
        setContent {
            val call by CallBook.current.collectAsState()
            LaunchedEffect(call?.phase) { holdProximity(call != null && call?.phase != CallPhase.ENDED) }
            LaunchedEffect(call?.phase, call?.end) {
                // A call that did not go out stays until the person chooses «Volver a llamar» or «Volver al inicio».
                if (call == null || (call?.phase == CallPhase.ENDED && call?.end == CallEnd.NORMAL)) {
                    delay(CLOSE_AFTER_MILLIS)
                    val now = CallBook.current.value
                    if (now == null || (now.phase == CallPhase.ENDED && now.end == CallEnd.NORMAL)) finish()
                }
            }
            NonnoThemeFrom(container.familySettings, maxFontScale = CALL_MAX_FONT_SCALE) {
                CallScreen(
                    call,
                    onRedial = { if (!CallBook.redial(this)) finish() },
                    onHome = { finish() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CallBook.screenShown(true)
    }

    override fun onPause() {
        CallBook.screenShown(false)
        super.onPause()
    }

    /**
     * While a call rings or goes on, the screen turns off when something covers the top of the phone (a pocket, a
     * bag, a cheek), so it cannot answer, hang up or mute by touch. Android's own phone does the same.
     */
    private fun holdProximity(on: Boolean) {
        val held =
            runCatching {
                if (on) {
                    val power = getSystemService(PowerManager::class.java)
                    if (proximity == null && power != null &&
                        power.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)
                    ) {
                        proximity =
                            power.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, PROXIMITY_TAG).apply {
                                setReferenceCounted(false)
                                acquire(PROXIMITY_MAX_MILLIS)
                            }
                    }
                } else {
                    proximity?.release()
                    proximity = null
                }
            }
        if (held.isFailure) proximity = null
    }

    override fun onDestroy() {
        holdProximity(false)
        if (isFinishing) CallBook.forgetEnded()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        answerIfAsked(intent)
    }

    private fun answerIfAsked(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_ANSWER, false) == true) CallBook.answer()
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION") // The window flags are how Android 8.0 shows a screen over the lock screen.
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        // The lock stays: «Contestar» and «Colgar» work over it, and nothing else of the phone opens.
    }

    internal companion object {
        private const val EXTRA_ANSWER = "answer"
        private const val CLOSE_AFTER_MILLIS = 1500L
        private const val PROXIMITY_TAG = "nonno:call-proximity"

        // A safety cap: a call longer than this keeps going; only the cover-to-turn-off stops.
        private const val PROXIMITY_MAX_MILLIS = 4 * 60 * 60 * 1000L

        fun intent(context: Context): Intent =
            Intent(context, CallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        fun pending(
            context: Context,
            answer: Boolean,
        ): PendingIntent =
            PendingIntent.getActivity(
                context,
                if (answer) 1 else 0,
                intent(context).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra(EXTRA_ANSWER, answer),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
