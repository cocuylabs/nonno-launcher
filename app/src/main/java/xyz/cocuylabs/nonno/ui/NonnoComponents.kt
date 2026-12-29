package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.Elevation
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Navy
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke
import xyz.cocuylabs.nonno.ui.theme.StrokeSelected
import xyz.cocuylabs.nonno.ui.theme.Warning
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke

enum class ChipState { ON, MISSING, UNAVAILABLE, WAITING, NEUTRAL }

enum class NoteTone { INFO, WARN, DANGER }

enum class NoteSize { REGULAR, LARGE }

enum class SheetKind { SHEET, DIALOG }

@Composable
internal fun ScreenHeader(
    text: String,
    textAlign: TextAlign = TextAlign.Start,
    eyebrow: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
        if (eyebrow != null) {
            Text(
                text = eyebrow,
                style = NonnoType.help.copy(hyphens = Hyphens.None),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = textAlign,
            )
        }
        Text(
            text = text,
            style = NonnoType.title,
            modifier = Modifier.fillMaxWidth(),
            textAlign = textAlign,
        )
    }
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
    val shape = RoundedCornerShape(Radius.card)
    val lookColor = MaterialTheme.colorScheme.error
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .clip(shape)
                    .background(if (expanded) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                    .then(
                        if (needsLook) {
                            Modifier.border(Stroke, lookColor, shape)
                        } else {
                            Modifier
                        },
                    ).clickable(onClick = guarded(onClick), role = Role.Button)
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
                        style = NonnoType.help.copy(hyphens = Hyphens.None, fontWeight = FontWeight.Bold),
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
                .background(surfaces.card)
                .padding(Space.md),
        verticalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        CompositionLocalProvider(LocalInCard provides true) { content() }
    }
}

/** True inside a card ([OptionGroup]): a note there pads less, so the card's padding and its own do not add up. */
internal val LocalInCard = staticCompositionLocalOf { false }

@Composable
internal fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    enabled: Boolean = true,
) {
    val stateWord = stringResource(if (checked) R.string.switch_state_on else R.string.switch_state_off)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = guardedToggle(onCheckedChange),
                ).semantics { stateDescription = stateWord },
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                modifier = Modifier.heightIn(min = MinTouchTarget).widthIn(min = MinTouchTarget),
            )
            Text(
                stateWord,
                style = NonnoType.help.copy(hyphens = Hyphens.None),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ChoiceCards(
    choices: List<ChoiceCard>,
    modifier: Modifier = Modifier,
    // One full-width band per choice: labels and hints read whole at large text sizes.
    columns: Int = 1,
) {
    val width = columns.coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        choices.chunked(width).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Space.sm),
            ) {
                row.forEach { choice ->
                    ChoiceCardView(choice, Modifier.weight(1f))
                }
                repeat(width - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

internal data class ChoiceCard(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val hint: String? = null,
    val drawing: @Composable () -> Unit = {},
    /** Off when the choice cannot work on this phone right now. The hint says why, so color is not the only signal. */
    val enabled: Boolean = true,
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
                .selectable(
                    selected = choice.selected,
                    enabled = choice.enabled,
                    role = Role.RadioButton,
                    onClick = guarded(choice.onClick),
                ).padding(Space.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        Column(
            modifier = Modifier.graphicsLayer { alpha = if (choice.enabled) 1f else DISABLED_ALPHA },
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
        if (choice.hint != null) {
            Text(
                choice.hint,
                style = NonnoType.help.copy(hyphens = Hyphens.None),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun ValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    chip: ChipState? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(onClick = guarded(onClick), role = Role.Button)
                    } else {
                        Modifier
                    },
                ),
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
            if (chip != null) {
                StatusChip(chip)
            }
        }
        if (onClick != null) {
            Chevron(expanded = false)
        }
    }
}

@Composable
internal fun ActionRow(
    label: String,
    onClick: () -> Unit,
) {
    WideButton(label = label, onClick = onClick, filled = false)
}

/** False on a settings page until the helper taps "More about this": notes then show one line each. */
internal val LocalNoteDetails = compositionLocalOf { true }

@Composable
internal fun InfoNote(
    explanation: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    example: String? = null,
    limit: String? = null,
    size: NoteSize = NoteSize.REGULAR,
    short: String? = null,
) {
    val details = LocalNoteDetails.current
    Note(
        tone = NoteTone.INFO,
        modifier = modifier,
        title = title,
        body = if (details || short == null) explanation else short,
        example = example.takeIf { details },
        limit = limit.takeIf { details },
        size = size,
    )
}

@Composable
internal fun DisclaimerNote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    size: NoteSize = NoteSize.REGULAR,
) {
    Note(
        tone = NoteTone.WARN,
        modifier = modifier,
        title = title,
        body = text,
        size = size,
    )
}

@Composable
internal fun DangerNote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    size: NoteSize = NoteSize.REGULAR,
) {
    Note(
        tone = NoteTone.DANGER,
        modifier = modifier,
        title = title,
        body = text,
        size = size,
    )
}

