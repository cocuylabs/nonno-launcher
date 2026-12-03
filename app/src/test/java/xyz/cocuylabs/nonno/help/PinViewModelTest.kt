package xyz.cocuylabs.nonno.help

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PinViewModelTest {
    private fun viewModel() = PinViewModel(PlaceholderPinVerifier())

    private fun PinViewModel.type(digits: String) = digits.forEach(::onDigit)

    @Test
    fun correctPinUnlocks() {
        val vm = viewModel()
        vm.type("0000")
        vm.onConfirm()
        assertTrue(vm.state.value.unlocked)
    }

    @Test
    fun wrongPinResetsAndFlagsError() {
        val vm = viewModel()
        vm.type("1234")
        vm.onConfirm()
        assertFalse(vm.state.value.unlocked)
        assertTrue(vm.state.value.wrongPin)
        assertEquals("", vm.state.value.digits)
    }

    @Test
    fun ignoresExtraDigitsAndShortConfirm() {
        val vm = viewModel()
        vm.type("00")
        vm.onConfirm()
        assertFalse(vm.state.value.unlocked)
        vm.type("00000")
        assertEquals(PIN_LENGTH, vm.state.value.digits.length)
    }

    @Test
    fun deleteRemovesLastDigit() {
        val vm = viewModel()
        vm.type("12")
        vm.onDelete()
        assertEquals("1", vm.state.value.digits)
    }
}
