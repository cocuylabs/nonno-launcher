package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

@Composable
fun NonnoScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp),
        ) {
            if (onBack != null) BackButton(onBack, Modifier.padding(top = 16.dp))
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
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
                    .padding(horizontal = 20.dp),
        ) {
            if (onBack != null) BackButton(onBack, Modifier.padding(top = 16.dp))
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content,
            )
            Column(modifier = Modifier.padding(bottom = 16.dp)) { bottom() }
        }
    }
}

@Composable
fun BackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onBack,
        modifier = modifier.heightIn(min = MinTouchTarget),
        contentPadding = ButtonContentPadding,
    ) {
        ButtonLabel(stringResource(R.string.back), fillWidth = false)
    }
}

/** One line, centered. A label that wraps inside a button leaves the last word stranded. */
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
        style = MaterialTheme.typography.labelLarge.copy(hyphens = Hyphens.None),
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}

val ButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

@Composable
fun WideButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    danger: Boolean = false,
) {
    val colors =
        if (danger) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            )
        } else {
            ButtonDefaults.buttonColors()
        }
    val buttonModifier = modifier.fillMaxWidth().heightIn(min = MinTouchTarget)
    if (filled) {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            colors = colors,
            contentPadding = ButtonContentPadding,
        ) {
            ButtonLabel(label)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            contentPadding = ButtonContentPadding,
        ) {
            ButtonLabel(label)
        }
    }
}
