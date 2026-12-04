package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.Elevation
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.StrokeSelected

enum class ChipState { ON, MISSING, UNAVAILABLE }

@Composable
internal fun ScreenHeader(
    text: String,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        style = NonnoType.title,
        modifier = Modifier.fillMaxWidth(),
        textAlign = textAlign,
    )
}

@Composable
internal fun OptionsSection(
    title: String,
    summary: String,
    expanded: Boolean,
    needsLook: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val stateText = stringResource(if (expanded) R.string.a11y_expanded else R.string.a11y_collapsed)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .clip(RoundedCornerShape(Radius.card))
                    .clickable(onClick = onClick, role = Role.Button)
                    .semantics { stateDescription = stateText }
                    .padding(horizontal = Space.md, vertical = Space.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            Chevron(expanded = expanded)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                Text(title, style = NonnoType.label.copy(hyphens = Hyphens.None))
                Text(
                    summary,
                    style = NonnoType.help.copy(hyphens = Hyphens.None),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (needsLook) {
                    Text(
                        stringResource(R.string.options_needs_look),
                        style = NonnoType.help.copy(hyphens = Hyphens.None),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        if (expanded) {
            OptionGroup(content = content)
        }
    }
}

@Composable
internal fun OptionGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val surfaces = LocalNonnoSurfaces.current
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .drawBehind {
                    val brush =
                        if (surfaces.groupFlat) {
                            SolidColor(surfaces.groupTop)
                        } else {
                            Brush.verticalGradient(listOf(surfaces.groupTop, surfaces.groupBottom))
                        }
                    drawRect(brush)
                }.padding(Space.md),
        verticalArrangement = Arrangement.spacedBy(Space.sm),
        content = content,
    )
}

@Composable
internal fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = Space.sm),
            verticalArrangement = Arrangement.spacedBy(Space.xxs),
        ) {
            Text(title, style = NonnoType.label.copy(hyphens = Hyphens.None))
            if (body != null) {
                Text(
                    body,
                    style = NonnoType.help.copy(hyphens = Hyphens.None),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.heightIn(min = MinTouchTarget).widthIn(min = MinTouchTarget),
        )
    }
}

@Composable
internal fun ChoiceCards(
    choices: List<ChoiceCard>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        choices.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Space.sm),
            ) {
                row.forEach { choice ->
                    ChoiceCardView(choice, Modifier.weight(1f))
                }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

internal data class ChoiceCard(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val drawing: @Composable () -> Unit = {},
)

@Composable
private fun ChoiceCardView(
    choice: ChoiceCard,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    val shape = RoundedCornerShape(Radius.card)
    val border = if (choice.selected) StrokeSelected else Stroke
    val color = if (choice.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(
        modifier =
            modifier
                .heightIn(min = MinTouchTarget)
                .clip(shape)
                .background(if (choice.selected) surfaces.selected else Color.Transparent)
                .border(width = border, color = color, shape = shape)
                .selectable(selected = choice.selected, role = Role.RadioButton, onClick = choice.onClick)
                .padding(Space.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        choice.drawing()
        Text(
            choice.label,
            style = NonnoType.body.copy(hyphens = Hyphens.None),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ValueRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .clickable(onClick = onClick, role = Role.Button),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = NonnoType.label.copy(hyphens = Hyphens.None))
            Text(
                value,
                style = NonnoType.help.copy(hyphens = Hyphens.None),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Chevron(expanded = false)
    }
}

@Composable
internal fun ActionRow(
    label: String,
    onClick: () -> Unit,
) {
    WideButton(label = label, onClick = onClick, filled = false)
}

@Composable
internal fun InfoNote(
    explanation: String,
    modifier: Modifier = Modifier,
    example: String? = null,
    limit: String? = null,
) {
    val surfaces = LocalNonnoSurfaces.current
    NoteBlock(surfaces.info, modifier) {
        NoteLine(explanation, surfaces.onInfo)
        if (example != null) NoteLine(stringResource(R.string.example_prefix, example), surfaces.onInfo)
        if (limit != null) NoteLine(limit, surfaces.onInfo)
    }
}

@Composable
internal fun DisclaimerNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    NoteBlock(surfaces.warning, modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.sm), verticalAlignment = Alignment.Top) {
            Mark("!")
            NoteLine(text, surfaces.onWarning)
        }
    }
}

@Composable
internal fun DangerAction(
    label: String,
    onClick: () -> Unit,
) {
    WideButton(label = label, onClick = onClick, danger = true)
}

@Composable
internal fun StatusChip(
    state: ChipState,
    modifier: Modifier = Modifier,
) {
    val label =
        stringResource(
            when (state) {
                ChipState.ON -> R.string.status_on
                ChipState.MISSING -> R.string.status_missing
                ChipState.UNAVAILABLE -> R.string.status_unavailable
            },
        )
    val surfaces = LocalNonnoSurfaces.current
    Text(
        label,
        modifier =
            modifier
                .clip(RoundedCornerShape(Radius.field))
                .background(if (state == ChipState.MISSING) surfaces.warning else surfaces.info)
                .padding(horizontal = Space.sm, vertical = Space.xxs),
        style = NonnoType.help.copy(hyphens = Hyphens.None),
        color = if (state == ChipState.MISSING) surfaces.onWarning else surfaces.onInfo,
    )
}

@Composable
internal fun RaisedDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val surfaces = LocalNonnoSurfaces.current
    val dark = surfaces.groupFlat
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radius.card),
        color = surfaces.raised,
        contentColor = surfaces.onRaised,
        shadowElevation = if (dark) Elevation.flat else Elevation.raised,
        tonalElevation = Elevation.flat,
        content = content,
    )
}

@Composable
private fun NoteBlock(
    background: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.field))
                .background(background)
                .padding(Space.md),
        verticalArrangement = Arrangement.spacedBy(Space.xs),
        content = content,
    )
}

@Composable
private fun NoteLine(
    text: String,
    color: Color,
) {
    Text(
        text,
        style = NonnoType.help.copy(hyphens = Hyphens.None),
        color = color,
    )
}

@Composable
private fun Mark(glyph: String) {
    val surfaces = LocalNonnoSurfaces.current
    Box(
        modifier =
            Modifier
                .size(
                    Space.xl,
                ).background(surfaces.warning, CircleShape)
                .border(Stroke, surfaces.onWarning, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, style = NonnoType.label, color = surfaces.onWarning)
    }
}

@Composable
private fun Chevron(
    expanded: Boolean,
    size: Dp = Space.lg,
) {
    val color = MaterialTheme.colorScheme.onSurface
    Box(
        modifier =
            Modifier.size(size).drawBehind {
                val spread = size.toPx() * 0.22f
                val mid = Offset(this.size.width / 2f, this.size.height / 2f)
                val stroke = Stroke.toPx()
                if (expanded) {
                    drawLine(
                        color,
                        Offset(mid.x - spread, mid.y - spread / 2f),
                        Offset(mid.x, mid.y + spread / 2f),
                        stroke,
                    )
                    drawLine(
                        color,
                        Offset(mid.x, mid.y + spread / 2f),
                        Offset(mid.x + spread, mid.y - spread / 2f),
                        stroke,
                    )
                } else {
                    drawLine(
                        color,
                        Offset(mid.x - spread / 2f, mid.y - spread),
                        Offset(mid.x + spread / 2f, mid.y),
                        stroke,
                    )
                    drawLine(
                        color,
                        Offset(mid.x + spread / 2f, mid.y),
                        Offset(mid.x - spread / 2f, mid.y + spread),
                        stroke,
                    )
                }
            },
    )
}
