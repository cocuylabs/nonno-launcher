package xyz.cocuylabs.nonno.help

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.BuildConfig
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.CallCheckSection
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onChangePin: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedButton(onClick = onBack, modifier = Modifier.heightIn(min = MinTouchTarget)) {
                Text(stringResource(R.string.back), style = MaterialTheme.typography.labelLarge)
            }
            Text(stringResource(R.string.help_title), style = MaterialTheme.typography.headlineMedium)
            Button(
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                    } catch (_: ActivityNotFoundException) {
                        // No home settings screen on this device; nothing else to do.
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            ) {
                Text(stringResource(R.string.help_set_home), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onChangePin,
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            ) {
                Text(stringResource(R.string.pin_change), style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onOptions,
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            ) {
                Text(stringResource(R.string.help_options), style = MaterialTheme.typography.labelLarge)
            }
            CallCheckSection()
            Text(stringResource(R.string.help_calls_note), style = MaterialTheme.typography.bodyLarge)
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
}
