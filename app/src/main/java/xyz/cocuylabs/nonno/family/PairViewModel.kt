package xyz.cocuylabs.nonno.family

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal enum class PairMode { HOME, HELPER, SHOW, APPROVAL, CHECK }

internal enum class CheckResult { NONE, VALID, INVALID, UNPAIRED }

internal sealed interface PairStep {
    data object Consent : PairStep

    data class HelperNumber(
        val raw: String,
        val invalid: Boolean,
    ) : PairStep

    data class ShowCode(
        val lines: List<String>,
        val payload: String,
    ) : PairStep

    data class EnterCode(
        val raw: String,
        val invalid: Boolean,
    ) : PairStep

    data class Approval(
        val code: String,
    ) : PairStep

    data class Check(
        val raw: String,
        val result: CheckResult,
    ) : PairStep
}

internal data class PairUiState(
    val step: PairStep,
    val done: Boolean = false,
) {
    override fun toString(): String = "PairUiState(step=${step::class.simpleName}, done=$done)"
}

internal class PairViewModel(
    private val store: PairingStore,
    private val mode: PairMode,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val newSecret: () -> String = { PairingPayload.newSecret() },
    private val numberRegion: () -> String = { HelperNumbers.DEFAULT_REGION },
) : ViewModel() {
    private val _state = MutableStateFlow(initial())
    val state: StateFlow<PairUiState> = _state.asStateFlow()

    fun onAgree() {
        if (_state.value.step !is PairStep.Consent) return
        _state.update { it.copy(step = PairStep.HelperNumber("", invalid = false)) }
    }

    fun onNumberChange(raw: String) {
        val step = _state.value.step as? PairStep.HelperNumber ?: return
        _state.update { it.copy(step = step.copy(raw = raw, invalid = false)) }
    }

    fun onNumberContinue() {
        val step = _state.value.step as? PairStep.HelperNumber ?: return
        val e164 = HelperNumbers.toE164(step.raw, numberRegion())
        if (e164 == null) {
            _state.update { it.copy(step = step.copy(invalid = true)) }
            return
        }
        val secret = newSecret()
        store.save(PairingRecord(PhoneRole.HOME, secret, e164))
        _state.update { it.copy(step = show(secret)) }
    }

    fun onFinishedShowing() {
        if (_state.value.step is PairStep.ShowCode) _state.update { it.copy(done = true) }
    }

    fun onEnterChange(raw: String) {
        val step = _state.value.step as? PairStep.EnterCode ?: return
        _state.update { it.copy(step = step.copy(raw = raw.uppercase(), invalid = false)) }
    }

    fun onEnterContinue() {
        val step = _state.value.step as? PairStep.EnterCode ?: return
        val secret = PairingPayload.parse(step.raw)
        if (secret == null) {
            _state.update { it.copy(step = step.copy(invalid = true)) }
            return
        }
        store.save(PairingRecord(PhoneRole.HELPER, secret, helperE164 = null))
        _state.update { it.copy(step = PairStep.Approval(ApprovalCodes.code(secret, clock()))) }
    }

    fun onNewApprovalCode() {
        val secret = store.record()?.secret ?: return
        _state.update { it.copy(step = PairStep.Approval(ApprovalCodes.code(secret, clock()))) }
    }

    fun onCheckChange(raw: String) {
        val step = _state.value.step as? PairStep.Check ?: return
        val digits = raw.filter { it.isDigit() }.take(ApprovalCodes.LENGTH)
        _state.update { it.copy(step = step.copy(raw = digits, result = CheckResult.NONE)) }
    }

    fun onCheck() {
        val step = _state.value.step as? PairStep.Check ?: return
        val secret = store.record()?.secret
        if (secret == null) {
            _state.update { it.copy(step = step.copy(result = CheckResult.UNPAIRED)) }
            return
        }
        val result = if (ApprovalCodes.matches(secret, step.raw, clock())) CheckResult.VALID else CheckResult.INVALID
        _state.update { it.copy(step = step.copy(result = result)) }
    }

    /** Returns true when Back stays inside this flow. */
    fun onBack(): Boolean {
        if (_state.value.step is PairStep.HelperNumber) {
            _state.update { it.copy(step = PairStep.Consent) }
            return true
        }
        return false
    }

    override fun toString(): String = "PairViewModel(mode=$mode)"

    private fun initial(): PairUiState =
        when (mode) {
            PairMode.HOME -> {
                PairUiState(PairStep.Consent)
            }

            PairMode.HELPER -> {
                PairUiState(PairStep.EnterCode("", invalid = false))
            }

            PairMode.SHOW -> {
                val record = store.record()
                if (record?.role == PhoneRole.HOME) PairUiState(show(record.secret)) else PairUiState(PairStep.Consent)
            }

            PairMode.APPROVAL -> {
                val record = store.record()
                if (record == null) {
                    PairUiState(PairStep.EnterCode("", invalid = false))
                } else {
                    PairUiState(PairStep.Approval(ApprovalCodes.code(record.secret, clock())))
                }
            }

            PairMode.CHECK -> {
                PairUiState(PairStep.Check("", CheckResult.NONE))
            }
        }

    private fun show(secret: String): PairStep.ShowCode =
        PairStep.ShowCode(Crockford.group(secret), PairingPayload.format(secret))
}
