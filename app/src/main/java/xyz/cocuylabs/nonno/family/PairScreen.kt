package xyz.cocuylabs.nonno.family

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.PaperCode
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType

@Composable
internal fun PairScreen(
    state: PairUiState,
    onAgree: () -> Unit,
    onNumberChange: (String) -> Unit,
    onNumberContinue: () -> Unit,
    onFinishedShowing: () -> Unit,
    onEnterChange: (String) -> Unit,
    onEnterContinue: () -> Unit,
    onNewApprovalCode: () -> Unit,
    onCheckChange: (String) -> Unit,
    onCheck: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.done) {
        if (state.done) onDone()
    }
    when (val step = state.step) {
        PairStep.Consent -> {
            ConsentStep(onAgree, onBack, modifier)
        }

        is PairStep.HelperNumber -> {
            NumberStep(
                step,
                onNumberChange,
                onNumberContinue,
                onBack,
                modifier,
                R.string.pair_number_title,
                R.string.pair_number_hint,
            )
        }

        is PairStep.ShowCode -> {
            ShowStep(step, onFinishedShowing, onBack, modifier)
        }

        is PairStep.EnterCode -> {
            EnterStep(step, onEnterChange, onEnterContinue, onBack, modifier)
        }

        is PairStep.Approval -> {
            ApprovalStep(step, onNewApprovalCode, onBack, modifier)
        }

        is PairStep.Check -> {
            CheckStep(step, onCheckChange, onCheck, onBack, modifier)
        }
    }
}

@Composable
private fun ConsentStep(
    onAgree: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { WideButton(stringResource(R.string.pair_consent_agree), onAgree) },
    ) {
        ScreenHeader(
            stringResource(R.string.pair_consent_title),
            eyebrow = stringResource(R.string.pair_step, 1),
        )
        Text(stringResource(R.string.pair_consent_body), style = NonnoType.body)
        DisclaimerNote(stringResource(R.string.pair_consent_note))
    }
}

@Composable
private fun NumberStep(
    step: PairStep.HelperNumber,
    onChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
    titleRes: Int,
    hintRes: Int,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { WideButton(stringResource(R.string.pin_confirm), onContinue) },
    ) {
        ScreenHeader(stringResource(titleRes), eyebrow = stringResource(R.string.pair_step, 2))
        Text(stringResource(hintRes), style = NonnoType.help)
        OutlinedTextField(
            value = step.raw,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = NonnoType.body,
            isError = step.invalid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
        )
        if (step.invalid) {
            Text(
                stringResource(R.string.pair_number_invalid),
                style = NonnoType.body,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ShowStep(
    step: PairStep.ShowCode,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    val spoken = step.lines.joinToString(" ")
    val qr = remember(step.payload) { pairingQr(step.payload) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { WideButton(stringResource(R.string.pair_show_done), onDone) },
    ) {
        ScreenHeader(
            stringResource(R.string.pair_show_title),
            eyebrow = stringResource(R.string.pair_step, 3),
        )
        Text(stringResource(R.string.pair_show_hint), style = NonnoType.body)
        Image(
            bitmap = qr,
            contentDescription = stringResource(R.string.pair_qr_description),
            modifier = Modifier.size(Measure.qr).align(Alignment.CenterHorizontally),
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) { contentDescription = spoken },
        ) {
            step.lines.forEach { line ->
                Text(
                    text = line,
                    style = NonnoType.code,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EnterStep(
    step: PairStep.EnterCode,
    onChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { WideButton(stringResource(R.string.pair_enter_button), onContinue) },
    ) {
        ScreenHeader(stringResource(R.string.pair_enter_title))
        Text(stringResource(R.string.pair_enter_hint), style = NonnoType.body)
        OutlinedTextField(
            value = step.raw,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = NonnoType.code,
            isError = step.invalid,
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                ),
        )
        if (step.invalid) {
            Text(
                stringResource(R.string.pair_enter_invalid),
                style = NonnoType.body,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ApprovalStep(
    step: PairStep.Approval,
    onNewCode: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    val spoken = stringResource(R.string.pair_approval_code, step.code)
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.pair_approval_title))
        Text(stringResource(R.string.pair_approval_hint), style = NonnoType.body)
        PaperCode(value = step.code, groupSize = 3, label = spoken)
        WideButton(stringResource(R.string.pair_approval_new), onNewCode, filled = false)
    }
}

@Composable
private fun CheckStep(
    step: PairStep.Check,
    onChange: (String) -> Unit,
    onCheck: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = { WideButton(stringResource(R.string.pair_check_button), onCheck) },
    ) {
        ScreenHeader(stringResource(R.string.pair_check_title))
        Text(stringResource(R.string.pair_check_hint), style = NonnoType.body)
        OutlinedTextField(
            value = step.raw,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = NonnoType.code,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        when (step.result) {
            CheckResult.NONE -> {
            }

            CheckResult.VALID -> {
                InfoNote(
                    explanation = stringResource(R.string.pair_check_valid_body),
                    title = stringResource(R.string.pair_check_valid),
                )
            }

            CheckResult.INVALID -> {
                DangerNote(
                    stringResource(R.string.pair_check_invalid_body),
                    title = stringResource(R.string.pair_check_invalid),
                )
            }

            CheckResult.UNPAIRED -> {
                DangerNote(stringResource(R.string.pair_check_unpaired))
            }
        }
    }
}

@Composable
internal fun ScreenTitle(text: String) {
    ScreenHeader(text)
}
