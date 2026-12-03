package xyz.cocuylabs.nonno.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

private val KeyHeight = 72.dp

@Composable
fun PinScreen(
    state: PinUiState,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onConfirm: () -> Unit,
    onUnlocked: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.unlocked) {
        if (state.unlocked) onUnlocked()
    }
    val progress = stringResource(R.string.pin_digits_entered, state.digits.length, PIN_LENGTH)

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedButton(onClick = onBack, modifier = Modifier.heightIn(min = MinTouchTarget)) {
                Text(stringResource(R.string.back), style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = stringResource(R.string.pin_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.pin_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Text(
                text = "●".repeat(state.digits.length) + "○".repeat(PIN_LENGTH - state.digits.length),
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = progress },
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (state.wrongPin) stringResource(R.string.pin_wrong) else "",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
                textAlign = TextAlign.Center,
            )
            listOf("123", "456", "789").forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { digit -> DigitKey(digit, onDigit, Modifier.weight(1f)) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f).heightIn(min = KeyHeight)) {
                    Text(
                        stringResource(R.string.pin_delete),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                DigitKey('0', onDigit, Modifier.weight(1f))
                Button(onClick = onConfirm, modifier = Modifier.weight(1f).heightIn(min = KeyHeight)) {
                    Text(
                        stringResource(R.string.pin_confirm),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DigitKey(
    digit: Char,
    onDigit: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.pin_digit_label, digit.toString())
    OutlinedButton(
        onClick = { onDigit(digit) },
        modifier = modifier.heightIn(min = KeyHeight).semantics { contentDescription = label },
    ) {
        Text(digit.toString(), style = MaterialTheme.typography.headlineMedium)
    }
}
