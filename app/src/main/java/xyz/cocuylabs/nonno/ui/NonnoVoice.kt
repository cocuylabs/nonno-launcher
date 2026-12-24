package xyz.cocuylabs.nonno.ui

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.R
import java.util.Locale

/** Plan 009: off by default (D2); the helper picks «only with Listen» or «read notices on their own». */
enum class ReadAloud {
    OFF,
    BUTTON,
    AUTO,
    ;

    companion object {
        fun fromName(name: String?): ReadAloud = entries.firstOrNull { it.name == name } ?: OFF

        /** With TalkBack on, Nonno never reads on its own: TalkBack already reads the screen (Abierto). */
        fun readsOnOpen(
            mode: ReadAloud,
            talkBack: Boolean,
        ): Boolean = mode == AUTO && !talkBack
    }
}

enum class VoiceState { UNKNOWN, READY, NO_VOICE }

/** The phone's own text-to-speech, offline (D3). One instance for the app; any failure means silence (rule 6). */
object NonnoVoice {
    private var tts: TextToSpeech? = null

    // The engine binds a moment after it is created; what is asked before that is said once it is ready.
    private var pending: String? = null
    private val _state = MutableStateFlow(VoiceState.UNKNOWN)
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    fun prepare(context: Context) {
        if (tts != null) return
        val app = context.applicationContext
        val locale = app.resources.configuration.locales[0] ?: Locale.getDefault()
        tts =
            runCatching {
                TextToSpeech(app) { status ->
                    val ok =
                        status == TextToSpeech.SUCCESS &&
                            (tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
                    _state.value = if (ok) VoiceState.READY else VoiceState.NO_VOICE
                    if (ok) pending?.let { say(it) }
                    pending = null
                }
            }.getOrNull()
        if (tts == null) _state.value = VoiceState.NO_VOICE
    }

    fun speak(
        context: Context,
        text: String,
    ) {
        prepare(context)
        when (_state.value) {
            VoiceState.READY -> say(text)
            VoiceState.UNKNOWN -> pending = text
            VoiceState.NO_VOICE -> Unit
        }
    }

    private fun say(text: String) {
        val spoke = runCatching { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nonno") }.getOrNull()
        if (spoke == null) _state.value = VoiceState.NO_VOICE
    }

    fun talkBackOn(context: Context): Boolean =
        runCatching {
            (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager).isTouchExplorationEnabled
        }.getOrDefault(false)

    /** Android's voice settings, where a missing language is installed. */
    fun settingsIntent(): Intent = Intent("com.android.settings.TTS_SETTINGS")
}

val LocalReadAloud = compositionLocalOf { ReadAloud.OFF }

/**
 * «Listen», with words, in the same place on every screen that has one (rule 12). With «read on their own» it
 * also reads [text] once when the screen opens. Off, it draws nothing.
 */
@Composable
internal fun ListenButton(text: String) {
    val mode = LocalReadAloud.current
    if (mode == ReadAloud.OFF) return
    val context = LocalContext.current
    LaunchedEffect(text, mode) {
        if (ReadAloud.readsOnOpen(mode, NonnoVoice.talkBackOn(context))) NonnoVoice.speak(context, text)
    }
    Column {
        WideButton(stringResource(R.string.listen), { NonnoVoice.speak(context, text) }, filled = false)
    }
}
