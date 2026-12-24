package xyz.cocuylabs.nonno.remote

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.AppContainer
import xyz.cocuylabs.nonno.family.BanAction
import xyz.cocuylabs.nonno.family.BanSpan
import xyz.cocuylabs.nonno.family.Favorite

/** A change the person accepted, for the list in Settings. */
data class ReceivedChange(
    val kind: ChangeKind,
    val value: String,
    val name: String,
    val atMillis: Long,
)

/** The person's side of plan 016: whether changes are received, the last counter, and what was accepted. */
class ChangeInbox(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _receive = MutableStateFlow(prefs.getBoolean(KEY_RECEIVE, true))
    private val _received = MutableStateFlow(readReceived())
    val receive: StateFlow<Boolean> = _receive.asStateFlow()
    val received: StateFlow<List<ReceivedChange>> = _received.asStateFlow()

    fun setReceive(on: Boolean) {
        prefs.edit { putBoolean(KEY_RECEIVE, on) }
        _receive.value = on
    }

    fun lastCounter(): Long = runCatching { prefs.getLong(KEY_COUNTER, 0L) }.getOrDefault(0L)

    /**
     * Applies an accepted change with the same calls its Settings page uses (step 4), then records the counter so
     * the same link cannot be used again.
     */
    fun apply(
        container: AppContainer,
        change: ChangeRequest,
        nowMillis: Long,
    ) {
        when (change.kind) {
            ChangeKind.ACCEPT_NUMBER -> {
                container.familySettings.removeBan(change.value)
            }

            ChangeKind.SILENCE_NUMBER -> {
                container.familySettings.addBan(
                    change.value,
                    BanSpan.FOREVER,
                    BanAction.SILENCE,
                )
            }

            ChangeKind.REJECT_NUMBER -> {
                container.familySettings.addBan(change.value, BanSpan.FOREVER, BanAction.REJECT)
            }

            ChangeKind.ADD_FAVORITE -> {
                container.favorites.add(Favorite(change.value, change.name))
            }

            ChangeKind.REMOVE_FAVORITE -> {
                container.favorites.remove(change.value)
            }

            ChangeKind.ALLOW_APP -> {
                container.quarantineStore.approve(change.value)
            }
        }
        val list =
            (
                listOf(
                    ReceivedChange(change.kind, change.value, change.name, nowMillis),
                ) + _received.value
            ).take(MAX)
        prefs.edit {
            putLong(KEY_COUNTER, change.counter)
            putString(
                KEY_RECEIVED,
                list.joinToString("\n") { "${it.kind.code}\t${it.value}\t${it.name}\t${it.atMillis}" },
            )
        }
        _received.value = list
    }

    private fun readReceived(): List<ReceivedChange> =
        runCatching {
            prefs
                .getString(KEY_RECEIVED, null)
                .orEmpty()
                .lineSequence()
                .mapNotNull { line ->
                    val parts = line.split('\t')
                    if (parts.size != 4) return@mapNotNull null
                    val kind = ChangeKind.of(parts[0]) ?: return@mapNotNull null
                    ReceivedChange(kind, parts[1], parts[2], parts[3].toLongOrNull() ?: return@mapNotNull null)
                }.take(MAX)
                .toList()
        }.getOrDefault(emptyList())

    private companion object {
        const val PREFS = "nonno_changes"
        const val KEY_RECEIVE = "receive"
        const val KEY_COUNTER = "counter"
        const val KEY_RECEIVED = "received"
        const val MAX = 10
    }
}
