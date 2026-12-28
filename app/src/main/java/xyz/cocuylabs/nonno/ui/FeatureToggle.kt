package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.features.Feature
import xyz.cocuylabs.nonno.ui.features.FeatureControl
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

/**
 * One catalog feature in its settings page (plan 018): the switch or the choices, the «Más sobre esto» note,
 * and «Así se ve», a live sample built from the feature's real pieces. The sample starts folded behind
 * «Ver cómo se ve» so a page with many features stays short. For a switch, «Encendido» and «Apagado» under the
 * sample let the helper compare both without changing anything. [value] is 1 or 0 for a switch, the option
 * index for a choice.
 */
@Composable
internal fun FeatureToggle(
    feature: Feature,
    value: Int,
    modifier: Modifier = Modifier,
    previewOpen: Boolean = false,
    onValue: (Int) -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        when (val control = feature.control) {
            is FeatureControl.Switch -> {
                SwitchRow(
                    title = feature.title?.let { stringResource(it) }.orEmpty(),
                    checked = value == 1,
                    onCheckedChange = { onValue(if (it) 1 else 0) },
                )
                FeatureNote(feature)
                Folded(previewOpen) { SwitchPreview(feature, value == 1, control) }
            }

            is FeatureControl.Choice -> {
                feature.title?.let { Text(stringResource(it), style = NonnoType.label) }
                FeatureNote(feature)
                ChoiceCards(
                    control.options.mapIndexed { index, option ->
                        ChoiceCard(
                            option.text?.invoke() ?: stringResource(option.label),
                            value == index,
                            { onValue(index) },
                            drawing = option.drawing ?: {},
                        )
                    },
                    columns = control.columns,
                )
                Folded(previewOpen) { PreviewFrame(feature) { control.preview(value) } }
            }

            FeatureControl.Screen -> {
                feature.title?.let { Text(stringResource(it), style = NonnoType.label) }
                FeatureNote(feature)
            }
        }
    }
}

@Composable
private fun FeatureNote(feature: Feature) {
    val explanation = feature.explanation ?: return
    InfoNote(
        explanation = stringResource(explanation),
        short = feature.short?.let { stringResource(it) },
        example = feature.example?.takeIf { it != explanation }?.let { stringResource(it) },
        limit = feature.limit?.let { stringResource(it) },
    )
}

@Composable
private fun Folded(
    startOpen: Boolean,
    content: @Composable () -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(startOpen) }
    WideButton(
        stringResource(if (open) R.string.feature_preview_hide else R.string.feature_preview_show),
        { open = !open },
        filled = false,
    )
    if (open) content()
}

@Composable
private fun SwitchPreview(
    feature: Feature,
    on: Boolean,
    control: FeatureControl.Switch,
) {
    var shownOn by remember(on) { mutableStateOf(true) }
    PreviewFrame(feature) { control.preview(shownOn) }
    ChoiceCards(
        listOf(
            ChoiceCard(stringResource(R.string.switch_state_on), shownOn, { shownOn = true }),
            ChoiceCard(stringResource(R.string.switch_state_off), !shownOn, { shownOn = false }),
        ),
        columns = 2,
    )
}

/**
 * «Así se ve»: one element for TalkBack, which reads the title and the example in words instead of the drawing.
 * The «Ver cómo se ve» button above it is the visible title.
 */
@Composable
private fun PreviewFrame(
    feature: Feature,
    content: @Composable () -> Unit,
) {
    val words = (feature.example ?: feature.explanation)?.let { stringResource(it) }.orEmpty()
    val title = stringResource(R.string.feature_preview)
    val shape = RoundedCornerShape(Radius.card)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(Stroke, MaterialTheme.colorScheme.outline, shape)
                .background(MaterialTheme.colorScheme.background)
                .clearAndSetSemantics { contentDescription = "$title. $words" }
                .padding(Space.md),
    ) { content() }
}
