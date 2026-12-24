package xyz.cocuylabs.nonno.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.Hyphens
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.OptionGroup
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/** Settings outside Nonno that help with scams Nonno cannot see (texts, WhatsApp, the browser). */
internal enum class ChecklistItem {
    MESSAGES_SPAM,
    CARRIER_APP,
    PLAY_PROTECT,
    SAFE_BROWSING,
    UNKNOWN_APPS,
    HELPER_NUMBER,
    LOCATION_SHARING,
    TAP_TO_ANSWER,
    EMERGENCY_INFO,
    SHARE_MESSAGE,
    TOUCH_SETTINGS,
    ;

    companion object {
        /** Unknown names, from an older or newer Nonno, are dropped instead of failing. */
        fun fromStored(names: Set<String>): Set<ChecklistItem> = entries.filter { it.name in names }.toSet()
    }
}

@Composable
internal fun ProtectionChecklistScreen(
    checked: Set<ChecklistItem>,
    helperE164: String?,
    onCheck: (ChecklistItem, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.checklist_title))
        Text(stringResource(R.string.checklist_intro), style = NonnoType.body)
        DisclaimerNote(stringResource(R.string.checklist_limit))
        Text(
            stringResource(R.string.checklist_progress, checked.size, ChecklistItem.entries.size),
            style = NonnoType.label,
        )
        ChecklistItem.entries.forEach { item ->
            OptionGroup {
                CheckRow(
                    title = stringResource(itemTitle(item)),
                    checked = item in checked,
                    onCheckedChange = { onCheck(item, it) },
                )
                Text(stringResource(itemBody(item)), style = NonnoType.help.copy(hyphens = Hyphens.None))
                when (item) {
                    ChecklistItem.MESSAGES_SPAM -> {
                        WideButton(
                            stringResource(R.string.checklist_open_messages),
                            onClick = { context.openMessages() },
                            filled = false,
                        )
                    }

                    ChecklistItem.UNKNOWN_APPS -> {
                        WideButton(
                            stringResource(R.string.checklist_open_unknown),
                            onClick = { context.tryOpen(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)) },
                            filled = false,
                        )
                    }

                    ChecklistItem.EMERGENCY_INFO -> {
                        WideButton(
                            stringResource(R.string.checklist_emergency_open),
                            onClick = { context.openEmergencyInfo() },
                            filled = false,
                        )
                    }

                    ChecklistItem.TAP_TO_ANSWER, ChecklistItem.TOUCH_SETTINGS -> {
                        WideButton(
                            stringResource(R.string.checklist_open_accessibility),
                            onClick = { context.tryOpen(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            filled = false,
                        )
                    }

                    ChecklistItem.HELPER_NUMBER -> {
                        Text(
                            if (helperE164 == null) {
                                stringResource(R.string.checklist_number_none)
                            } else {
                                stringResource(R.string.checklist_number_now, HelperNumbers.display(helperE164))
                            },
                            style = NonnoType.body,
                        )
                    }

                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun CheckRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge.copy(hyphens = Hyphens.None))
        }
    }
}

private fun itemTitle(item: ChecklistItem): Int =
    when (item) {
        ChecklistItem.MESSAGES_SPAM -> R.string.checklist_spam_title
        ChecklistItem.CARRIER_APP -> R.string.checklist_carrier_title
        ChecklistItem.PLAY_PROTECT -> R.string.checklist_play_title
        ChecklistItem.SAFE_BROWSING -> R.string.checklist_chrome_title
        ChecklistItem.UNKNOWN_APPS -> R.string.checklist_unknown_title
        ChecklistItem.HELPER_NUMBER -> R.string.checklist_number_title
        ChecklistItem.LOCATION_SHARING -> R.string.checklist_maps_title
        ChecklistItem.TAP_TO_ANSWER -> R.string.checklist_answer_title
        ChecklistItem.EMERGENCY_INFO -> R.string.checklist_emergency_title
        ChecklistItem.SHARE_MESSAGE -> R.string.checklist_share_title
        ChecklistItem.TOUCH_SETTINGS -> R.string.checklist_touch_title
    }

private fun itemBody(item: ChecklistItem): Int =
    when (item) {
        ChecklistItem.MESSAGES_SPAM -> R.string.checklist_spam_body
        ChecklistItem.CARRIER_APP -> R.string.checklist_carrier_body
        ChecklistItem.PLAY_PROTECT -> R.string.checklist_play_body
        ChecklistItem.SAFE_BROWSING -> R.string.checklist_chrome_body
        ChecklistItem.UNKNOWN_APPS -> R.string.checklist_unknown_body
        ChecklistItem.HELPER_NUMBER -> R.string.checklist_number_body
        ChecklistItem.LOCATION_SHARING -> R.string.checklist_maps_body
        ChecklistItem.TAP_TO_ANSWER -> R.string.checklist_answer_body
        ChecklistItem.EMERGENCY_INFO -> R.string.checklist_emergency_body
        ChecklistItem.SHARE_MESSAGE -> R.string.checklist_share_body
        ChecklistItem.TOUCH_SETTINGS -> R.string.checklist_touch_body
    }

private fun Context.openMessages() {
    tryOpen(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING))
}

/**
 * Android's emergency information (plan 005): contacts and medical details paramedics see on the locked phone.
 * Not every maker has the screen; then Android settings open and the written steps say where it is.
 */
private fun Context.openEmergencyInfo() {
    val opened =
        runCatching {
            startActivity(Intent(EMERGENCY_ASSISTANCE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
    if (!opened) tryOpen(Intent(Settings.ACTION_SETTINGS))
}

private const val EMERGENCY_ASSISTANCE = "android.telephony.action.EMERGENCY_ASSISTANCE"

internal fun Context.tryOpen(intent: Intent) {
    try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        // No such screen on this phone. The written steps still say what to do.
    }
}
