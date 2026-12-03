package xyz.cocuylabs.nonno.apps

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
internal fun EducationScreen(
    app: CarefulApp,
    failed: Boolean,
    onBack: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title =
        when (app) {
            CarefulApp.PLAY_STORE -> R.string.careful_play
            CarefulApp.FACEBOOK -> R.string.careful_facebook
            CarefulApp.BROWSER -> R.string.careful_browser
            CarefulApp.FILES -> R.string.careful_files
            CarefulApp.SETTINGS -> R.string.careful_settings
        }
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.careful_body), style = MaterialTheme.typography.bodyLarge)
        if (failed) {
            Text(
                stringResource(R.string.careful_missing),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        WideButton(stringResource(R.string.careful_open), onOpen)
    }
}
