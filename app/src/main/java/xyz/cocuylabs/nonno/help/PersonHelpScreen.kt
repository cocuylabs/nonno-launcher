package xyz.cocuylabs.nonno.help

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.MessageIntents
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.ValueRow
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Help for the person, with no PIN. Settings stay behind the PIN, one tap further.
 * Calling the paired helper stays here even with Phone off the home screen: rule 4 only stops dialing other numbers.
 */
@Composable
internal fun PersonHelpScreen(
    pairing: PairingStore,
    onWrite: () -> Unit,
    onWhatNonnoDoes: () -> Unit,
    onScamCheck: () -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val record = pairing.record()
    val helper = record?.takeIf { it.role == PhoneRole.HOME }?.helperE164
    var missing by rememberSaveable { mutableStateOf(false) }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.home_help_button))
        Text(stringResource(R.string.help_person_question), style = NonnoType.body)
        if (helper != null) {
            WideButton(stringResource(R.string.call_helper), onClick = {
                missing = !MessageIntents.openDial(context, helper)
            })
            WideButton(stringResource(R.string.family_message), onWrite, filled = false)
            if (missing) DangerNote(stringResource(R.string.send_missing))
        } else {
            Text(stringResource(R.string.family_unpaired), style = NonnoType.body.copy(fontWeight = FontWeight.Bold))
        }
        WideButton(stringResource(R.string.tile_scam_check), onScamCheck, filled = false)
        ValueRow(
            label = stringResource(R.string.help_what),
            value = stringResource(R.string.help_what_value),
            onClick = onWhatNonnoDoes,
        )
        DisclaimerNote(
            text = stringResource(R.string.help_calls_hidden),
            title = stringResource(R.string.help_calls_note),
        )
        Text(stringResource(R.string.sos_not_emergency), style = NonnoType.body.copy(fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(Space.lg))
        Text(
            stringResource(R.string.help_for_helper),
            style = NonnoType.help.copy(fontWeight = FontWeight.Bold),
        )
        WideButton(stringResource(R.string.help_settings), onSettings, filled = false)
        Text(
            stringResource(R.string.help_settings_pin),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.help_version, BuildConfig.VERSION_NAME, BuildConfig.DISTRIBUTION),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** What Nonno does and what it cannot do, in plain words. Read-only. */
@Composable
internal fun WhatNonnoDoesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.help_what))
        Text(stringResource(R.string.what_does), style = NonnoType.body)
        InfoNote(
            title = stringResource(R.string.what_cannot_title),
            explanation = stringResource(R.string.what_cannot),
        )
    }
}
