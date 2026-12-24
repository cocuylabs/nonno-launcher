package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * One step of the first setup (plan 005): «Paso N de M», the step's words, and at the bottom «Siguiente» with
 * «Saltar este paso» under it. Volver stays on top (rule 2); leaving keeps where the helper was.
 */
@Composable
internal fun SetupStepScreen(
    number: Int,
    total: Int,
    title: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: (() -> Unit)?,
    modifier: Modifier = Modifier,
    nextLabel: String = stringResource(R.string.setup_next),
    content: @Composable ColumnScope.() -> Unit,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                WideButton(nextLabel, onNext)
                if (onSkip != null) WideButton(stringResource(R.string.setup_skip), onSkip, filled = false)
            }
        },
    ) {
        Text(
            stringResource(R.string.setup_step_of, number, total),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ScreenHeader(title)
        content()
    }
}
