package xyz.cocuylabs.nonno.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/** Plan 027: what each app is for, why Nonno recommends it, whose it is and that Nonno is not affiliated. */
@Composable
internal fun RecommendedAppsScreen(
    installed: (String) -> Boolean,
    onInstall: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.rec_title))
        RecommendedApps.ALL.forEach { app ->
            val name = stringResource(app.name)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Space.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppMark(app.packageName, name, Measure.icon)
                Column(verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                    Text(name, style = NonnoType.title.copy(hyphens = Hyphens.None))
                    Text(
                        stringResource(app.purpose),
                        style = NonnoType.help,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            InfoNote(title = stringResource(R.string.rec_why_title), explanation = stringResource(app.why))
            Text(
                stringResource(R.string.rec_disclaimer, name, stringResource(app.maker)),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (installed(app.packageName)) {
                WideButton(stringResource(R.string.rec_installed), onClick = {}, enabled = false, filled = false)
            } else {
                WideButton(stringResource(R.string.rec_install), onClick = { onInstall(app.packageName) })
            }
        }
    }
}
