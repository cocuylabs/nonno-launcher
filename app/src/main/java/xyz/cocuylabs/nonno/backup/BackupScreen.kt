package xyz.cocuylabs.nonno.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.DangerAction
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.PaperCode
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import java.time.LocalDate

private enum class BackupStep { MENU, SAVED, SAVE_FAILED, ASK_CODE, CONFIRM }

/** Settings → This phone → Backup (plan 017), behind the PIN. */
@Composable
internal fun BackupScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by rememberSaveable { mutableStateOf(BackupStep.MENU) }
    var code by rememberSaveable { mutableStateOf("") }
    var typed by rememberSaveable { mutableStateOf("") }
    var problem by remember { mutableStateOf<BackupProblem?>(null) }
    var busy by remember { mutableStateOf(false) }
    var file by remember { mutableStateOf<ByteArray?>(null) }
    var entries by remember { mutableStateOf<List<BackupEntry>?>(null) }
    val create =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream"),
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            val newCode = BackupCodec.newCode()
            busy = true
            scope.launch {
                val ok =
                    withContext(Dispatchers.Default) {
                        val sealed = BackupCodec.seal(BackupCodec.serialize(BackupScope.collect(context)), newCode)
                        BackupScope.write(context, uri, sealed)
                    }
                busy = false
                code = newCode
                step = if (ok) BackupStep.SAVED else BackupStep.SAVE_FAILED
            }
        }
    val open =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            file = BackupScope.read(context, uri)
            problem = if (file == null) BackupProblem.BROKEN else null
            typed = ""
            step = BackupStep.ASK_CODE
        }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.backup_title))
        when (step) {
            BackupStep.MENU -> {
                InfoNote(explanation = stringResource(R.string.backup_body))
                DisclaimerNote(stringResource(R.string.backup_not_included))
                ActionRow(stringResource(R.string.backup_save)) { create.launch("nonno-${LocalDate.now()}.nonno") }
                ActionRow(stringResource(R.string.backup_restore)) { open.launch(arrayOf("*/*")) }
                if (busy) Text(stringResource(R.string.backup_working), style = NonnoType.body)
            }

            BackupStep.SAVED -> {
                Text(stringResource(R.string.backup_saved), style = NonnoType.body)
                PaperCode(code, groupSize = 4, label = stringResource(R.string.backup_code_label))
                DisclaimerNote(stringResource(R.string.backup_code_keep))
                WideButton(stringResource(R.string.delivery_link_close), onBack)
            }

            BackupStep.SAVE_FAILED -> {
                DangerNote(stringResource(R.string.backup_save_failed))
                WideButton(stringResource(R.string.delivery_link_close), { step = BackupStep.MENU }, filled = false)
            }

            BackupStep.ASK_CODE -> {
                Text(stringResource(R.string.backup_ask_code), style = NonnoType.body)
                OutlinedTextField(
                    value = typed,
                    onValueChange = {
                        typed = it.take(BackupCodec.CODE_LENGTH + 4)
                        problem = null
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    isError = problem != null,
                )
                problem?.let { DangerNote(stringResource(problemText(it))) }
                if (busy) Text(stringResource(R.string.backup_working), style = NonnoType.body)
                WideButton(stringResource(R.string.backup_open), {
                    val bytes = file ?: return@WideButton
                    busy = true
                    scope.launch {
                        val (plain, why) = withContext(Dispatchers.Default) { BackupCodec.open(bytes, typed) }
                        busy = false
                        val parsed = plain?.let(BackupCodec::parse)
                        problem = why ?: if (parsed == null) BackupProblem.BROKEN else null
                        if (parsed != null) {
                            entries = parsed
                            step = BackupStep.CONFIRM
                        }
                    }
                }, enabled = file != null && !busy)
            }

            BackupStep.CONFIRM -> {
                val summary = BackupScope.summary(entries.orEmpty())
                Text(stringResource(R.string.backup_will_change), style = NonnoType.body)
                Text(
                    "• " + pluralStringResource(R.plurals.backup_favorites, summary.favorites, summary.favorites),
                    style = NonnoType.body,
                )
                Text(
                    "• " + pluralStringResource(R.plurals.backup_medicines, summary.medicines, summary.medicines),
                    style = NonnoType.body,
                )
                Text(
                    "• " + pluralStringResource(R.plurals.backup_apps, summary.apps, summary.apps),
                    style = NonnoType.body,
                )
                Text("• " + stringResource(R.string.backup_settings_line), style = NonnoType.body)
                DisclaimerNote(stringResource(R.string.backup_restore_note))
                DangerAction(
                    stringResource(R.string.backup_restore_now),
                ) { BackupScope.restore(context, entries.orEmpty()) }
                WideButton(stringResource(R.string.remove_no), { step = BackupStep.MENU }, filled = false)
            }
        }
    }
}

private fun problemText(problem: BackupProblem): Int =
    when (problem) {
        BackupProblem.WRONG_CODE -> R.string.backup_wrong_code
        BackupProblem.BROKEN -> R.string.backup_broken
        BackupProblem.NEWER -> R.string.backup_newer
    }
