package xyz.cocuylabs.nonno.help

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PinUiState(
    val digits: String = "",
    val wrongPin: Boolean = false,
    val unlocked: Boolean = false,
)

class PinViewModel(
    private val verifier: PinVerifier,
) : ViewModel() {
    private val _state = MutableStateFlow(PinUiState())
    val state: StateFlow<PinUiState> = _state.asStateFlow()

    fun onDigit(digit: Char) {
        _state.update { current ->
            if (current.unlocked || current.digits.length >= PIN_LENGTH) {
                current
            } else {
                current.copy(digits = current.digits + digit, wrongPin = false)
            }
        }
    }

    fun onDelete() {
        _state.update { it.copy(digits = it.digits.dropLast(1), wrongPin = false) }
    }

    fun onConfirm() {
        _state.update { current ->
            when {
                current.digits.length < PIN_LENGTH -> current
                verifier.isValid(current.digits) -> current.copy(unlocked = true, wrongPin = false)
                else -> current.copy(digits = "", wrongPin = true)
            }
        }
    }

    fun onUnlockHandled() {
        _state.update { it.copy(digits = "", unlocked = false) }
    }
}