@Composable
internal fun Note(
    tone: NoteTone,
    modifier: Modifier = Modifier,
    title: String? = null,
    body: String? = null,
    example: String? = null,
    limit: String? = null,
    size: NoteSize = NoteSize.REGULAR,
) {
    val surfaces = LocalNonnoSurfaces.current
    val background =
        when (tone) {
            NoteTone.INFO -> surfaces.info
            NoteTone.WARN -> surfaces.warning
            NoteTone.DANGER -> surfaces.danger
        }
    val foreground =
        when (tone) {
            NoteTone.INFO -> surfaces.onInfo
            NoteTone.WARN -> surfaces.onWarning
            NoteTone.DANGER -> surfaces.onDanger
        }
    val large = size == NoteSize.LARGE
    val textStyle = (if (large) NonnoType.body else NonnoType.help).copy(hyphens = Hyphens.None)
    val marked = tone != NoteTone.INFO
    val padding =
        when {
            LocalInCard.current -> Space.sm
            large -> 20.dp
            else -> Space.md
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (large) Radius.card else Radius.field))
                .background(background)
                .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
        verticalAlignment = Alignment.Top,
    ) {
        // With a title the mark rides on its line, so the text below runs the note's full width (JC, 2026-12-29).
        if (marked && title == null) NoteMark(warn = tone == NoteTone.WARN)
        Column(verticalArrangement = Arrangement.spacedBy(Space.xs), modifier = Modifier.weight(1f)) {
            if (title != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Space.xs),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (marked) NoteMark(warn = tone == NoteTone.WARN)
                    Text(title, style = textStyle.copy(fontWeight = FontWeight.Bold), color = foreground)
                }
            }
            if (body != null) {
                Text(body, style = textStyle, color = foreground)
            }
            if (example != null) {
                Text(stringResource(R.string.example_prefix, example), style = textStyle, color = foreground)
            }
            if (limit != null) {
                Text(limit, style = textStyle.copy(fontWeight = FontWeight.SemiBold), color = foreground)
            }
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
    label: String? = null,
) {
    val text =
        label
            ?: stringResource(
                when (state) {
                    ChipState.ON -> R.string.status_on
                    ChipState.MISSING -> R.string.status_missing
                    ChipState.UNAVAILABLE -> R.string.status_unavailable
                    ChipState.WAITING -> R.string.status_waiting
                    ChipState.NEUTRAL -> R.string.status_on
                },
            )
    val surfaces = LocalNonnoSurfaces.current
    val marked = state == ChipState.MISSING || state == ChipState.WAITING
    val background =
        when (state) {
            ChipState.ON -> surfaces.info
            ChipState.MISSING, ChipState.WAITING -> surfaces.warning
            ChipState.UNAVAILABLE -> Color.Transparent
            ChipState.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
        }
    val foreground =
        when (state) {
            ChipState.ON -> surfaces.onInfo
            ChipState.MISSING, ChipState.WAITING -> surfaces.onWarning
            ChipState.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
            ChipState.NEUTRAL -> MaterialTheme.colorScheme.onSurface
        }
    val shape = RoundedCornerShape(Radius.field)
    Row(
        modifier =
            modifier
                .clip(shape)
                .background(background)
                .then(
                    when (state) {
                        ChipState.MISSING, ChipState.WAITING -> {
                            Modifier.border(Stroke, Warning, shape)
                        }

                        ChipState.UNAVAILABLE -> {
                            Modifier.dashedBorder(
                                Stroke,
                                MaterialTheme.colorScheme.outline,
                                Radius.field,
                            )
                        }

                        else -> {
                            Modifier
                        }
                    },
                ).padding(horizontal = Space.sm, vertical = Space.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.xxs),
    ) {
        if (marked) {
            Text("!", style = NonnoType.help.copy(fontWeight = FontWeight.Bold), color = foreground)
        }
        Text(
            text,
            style =
                NonnoType.help.copy(
                    hyphens = Hyphens.None,
                    fontWeight = FontWeight.SemiBold,
                    lineBreak = LineBreak.Heading,
                ),
            color = foreground,
        )
    }
}

