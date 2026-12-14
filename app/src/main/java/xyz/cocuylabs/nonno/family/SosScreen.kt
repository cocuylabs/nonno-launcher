package xyz.cocuylabs.nonno.family

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType

@Composable
internal fun SosScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    onWrite: (String) -> Unit,
    phoneOnHome: Boolean,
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
    if (!ready) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.sos_title))
            Text(stringResource(R.string.sos_no_helper), style = NonnoType.body.copy(fontWeight = FontWeight.Bold))
            // CRITICAL rule 4: never point to a Phone button the helper took off the home screen.
            val body = if (phoneOnHome) R.string.sos_no_helper_body else R.string.sos_no_helper_body_no_phone
            Text(stringResource(body), style = NonnoType.body)
            Text(stringResource(R.string.sos_not_emergency), style = NonnoType.help)
        }
        return
    }
    val helper = record.helperE164.orEmpty()
    val handleWrite: () -> Unit = {
        val allowed =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (allowed) {
            val link = coarseMapLink(context)
            onWrite(if (link == null) plain else withPlace.format(link))
        } else {
            permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }
    // Denied, the dialer opens with the number typed instead: the person can still call.
    val callPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            MessageIntents.openCall(context, helper, canCall = granted)
        }
    val handleCall: () -> Unit = {
        val allowed =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
                PackageManager.PERMISSION_GRANTED
        if (allowed) {
            MessageIntents.openCall(context, helper, canCall = true)
        } else {
            callPermission.launch(Manifest.permission.CALL_PHONE)
        }
    }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            // CRITICAL rule 4: with Phone off the home screen, Nonno places no call.
            if (phoneOnHome) {
                WideButton(stringResource(R.string.call_helper), danger = true, onClick = handleCall)
            } else {
                WideButton(stringResource(R.string.sos_button), danger = true, onClick = handleWrite)
            }
        },
    ) {
        ScreenHeader(stringResource(R.string.sos_title))
        Text(stringResource(R.string.sos_body), style = NonnoType.body)
        if (phoneOnHome) {
            WideButton(stringResource(R.string.sos_button), onClick = handleWrite, filled = false)
        }
        DisclaimerNote(stringResource(R.string.notice_location_short))
        Text(stringResource(R.string.sos_not_emergency), style = NonnoType.help)
    }
}
