package xyz.cocuylabs.nonno.apps

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space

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
    val free = formatStorageAmount(snapshot.freeBytes, locale)
    val total = formatStorageAmount(snapshot.totalBytes, locale)
    val low = snapshot.totalBytes > 0 && snapshot.freeBytes * 100 < snapshot.totalBytes * 15
    val usedFraction =
        if (snapshot.totalBytes <= 0) {
            0f
        } else {
            ((snapshot.totalBytes - snapshot.freeBytes).toFloat() / snapshot.totalBytes.toFloat()).coerceIn(0f, 1f)
        }
    val barLabel = stringResource(R.string.storage_used, "${(usedFraction * 100).toInt()}%")
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.storage_open), onClick = {
                val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            })
        },
    ) {
        ScreenHeader(stringResource(R.string.storage_title))
        Text(stringResource(R.string.storage_free_line, free), style = NonnoType.code)
        Text(
            stringResource(R.string.storage_of_line, total),
            style = NonnoType.date,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(Space.md)
                    .clip(RoundedCornerShape(Radius.label))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .semantics { contentDescription = barLabel },
        ) {
            Box(
                Modifier
                    .fillMaxWidth(usedFraction)
                    .height(Space.md)
                    .background(if (low) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                    .clearAndSetSemantics {},
            )
        }
        if (low) {
            Text(stringResource(R.string.storage_low), style = NonnoType.help)
        }
        Text(stringResource(R.string.storage_body), style = NonnoType.body)
        DisclaimerNote(
            text = stringResource(R.string.careful_body),
            title = stringResource(R.string.careful_lesson),
        )
    }
}
