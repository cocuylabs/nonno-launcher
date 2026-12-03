package xyz.cocuylabs.nonno.apps

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
internal fun StorageScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val snapshot =
        remember {
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            StorageSnapshot(stat.availableBytes, stat.totalBytes)
        }
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.storage_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(
                R.string.storage_free,
                formatStorageAmount(snapshot.freeBytes, locale),
                formatStorageAmount(snapshot.totalBytes, locale),
            ),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(stringResource(R.string.storage_body), style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.storage_open), onClick = {
            val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
    }
}
