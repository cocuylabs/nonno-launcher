package xyz.cocuylabs.nonno.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

@Composable
internal fun SendMessageScreen(
    pairing: PairingStore,
    body: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    val record = pairing.record()
    val helper = record?.helperE164
    if (record?.role != PhoneRole.HOME || helper == null) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.send_title))
            Text(stringResource(R.string.sos_no_helper), style = NonnoType.body)
        }
        return
    }
    val context = LocalContext.current
    var missing by rememberSaveable { mutableStateOf(false) }
    val surfaces = LocalNonnoSurfaces.current
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.send_title))
        if (note != null) InfoNote(explanation = note)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(surfaces.raised, RoundedCornerShape(Radius.card))
                    .border(Stroke, MaterialTheme.colorScheme.outline, RoundedCornerShape(Radius.card))
                    .padding(Space.md),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            Text(
                stringResource(R.string.send_for, HelperNumbers.display(helper)),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text("«$body»", style = NonnoType.body, color = surfaces.onRaised)
            Text(
                stringResource(R.string.send_will_send),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        WideButton(stringResource(R.string.send_whatsapp), onClick = {
            missing = !MessageIntents.openWhatsApp(context, helper, body)
        })
        WideButton(
            label = stringResource(R.string.send_sms),
            onClick = { missing = !MessageIntents.openSms(context, helper, body) },
            filled = false,
        )
        Text(stringResource(R.string.send_body), style = NonnoType.help)
        if (missing) {
            DangerNote(stringResource(R.string.send_missing))
        }
    }
}
