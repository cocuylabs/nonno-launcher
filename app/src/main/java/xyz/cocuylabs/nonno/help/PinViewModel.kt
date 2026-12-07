package xyz.cocuylabs.nonno.help

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.apps.AttemptGate

enum class PinStep {
    Choose,
    Confirm,
    ShowRecovery,
    Unlock,
    EnterRecovery,
}

enum class PinError {
    WrongPin,
    Mismatch,
    WrongRecovery,
    Locked,
}

data class PinUiState(
    val step: PinStep,
    val digits: String = "",
    val pendingPin: String = "",
    val error: PinError? = null,
    val recoveryCode: String? = null,
    val cameFromRecovery: Boolean = false,
    val replacing: Boolean = false,
    val done: Boolean = false,
    val lockedUntilMillis: Long = 0,
) {
    /** Avoid leaking the PIN or the recovery code into logs. */
    override fun toString(): String =
        "PinUiState(step=$step, digits=${digits.length}, pending=${pendingPin.length}, " +
            "error=$error, recovery=${recoveryCode?.length}, cameFromRecovery=$cameFromRecovery, " +
            "replacing=$replacing, done=$done, lockedUntil=$lockedUntilMillis)"
}

class PinViewModel(
    private val store: PinStore,
    replacing: Boolean,
    private val attempts: PinAttemptStore,
    private val recoveryAttempts: PinAttemptStore,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val _state =
        MutableStateFlow(
            PinUiState(
                step = if (store.hasPin() && !replacing) PinStep.Unlock else PinStep.Choose,
                replacing = replacing,
            ).let { it.withLock(gateFor(it.step).read(), clock()) },
        )
    val state: StateFlow<PinUiState> = _state.asStateFlow()

    fun onDigit(digit: Char) {
        if (!digit.isDigit()) return
        _state.updateValue { current ->
            val max = current.step.maxDigits() ?: return@updateValue current
            if (current.done || current.digits.length >= max) {
                current
            } else {
                current.copy(digits = current.digits + digit, error = current.lockedError())
            }
        }
    }

    fun onDelete() {
        _state.updateValue { current ->
            if (current.step.maxDigits() ==
                null
            ) {
                current
            } else {
                current.copy(digits = current.digits.dropLast(1), error = current.lockedError())
            }
        }
    }

    fun onConfirm() {
        val current = _state.value
        _state.value =
            when (current.step) {
                PinStep.Choose -> {
                    if (current.digits.length < PIN_LENGTH) {
                        current
                    } else {
                        current.copy(step = PinStep.Confirm, pendingPin = current.digits, digits = "", error = null)
                    }
                }

                PinStep.Confirm -> {
                    when {
                        current.digits.length < PIN_LENGTH -> {
                            current
                        }

                        current.digits == current.pendingPin -> {
                            current.copy(
                                step = PinStep.ShowRecovery,
                                recoveryCode = store.newRecoveryCode(),
                                digits = "",
                                error = null,
                            )
                        }

                        else -> {
                            current.copy(
                                step = PinStep.Choose,
                                digits = "",
                                pendingPin = "",
                                error = PinError.Mismatch,
                            )
                        }
                    }
                }

                PinStep.Unlock -> {
                    if (current.digits.length < PIN_LENGTH) {
                        current
                    } else {
                        guarded(current, attempts, store::verifyPin, PinError.WrongPin) {
                            current.copy(done = true, digits = "", error = null)
                        }
                    }
                }

                PinStep.EnterRecovery -> {
                    if (current.digits.length < RECOVERY_LENGTH) {
                        current
                    } else {
                        guarded(current, recoveryAttempts, store::verifyRecovery, PinError.WrongRecovery) {
                            attempts.write(attempts.read().succeeded())
                            current.copy(
                                step = PinStep.Choose,
                                digits = "",
                                error = null,
                                cameFromRecovery = true,
                                replacing = true,
                            )
                        }
                    }
                }

                PinStep.ShowRecovery -> {
                    current
                }
            }
    }

    /** Called when the wait has passed, so the screen stops saying it is locked. */
    fun onLockEnded() {
        _state.updateValue { it.withLock(gateFor(it.step).read(), clock()) }
    }

    private fun gateFor(step: PinStep): PinAttemptStore =
        when (step) {
            PinStep.EnterRecovery -> recoveryAttempts
            else -> attempts
        }

    private fun guarded(
        current: PinUiState,
        gates: PinAttemptStore,
        verify: (String) -> Boolean,
        wrong: PinError,
        onRight: () -> PinUiState,
    ): PinUiState {
        val now = clock()
        val gate = gates.read()
        if (gate.locked(now)) return current.copy(digits = "").withLock(gate, now)
        if (verify(current.digits)) {
            gates.write(gate.succeeded())
            return onRight()
        }
        val next = gate.failed(now)
        gates.write(next)
        return current.copy(digits = "", error = wrong).withLock(next, now)
    }

    fun onForgot() {
        _state.updateValue { current ->
            if (current.step != PinStep.Unlock) {
                current
            } else {
                current
                    .copy(step = PinStep.EnterRecovery, digits = "", error = null)
                    .withLock(recoveryAttempts.read(), clock())
            }
        }
    }

    /** Saves only after the recovery code has been shown. Returns false when navigation should leave. */
    fun onBack(): Boolean {
        val current = _state.value
        val next =
            when (current.step) {
                PinStep.Confirm -> {
                    current.copy(step = PinStep.Choose, digits = "", pendingPin = "", error = null)
                }

                PinStep.ShowRecovery -> {
                    current.copy(
                        step = PinStep.Choose,
                        digits = "",
                        pendingPin = "",
                        recoveryCode = null,
                        error = null,
                    )
                }

                PinStep.EnterRecovery -> {
                    current.copy(step = PinStep.Unlock, digits = "", error = null).withLock(attempts.read(), clock())
                }

                PinStep.Choose -> {
                    if (current.cameFromRecovery) {
                        current.copy(
                            step = PinStep.EnterRecovery,
                            digits = "",
                            error = null,
                            cameFromRecovery = false,
                            replacing = false,
                        )
                    } else {
                        null
                    }
                }

                PinStep.Unlock -> {
                    null
                }
            }
        if (next == null) return false
        _state.value = next
        return true
    }

    fun onRecoveryAcknowledged() {
        val current = _state.value
        val pin = current.pendingPin
        val code = current.recoveryCode ?: return
        if (current.step != PinStep.ShowRecovery || pin.length != PIN_LENGTH) return
        store.save(pin, code)
        _state.value = current.copy(done = true, pendingPin = "", digits = "")
    }

    fun onDoneHandled() {
        _state.updateValue { it.copy(done = false, digits = "", pendingPin = "", recoveryCode = null) }
    }

    private fun MutableStateFlow<PinUiState>.updateValue(transform: (PinUiState) -> PinUiState) {
        value = transform(value)
    }
}

private fun PinUiState.withLock(
    gate: AttemptGate,
    nowMillis: Long,
): PinUiState =
    when {
        gate.locked(nowMillis) -> copy(error = PinError.Locked, lockedUntilMillis = gate.lockedUntilMillis)
        error == PinError.Locked -> copy(error = null, lockedUntilMillis = 0)
        else -> copy(lockedUntilMillis = 0)
    }

/** Typing clears a wrong-PIN message, but the lock message stays until the wait is over. */
private fun PinUiState.lockedError(): PinError? = error.takeIf { it == PinError.Locked }

private fun PinStep.maxDigits(): Int? =
    when (this) {
        PinStep.Choose, PinStep.Confirm, PinStep.Unlock -> PIN_LENGTH
        PinStep.EnterRecovery -> RECOVERY_LENGTH
        PinStep.ShowRecovery -> null
    }
