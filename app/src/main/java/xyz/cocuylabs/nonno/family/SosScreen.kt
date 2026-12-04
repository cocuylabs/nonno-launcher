package xyz.cocuylabs.nonno.family

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
internal fun SosScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    onWrite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val record = pairing.record()
    val ready = record?.role == PhoneRole.HOME && record.helperE164 != null
    val plain = stringResource(R.string.sos_message)
    val withPlace = stringResource(R.string.sos_message_place)
    val context = LocalContext.current
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val link = if (granted) coarseMapLink(context) else null
            onWrite(if (link == null) plain else withPlace.format(link))
        }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenTitle(stringResource(R.string.sos_title))
        if (!ready) {
            Text(stringResource(R.string.sos_no_helper), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(stringResource(R.string.sos_body), style = MaterialTheme.typography.bodyLarge)
            DisclaimerNote(stringResource(R.string.notice_location))
            WideButton(stringResource(R.string.sos_button), danger = true, onClick = {
                val allowed =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                        PackageManager.PERMISSION_GRANTED
                if (allowed) {
                    val link = coarseMapLink(context)
                    onWrite(if (link == null) plain else withPlace.format(link))
                } else {
                    permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            })
        }
    }
}
