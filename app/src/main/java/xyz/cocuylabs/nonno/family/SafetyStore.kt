package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the helper trusts, and what the person was already told. Local only; a bad value reads as empty. */
internal class SafetyStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _trusted = MutableStateFlow(readSet(KEY_TRUSTED))
    val trusted: StateFlow<Set<String>> = _trusted.asStateFlow()

    fun setTrusted(
        packageName: String,
        trust: Boolean,
    ) {
        val next = if (trust) _trusted.value + packageName else _trusted.value - packageName
        prefs.edit { putStringSet(KEY_TRUSTED, next) }
        _trusted.value = next
    }

    private val _checked = MutableStateFlow(ChecklistItem.fromStored(readSet(KEY_CHECKED)))
    val checked: StateFlow<Set<ChecklistItem>> = _checked.asStateFlow()

    fun setChecked(
        item: ChecklistItem,
        done: Boolean,
    ) {
        val next = if (done) _checked.value + item else _checked.value - item
        prefs.edit { putStringSet(KEY_CHECKED, next.map { it.name }.toSet()) }
        _checked.value = next
    }

    fun noticed(): Set<String> = readSet(KEY_NOTICED)

    fun saveNoticed(packages: Set<String>) {
        prefs.edit { putStringSet(KEY_NOTICED, packages) }
    }

    private fun readSet(key: String): Set<String> =
        runCatching { prefs.getStringSet(key, emptySet()).orEmpty().toSet() }.getOrDefault(emptySet())

    private companion object {
        const val PREFS = "nonno_safety"
        const val KEY_TRUSTED = "access_trusted"
        const val KEY_NOTICED = "access_noticed"
        const val KEY_CHECKED = "checklist_done"
    }
}