@Composable
internal fun RaisedDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val surfaces = LocalNonnoSurfaces.current
    val dark = surfaces.dark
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
private fun NoteMark(warn: Boolean) {
    val fill = if (warn) Warning else MaterialTheme.colorScheme.error
    val ink = if (warn) Navy else MaterialTheme.colorScheme.onError
    Box(
        modifier =
            Modifier
                .size(Measure.mark)
                .clearAndSetSemantics {}
                .background(fill, CircleShape)
                .then(if (warn) Modifier.border(Stroke, Navy, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text("!", style = NonnoType.help.copy(fontWeight = FontWeight.Bold), color = ink)
    }
}

internal enum class ChevronFacing { RIGHT, DOWN, LEFT }

@Composable
internal fun Chevron(
    expanded: Boolean,
    size: Dp = Space.lg,
) {
    Chevron(facing = if (expanded) ChevronFacing.DOWN else ChevronFacing.RIGHT, size = size)
}

@Composable
internal fun Chevron(
    facing: ChevronFacing,
    size: Dp = Space.lg,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Box(
        modifier =
            Modifier.size(size).drawBehind {
                val spread = size.toPx() * 0.22f
                val mid = Offset(this.size.width / 2f, this.size.height / 2f)
                val stroke = Stroke.toPx()
                val expanded = facing == ChevronFacing.DOWN
                val left = facing == ChevronFacing.LEFT
                if (left) {
                    drawLine(
                        color,
                        Offset(mid.x + spread / 2f, mid.y - spread),
                        Offset(mid.x - spread / 2f, mid.y),
                        stroke,
                    )
                    drawLine(
                        color,
                        Offset(mid.x - spread / 2f, mid.y),
                        Offset(mid.x + spread / 2f, mid.y + spread),
                        stroke,
                    )
                } else if (expanded) {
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

internal fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    radius: Dp,
): Modifier =
    this.drawBehind {
        val strokePx = width.toPx()
        val inset = strokePx / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(this.size.width - strokePx, this.size.height - strokePx),
            cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
            style =
                DrawStroke(
                    width = strokePx,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                ),
        )
    }

@Composable
internal fun PinMask(
    length: Int,
    filled: Int,
    error: Boolean,
    modifier: Modifier = Modifier,
) {
    val spoken = stringResource(R.string.pin_digits_entered, filled.coerceIn(0, length), length)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { contentDescription = spoken },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        (0 until length).chunked(4).forEach { indexes ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.md)) {
                indexes.forEach { index ->
                    val on = index < filled
                    val borderColor =
                        when {
                            error -> MaterialTheme.colorScheme.error
                            on -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.outline
                        }
                    Box(
                        modifier =
                            Modifier
                                .size(Measure.touch)
                                .clearAndSetSemantics {}
                                .clip(RoundedCornerShape(Radius.field))
                                .background(if (on) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(Stroke, borderColor, RoundedCornerShape(Radius.field)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(20.dp)
                                    .then(
                                        if (on) {
                                            Modifier.background(MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier.dashedBorder(Stroke, MaterialTheme.colorScheme.outline, 10.dp)
                                        },
                                    ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PaperCode(
    value: String,
    groupSize: Int,
    modifier: Modifier = Modifier,
    label: String? = null,
    framed: Boolean = true,
) {
    val clean = value.filter { !it.isWhitespace() }
    val spoken = listOfNotNull(label, clean.toList().joinToString(" ")).joinToString(": ")
    val surfaces = LocalNonnoSurfaces.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { contentDescription = spoken }
                .then(
                    if (framed) {
                        Modifier
                            .clip(RoundedCornerShape(Radius.card))
                            .background(surfaces.raised)
                            .dashedBorder(Stroke, MaterialTheme.colorScheme.outline, Radius.card)
                            .padding(horizontal = Space.md, vertical = 20.dp)
                    } else {
                        Modifier
                    },
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        if (label != null) {
            Text(
                label,
                modifier = Modifier.clearAndSetSemantics {},
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        clean.chunked(groupSize).filter { it.isNotEmpty() }.forEach { group ->
            Text(
                group,
                modifier = Modifier.clearAndSetSemantics {},
                style = NonnoType.code,
                color = surfaces.onRaised,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun NonnoSheet(
    title: String,
    onClose: () -> Unit,
    closeLabel: String,
    kind: SheetKind = SheetKind.SHEET,
    closeOnScrim: Boolean = kind == SheetKind.SHEET,
    actions: @Composable ColumnScope.() -> Unit = {},
    body: @Composable ColumnScope.() -> Unit,
) {
    if (kind == SheetKind.DIALOG) {
        Dialog(
            onDismissRequest = { if (closeOnScrim) onClose() },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(Modifier.fillMaxSize().padding(Space.lg), contentAlignment = Alignment.Center) {
                SheetPanel(title, onClose, closeLabel, showHandle = false, actions, body)
            }
        }
        return
    }
    Box(Modifier.fillMaxSize().zIndex(4f)) {
        val source = remember { MutableInteractionSource() }
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = closeOnScrim,
                    onClick = guarded(onClose),
                ),
        )
        SheetPanel(
            title = title,
            onClose = onClose,
            closeLabel = closeLabel,
            showHandle = true,
            actions = actions,
            body = body,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun SheetPanel(
    title: String,
    onClose: () -> Unit,
    closeLabel: String,
    showHandle: Boolean,
    actions: @Composable ColumnScope.() -> Unit,
    body: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    val shape =
        if (showHandle) {
            RoundedCornerShape(topStart = Radius.card, topEnd = Radius.card)
        } else {
            RoundedCornerShape(Radius.card)
        }
    val panelClicks = remember { MutableInteractionSource() }
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(interactionSource = panelClicks, indication = null, onClick = {}),
        shape = shape,
        color = surfaces.raised,
        contentColor = surfaces.onRaised,
        shadowElevation = if (surfaces.dark) Elevation.flat else Elevation.raised,
    ) {
        Column(
            Modifier.padding(horizontal = Space.lg, vertical = Space.lg),
            verticalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            if (showHandle) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 40.dp, height = Space.xxs)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape),
                )
            }
            Text(title, style = NonnoType.title)
            Column(verticalArrangement = Arrangement.spacedBy(Space.sm), content = body)
            Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                actions()
                WideButton(closeLabel, onClose, filled = false)
            }
        }
    }
}

private const val DISABLED_ALPHA = 0.45f

/**
 * Removing asks once more before it happens (rule 8). The first tap only opens the question; «Sí, quitar»
 * removes and «No» closes it.
 */
@Composable
internal fun ConfirmRemove(
    label: String,
    question: String,
    onConfirm: () -> Unit,
) {
    var asking by rememberSaveable(label) { mutableStateOf(false) }
    if (!asking) {
        DangerAction(label) { asking = true }
        return
    }
    DangerNote(question)
    DangerAction(stringResource(R.string.remove_yes), onConfirm)
    WideButton(stringResource(R.string.remove_no), { asking = false }, filled = false)
}
