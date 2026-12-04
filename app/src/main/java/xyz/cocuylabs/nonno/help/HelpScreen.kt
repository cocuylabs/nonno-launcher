package xyz.cocuylabs.nonno.help

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.CallCheckSection
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onChangePin: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.help_title))
        WideButton(
            stringResource(R.string.help_set_home),
            onClick = {
                try {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                } catch (_: ActivityNotFoundException) {
                    // No home settings screen on this device; nothing else to do.
                }
            },
        )
        WideButton(stringResource(R.string.pin_change), onChangePin, filled = false)
        WideButton(stringResource(R.string.help_options), onOptions)
        CallCheckSection()
        Text(stringResource(R.string.help_calls_note), style = MaterialTheme.typography.bodyLarge)
        DisclaimerNote(stringResource(R.string.notice_calls))
        Text(
            text = stringResource(R.string.help_calls_hidden),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.help_version, BuildConfig.VERSION_NAME, BuildConfig.DISTRIBUTION),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
