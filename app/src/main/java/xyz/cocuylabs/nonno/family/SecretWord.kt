package xyz.cocuylabs.nonno.family

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ConfirmRemove
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.Note
import xyz.cocuylabs.nonno.ui.NoteTone
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType

/** The family's secret word (plan 014). Only on this phone: never in the status or in messages (D3, rule 10). */
class SecretWordStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _word = MutableStateFlow(read())
    val word: StateFlow<String?> = _word.asStateFlow()

    fun set(raw: String?) {
        val clean = clean(raw)
        prefs.edit { if (clean == null) remove(KEY) else putString(KEY, clean) }
        _word.value = clean
    }

    private fun read(): String? = runCatching { clean(prefs.getString(KEY, null)) }.getOrNull()

    companion object {
        const val MAX = 30
        private const val PREFS = "nonno_secret_word"
        private const val KEY = "word"

        /** One short line, or nothing: a blank or broken value means there is no word (rule 6). */
        fun clean(raw: String?): String? =
            raw
                ?.replace(Regex("\\s+"), " ")
                ?.trim()
                ?.take(MAX)
                ?.takeIf { it.isNotEmpty() }
    }
}

/** On the Family screen, to compare during a call. The person asks; whoever calls says it (D2). */
@Composable
internal fun SecretWordNote(word: String) {
    Note(
        tone = NoteTone.INFO,
        title = stringResource(R.string.secret_word_title),
        body = stringResource(R.string.secret_word_compare, word),
    )
}

@Composable
internal fun SecretWordScreen(
    word: String?,
    onSave: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf(word.orEmpty()) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(
                stringResource(R.string.medicines_save),
                { onSave(text) },
                enabled =
                    SecretWordStore.clean(text) != null,
            )
        },
    ) {
        ScreenHeader(stringResource(R.string.secret_word_title))
        InfoNote(
            explanation = stringResource(R.string.secret_word_body),
            example = stringResource(R.string.secret_word_tip),
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(SecretWordStore.MAX) },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
        )
        if (word != null) {
            Text(stringResource(R.string.secret_word_now, word), style = NonnoType.body)
            ConfirmRemove(
                stringResource(R.string.secret_word_remove),
                stringResource(R.string.secret_word_remove_question),
            ) { onSave(null) }
        }
    }
}
