package xyz.cocuylabs.nonno.family

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
internal fun FamilyHomeScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val record = pairing.record()
    val helper = record?.helperE164
    val message = stringResource(R.string.family_message_body)
    NonnoScreen(modifier) {
        BackButton(onBack)
        ScreenTitle(stringResource(R.string.family_screen_title))
        if (record?.role == PhoneRole.HOME && helper != null) {
            Text(stringResource(R.string.family_paired, helper), style = MaterialTheme.typography.bodyLarge)
            WideButton(stringResource(R.string.family_message), onClick = { onMessage(message) })
        } else {
            Text(stringResource(R.string.family_unpaired), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
