package xyz.cocuylabs.nonno.family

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
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
internal fun SendMessageScreen(
    pairing: PairingStore,
    body: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val record = pairing.record()
    val helper = record?.helperE164
    if (record?.role != PhoneRole.HOME || helper == null) {
        NonnoScreen(modifier) {
            BackButton(onBack)
            ScreenTitle(stringResource(R.string.send_title))
            Text(stringResource(R.string.sos_no_helper), style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    val context = LocalContext.current
    var missing by rememberSaveable { mutableStateOf(false) }
    NonnoScreen(modifier) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.send_title))
        Text(stringResource(R.string.send_body), style = MaterialTheme.typography.bodyLarge)
        Text(body, style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.send_whatsapp), onClick = {
            missing = !MessageIntents.openWhatsApp(context, helper, body)
        })
        WideButton(
            label = stringResource(R.string.send_sms),
            onClick = { missing = !MessageIntents.openSms(context, helper, body) },
            filled = false,
        )
        if (missing) {
            Text(
                stringResource(R.string.send_missing),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
