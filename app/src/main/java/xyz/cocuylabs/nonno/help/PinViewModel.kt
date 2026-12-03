package xyz.cocuylabs.nonno.help

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
) {
    /** Avoid leaking the PIN or the recovery code into logs. */
    override fun toString(): String =
        "PinUiState(step=$step, digits=${digits.length}, pending=${pendingPin.length}, " +
            "error=$error, recovery=${recoveryCode?.length}, cameFromRecovery=$cameFromRecovery, " +
            "replacing=$replacing, done=$done)"
}

class PinViewModel(
    private val store: PinStore,
    replacing: Boolean,
) : ViewModel() {
    private val _state =
        MutableStateFlow(
            PinUiState(
                step = if (store.hasPin() && !replacing) PinStep.Unlock else PinStep.Choose,
                replacing = replacing,
            ),
        )
    val state: StateFlow<PinUiState> = _state.asStateFlow()

    fun onDigit(digit: Char) {
        if (!digit.isDigit()) return
        _state.updateValue { current ->
            val max = current.step.maxDigits() ?: return@updateValue current
            if (current.done || current.digits.length >= max) {
                current
            } else {
                current.copy(digits = current.digits + digit, error = null)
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
                current.copy(digits = current.digits.dropLast(1), error = null)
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
                    when {
                        current.digits.length < PIN_LENGTH -> current
                        store.verifyPin(current.digits) -> current.copy(done = true, digits = "", error = null)
                        else -> current.copy(digits = "", error = PinError.WrongPin)
                    }
                }

                PinStep.EnterRecovery -> {
                    when {
                        current.digits.length < RECOVERY_LENGTH -> {
                            current
                        }

                        store.verifyRecovery(current.digits) -> {
                            current.copy(
                                step = PinStep.Choose,
                                digits = "",
                                error = null,
                                cameFromRecovery = true,
                                replacing = true,
                            )
                        }

                        else -> {
                            current.copy(digits = "", error = PinError.WrongRecovery)
                        }
                    }
                }

                PinStep.ShowRecovery -> {
                    current
                }
            }
    }

    fun onForgot() {
        _state.updateValue { current ->
            if (current.step != PinStep.Unlock) {
                current
            } else {
                current.copy(step = PinStep.EnterRecovery, digits = "", error = null)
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
                    current.copy(step = PinStep.Unlock, digits = "", error = null)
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

private fun PinStep.maxDigits(): Int? =
    when (this) {
        PinStep.Choose, PinStep.Confirm, PinStep.Unlock -> PIN_LENGTH
        PinStep.EnterRecovery -> RECOVERY_LENGTH
        PinStep.ShowRecovery -> null
    }
