package xyz.cocuylabs.nonno.apps

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NoteSize
import xyz.cocuylabs.nonno.ui.ScreenHeader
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
    val name = stringResource(title)
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            if (failed) {
                WideButton(stringResource(R.string.careful_back_home), onBack, filled = false)
            } else {
                WideButton(stringResource(R.string.careful_open, name), onOpen)
            }
        },
    ) {
        ScreenHeader(name, eyebrow = stringResource(R.string.careful_eyebrow))
        DisclaimerNote(
            text = stringResource(R.string.careful_body),
            title = stringResource(R.string.careful_lesson),
            size = NoteSize.LARGE,
        )
        if (failed) {
            DangerNote(stringResource(R.string.careful_missing))
        }
    }
}
