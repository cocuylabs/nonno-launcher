package xyz.cocuylabs.nonno.setup

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The steps of the first setup (plan 005), after the PIN. Each one opens a row that also lives in Settings (D2). */
enum class SetupStep {
    HOME_ROLE,
    CALLS,
    PAIRING,
    HOME_LOOK,
    APPS,
    PROTECTION,
}

/** Which steps the helper did and which they skipped. A step can be done later even if it was skipped. */
data class SetupProgress(
    val done: Set<SetupStep> = emptySet(),
    val skipped: Set<SetupStep> = emptySet(),
) {
    /** The next step to show, or null at the summary. */
    val next: SetupStep? get() = SetupStep.entries.firstOrNull { it !in done && it !in skipped }

    val number: Int get() = (next?.ordinal ?: SetupStep.entries.size) + 1

    fun did(step: SetupStep) = copy(done = done + step, skipped = skipped - step)

    fun skip(step: SetupStep) = copy(skipped = skipped + step)

    /** Going through it again keeps what is done and offers the skipped steps once more. */
    fun again() = copy(skipped = emptySet())

    fun encode(): Set<String> = done.map { "done:${it.name}" }.toSet() + skipped.map { "skip:${it.name}" }

    companion object {
        val TOTAL = SetupStep.entries.size

        /** Unknown or broken entries are dropped (rule 6). */
        fun decode(raw: Set<String>): SetupProgress {
            fun read(prefix: String) =
                raw
                    .mapNotNull { entry -> entry.removePrefix(prefix).takeIf { entry.startsWith(prefix) } }
                    .mapNotNull { name -> SetupStep.entries.firstOrNull { it.name == name } }
                    .toSet()
            val done = read("done:")
            return SetupProgress(done = done, skipped = read("skip:") - done)
        }
    }
}

/** Where the setup is, in private preferences. A corrupt value starts over without failing. */
class SetupStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _progress = MutableStateFlow(read())
    val progress: StateFlow<SetupProgress> = _progress.asStateFlow()

    /** True once the setup opened for the first time, so the next unlock goes straight to Settings. */
    fun started(): Boolean = runCatching { prefs.getBoolean(KEY_STARTED, false) }.getOrDefault(false)

    fun markStarted() = prefs.edit { putBoolean(KEY_STARTED, true) }

    fun update(next: SetupProgress) {
        prefs.edit { putStringSet(KEY_PROGRESS, next.encode()) }
        _progress.value = next
    }

    private fun read(): SetupProgress =
        runCatching { SetupProgress.decode(prefs.getStringSet(KEY_PROGRESS, emptySet()).orEmpty()) }
            .getOrDefault(SetupProgress())

    private companion object {
        const val PREFS = "nonno_setup"
        const val KEY_PROGRESS = "progress"
        const val KEY_STARTED = "started"
    }
}
