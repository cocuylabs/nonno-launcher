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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ButtonContentPadding
import xyz.cocuylabs.nonno.ui.ButtonLabel
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

private val KeyHeight = 72.dp

@Composable
fun PinScreen(
    state: PinUiState,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onConfirm: () -> Unit,
    onForgot: () -> Unit,
    onRecoveryAcknowledged: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.done) {
        if (state.done) onDone()
    }
    val (titleRes, hintRes) = copyFor(state)

    val showRecovery = state.step == PinStep.ShowRecovery
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.heightIn(min = MinTouchTarget),
                    contentPadding = ButtonContentPadding,
                ) {
                    ButtonLabel(stringResource(R.string.back), fillWidth = false)
                }
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text =
                        if (state.step == PinStep.EnterRecovery) {
                            stringResource(hintRes, RECOVERY_LENGTH)
                        } else {
                            stringResource(hintRes)
                        },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                if (showRecovery) {
                    RecoveryCode(state.recoveryCode.orEmpty())
                } else {
                    DigitEntry(state, onDigit, onDelete)
                    if (state.step == PinStep.Unlock) {
                        OutlinedButton(
                            onClick = onForgot,
                            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                            contentPadding = ButtonContentPadding,
                        ) {
                            ButtonLabel(stringResource(R.string.pin_forgot))
                        }
                    }
                    if (state.step == PinStep.EnterRecovery) {
                        Text(
                            text = stringResource(R.string.pin_recovery_entry_lost),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            // Stays on screen at large font sizes, when the keypad itself has to scroll.
            Button(
                onClick = if (showRecovery) onRecoveryAcknowledged else onConfirm,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .heightIn(min = MinTouchTarget),
                contentPadding = ButtonContentPadding,
            ) {
                ButtonLabel(
                    stringResource(if (showRecovery) R.string.pin_recovery_ack else R.string.pin_confirm),
                )
            }
        }
    }
}

@Composable
private fun DigitEntry(
    state: PinUiState,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
) {
    val expected = if (state.step == PinStep.EnterRecovery) RECOVERY_LENGTH else PIN_LENGTH
    val progress = stringResource(R.string.pin_digits_entered, state.digits.length, expected)
    val maskStyle =
        if (expected > PIN_LENGTH) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall
    Text(
        text = "●".repeat(state.digits.length) + "○".repeat(expected - state.digits.length),
        style = maskStyle,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = progress },
        textAlign = TextAlign.Center,
    )
    Text(
        text =
            when (state.error) {
                PinError.WrongPin -> stringResource(R.string.pin_wrong)
                PinError.Mismatch -> stringResource(R.string.pin_mismatch)
                PinError.WrongRecovery -> stringResource(R.string.pin_recovery_wrong)
                null -> ""
            },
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
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.weight(1f).heightIn(min = KeyHeight),
            contentPadding = ButtonContentPadding,
        ) {
            ButtonLabel(stringResource(R.string.pin_delete))
        }
        DigitKey('0', onDigit, Modifier.weight(1f))
    }
}

@Composable
private fun RecoveryCode(code: String) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) { contentDescription = code },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(code.take(PIN_LENGTH), style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
        Text(code.drop(PIN_LENGTH), style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
    }
}

private fun copyFor(state: PinUiState): Pair<Int, Int> =
    when (state.step) {
        PinStep.Choose -> {
            if (state.replacing) {
                R.string.pin_change_title to R.string.pin_change_hint
            } else {
                R.string.pin_choose_title to R.string.pin_choose_hint
            }
        }

        PinStep.Confirm -> {
            R.string.pin_confirm_title to R.string.pin_confirm_hint
        }

        PinStep.ShowRecovery -> {
            R.string.pin_recovery_title to R.string.pin_recovery_hint
        }

        PinStep.Unlock -> {
            R.string.pin_title to R.string.pin_hint
        }

        PinStep.EnterRecovery -> {
            R.string.pin_recovery_entry_title to R.string.pin_recovery_entry_hint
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
