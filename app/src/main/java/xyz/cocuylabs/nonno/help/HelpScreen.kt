package xyz.cocuylabs.nonno.help

import android.Manifest
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.CallCheckSection
import xyz.cocuylabs.nonno.ui.ChipState
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.ValueRow
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onChangePin: () -> Unit,
    onOptions: () -> Unit,
    onSendStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val home = context.isNonnoHome()
    var alertsOn by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val alerts =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            alertsOn = granted
        }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.help_title))
        WideButton(stringResource(R.string.help_options), onOptions)
        Text(
            stringResource(R.string.help_this_phone),
            style = NonnoType.help.copy(fontWeight = FontWeight.Bold),
        )
        ValueRow(
            label = stringResource(R.string.help_set_home),
            value = stringResource(if (home) R.string.help_home_now else R.string.help_home_other),
            chip = if (home) ChipState.ON else ChipState.MISSING,
            onClick = {
                try {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                } catch (_: ActivityNotFoundException) {
                    // This phone has no home-app setting. The row still says so.
                }
            },
        )
        CallCheckSection()
        ValueRow(
            label = stringResource(R.string.help_alerts),
            value = stringResource(R.string.help_alerts_value),
            chip = if (alertsOn) ChipState.ON else ChipState.MISSING,
            onClick =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alertsOn) {
                    { alerts.launch(Manifest.permission.POST_NOTIFICATIONS) }
                } else {
                    null
                },
        )
        WideButton(stringResource(R.string.status_send), onSendStatus, filled = false)
        DisclaimerNote(
            text = stringResource(R.string.help_calls_hidden),
            title = stringResource(R.string.help_calls_note),
        )
        Text(
            stringResource(R.string.help_for_helper),
            style = NonnoType.help.copy(fontWeight = FontWeight.Bold),
        )
        WideButton(stringResource(R.string.pin_change), onChangePin, filled = false)
        val privacyUrl = stringResource(R.string.privacy_policy_url)
        WideButton(stringResource(R.string.help_privacy), { context.openWebPage(privacyUrl) }, filled = false)
        val termsUrl = stringResource(R.string.terms_url)
        WideButton(stringResource(R.string.help_terms), { context.openWebPage(termsUrl) }, filled = false)
        Image(
            painterResource(R.drawable.nonno_wordmark),
            contentDescription = stringResource(R.string.app_name),
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = Space.xl)
                    .width(Measure.wordmark),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
        )
        Text(
            text = stringResource(R.string.help_version, BuildConfig.VERSION_NAME, BuildConfig.DISTRIBUTION),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// Nonno has no Internet permission: the browser opens the page, Nonno never loads it.
private fun android.content.Context.openWebPage(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // No browser on this phone. The Play listing links the same page.
    }
}

private fun android.content.Context.isNonnoHome(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roles = getSystemService(RoleManager::class.java) ?: return false
        return roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME)
    }
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
    return resolved?.activityInfo?.packageName == packageName
}
