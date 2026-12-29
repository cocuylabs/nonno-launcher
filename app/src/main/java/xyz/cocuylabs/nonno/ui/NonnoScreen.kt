package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

/** SCREEN is cream or night. PAGE is the settings page: the cream container behind cream cards (plan 019). */
enum class ScreenGround { SCREEN, PAGE }

@Composable
fun NonnoScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    ground: ScreenGround = ScreenGround.SCREEN,
    content: @Composable ColumnScope.() -> Unit,
) {
    val color =
        if (ground ==
            ScreenGround.PAGE
        ) {
            LocalNonnoSurfaces.current.page
        } else {
            MaterialTheme.colorScheme.background
        }
    Surface(modifier = modifier.fillMaxSize(), color = color) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = Space.edge),
        ) {
            if (onBack != null) BackButton(onBack, Modifier.padding(top = Space.md))
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = if (onBack == null) Space.md else 0.dp, bottom = Space.md),
                verticalArrangement = Arrangement.spacedBy(Space.md),
                content = content,
            )
        }
    }
}

@Composable
fun NonnoForm(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    bottom: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = Space.edge),
        ) {
            if (onBack != null) BackButton(onBack, Modifier.padding(top = Space.md))
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = if (onBack == null) Space.md else 0.dp, bottom = Space.md),
                verticalArrangement = Arrangement.spacedBy(Space.md),
                content = content,
            )
            Column(modifier = Modifier.padding(bottom = Space.md)) { bottom() }
        }
    }
}

@Composable
fun BackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = guarded(onBack),
        modifier = modifier.padding(bottom = Space.md).heightIn(min = MinTouchTarget),
        shape = RoundedCornerShape(percent = 50),
        border = outlineBorder(),
        contentPadding = PaddingValues(start = Space.sm, end = 20.dp, top = Space.xs, bottom = Space.xs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Chevron(facing = ChevronFacing.LEFT, size = Space.lg)
            ButtonLabel(stringResource(R.string.back), fillWidth = false)
        }
    }
}

/**
 * Centered. A long label wraps between words into balanced lines, so the last word is not left
 * alone and nothing is cut off with an ellipsis at large text sizes or in longer languages.
 */
@Composable
fun ButtonLabel(
    text: String,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = text,
        modifier = if (fillWidth) modifier.fillMaxWidth() else modifier,
        style = NonnoType.button.copy(hyphens = Hyphens.None, lineBreak = LineBreak.Heading),
        textAlign = textAlign,
    )
}

val ButtonContentPadding = PaddingValues(horizontal = Space.sm, vertical = Space.xs)

private const val DISABLED_BORDER_ALPHA = 0.12f

/** Material's outlined border is 1 dp; every other edge in Nonno uses the Stroke token. */
@Composable
fun outlineBorder(
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.outline,
): BorderStroke =
    BorderStroke(
        Stroke,
        if (enabled) color else MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_BORDER_ALPHA),
    )

@Composable
fun WideButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    danger: Boolean = false,
    enabled: Boolean = true,
    // The action green: only for placing a call, like the Phone button.
    action: Boolean = false,
) {
    val colors =
        when {
            danger -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                )
            }

            action -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                )
            }

            else -> {
                ButtonDefaults.buttonColors()
            }
        }
    val buttonModifier = modifier.fillMaxWidth().heightIn(min = MinTouchTarget)
    if (filled) {
        Button(
            onClick = guarded(onClick),
            modifier = buttonModifier,
            enabled = enabled,
            shape = RoundedCornerShape(Radius.card),
            colors = colors,
            contentPadding = ButtonContentPadding,
        ) {
            ButtonLabel(label)
        }
    } else {
        OutlinedButton(
            onClick = guarded(onClick),
            modifier = buttonModifier,
            enabled = enabled,
            shape = RoundedCornerShape(Radius.card),
            colors =
                if (danger) {
                    ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.outlinedButtonColors()
                },
            border =
                if (danger) {
                    outlineBorder(enabled, MaterialTheme.colorScheme.error)
                } else {
                    outlineBorder(enabled)
                },
            contentPadding = ButtonContentPadding,
        ) {
            ButtonLabel(label)
        }
    }
}
