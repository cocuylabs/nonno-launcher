package xyz.cocuylabs.nonno.help

import xyz.cocuylabs.nonno.apps.AttemptGate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PinViewModelTest {
    @Test
    fun firstOpenAsksToChooseAPin() {
        val vm =
            PinViewModel(
                FakePinStore(),
                replacing = false,
                attempts = MemoryAttempts(),
                recoveryAttempts = MemoryAttempts(),
            )
        assertEquals(PinStep.Choose, vm.state.value.step)
        assertFalse(vm.state.value.done)
    }

    @Test
    fun matchingPinShowsRecoveryAndDoesNotSaveYet() {
        val store = FakePinStore(nextCode = "12345678")
        val vm =
            PinViewModel(store, replacing = false, attempts = MemoryAttempts(), recoveryAttempts = MemoryAttempts())
        vm.type("1234")
        vm.onConfirm()
        vm.type("1234")
        vm.onConfirm()
        assertEquals(PinStep.ShowRecovery, vm.state.value.step)
        assertEquals("12345678", vm.state.value.recoveryCode)
        assertNull(store.savedPin)
        vm.onRecoveryAcknowledged()
        assertEquals("1234", store.savedPin)
        assertEquals("12345678", store.savedRecovery)
        assertTrue(vm.state.value.done)
        assertEquals("", vm.state.value.pendingPin)
    }

    @Test
    fun mismatchRestartsWithoutSaving() {
        val store = FakePinStore()
        val vm =
            PinViewModel(store, replacing = false, attempts = MemoryAttempts(), recoveryAttempts = MemoryAttempts())
        vm.type("1234")
        vm.onConfirm()
        vm.type("9999")
        vm.onConfirm()
        assertEquals(PinStep.Choose, vm.state.value.step)
        assertEquals(PinError.Mismatch, vm.state.value.error)
        assertEquals("", vm.state.value.digits)
        assertNull(store.savedPin)
    }

    @Test
    fun backBeforeWritingTheCodeDiscardsIt() {
        val store = FakePinStore()
        val vm =
            PinViewModel(store, replacing = false, attempts = MemoryAttempts(), recoveryAttempts = MemoryAttempts())
        vm.type("1234")
        vm.onConfirm()
        assertTrue(vm.onBack())
        assertEquals(PinStep.Choose, vm.state.value.step)
        assertEquals("", vm.state.value.pendingPin)
        vm.type("1234")
        vm.onConfirm()
        vm.type("1234")
        vm.onConfirm()
        assertTrue(vm.onBack())
        assertNull(vm.state.value.recoveryCode)
        assertNull(store.savedPin)
        assertFalse(vm.onBack())
    }

    @Test
    fun existingPinUnlocksOrResets() {
        val vm =
            PinViewModel(
                FakePinStore(pin = "1234"),
                replacing = false,
                attempts = MemoryAttempts(),
                recoveryAttempts = MemoryAttempts(),
            )
        assertEquals(PinStep.Unlock, vm.state.value.step)
        vm.type("0000")
        vm.onConfirm()
        assertFalse(vm.state.value.done)
        assertEquals(PinError.WrongPin, vm.state.value.error)
        assertEquals("", vm.state.value.digits)
        vm.type("1234")
        vm.onConfirm()
        assertTrue(vm.state.value.done)
    }

    @Test
    fun recoveryCodeOpensANewPin() {
        val store = FakePinStore(pin = "1234", recovery = "12345678", nextCode = "87654321")
        val vm =
            PinViewModel(store, replacing = false, attempts = MemoryAttempts(), recoveryAttempts = MemoryAttempts())
        vm.onForgot()
        vm.type("00000000")
        vm.onConfirm()
        assertEquals(PinError.WrongRecovery, vm.state.value.error)
        vm.type("12345678")
        vm.onConfirm()
        assertEquals(PinStep.Choose, vm.state.value.step)
        assertTrue(vm.state.value.replacing)
        vm.type("4321")
        vm.onConfirm()
        vm.type("4321")
        vm.onConfirm()
        vm.onRecoveryAcknowledged()
        assertEquals("4321", store.savedPin)
        assertEquals("87654321", store.savedRecovery)
    }

    @Test
    fun changeStartsAtChooseEvenWhenAPinExists() {
        val vm =
            PinViewModel(
                FakePinStore(pin = "1234"),
                replacing = true,
                attempts = MemoryAttempts(),
                recoveryAttempts = MemoryAttempts(),
            )
        assertEquals(PinStep.Choose, vm.state.value.step)
        assertTrue(vm.state.value.replacing)
    }

    @Test
    fun ignoresExtraDigitsShortConfirmAndNonDigits() {
        val vm =
            PinViewModel(
                FakePinStore(pin = "1234"),
                replacing = false,
                attempts = MemoryAttempts(),
                recoveryAttempts = MemoryAttempts(),
            )
        vm.type("12")
        vm.onConfirm()
        assertFalse(vm.state.value.done)
        vm.onDelete()
        assertEquals("1", vm.state.value.digits)
        vm.type("x234000")
        assertEquals(PIN_LENGTH, vm.state.value.digits.length)
        assertFalse(
            vm.state.value.digits
                .any { !it.isDigit() },
        )
    }

    @Test
    fun stateStringDoesNotContainThePin() {
        val vm =
            PinViewModel(
                FakePinStore(),
                replacing = false,
                attempts = MemoryAttempts(),
                recoveryAttempts = MemoryAttempts(),
            )
        vm.type("1234")
        assertFalse(
            vm.state.value
                .toString()
                .contains("1234"),
        )
    }

    @Test
    fun fiveWrongPinsLockEvenTheRightOneAndTheWaitGrows() {
        var now = 0L
        val attempts = MemoryAttempts()
        val vm =
            PinViewModel(
                FakePinStore(
                    pin = "1234",
                ),
                replacing = false,
                attempts = attempts,
                recoveryAttempts = MemoryAttempts(),
                clock = {
                    now
                },
            )
        repeat(5) {
            vm.type("0000")
            vm.onConfirm()
        }
        assertEquals(PinError.Locked, vm.state.value.error)
        assertEquals(60_000L, vm.state.value.lockedUntilMillis)
        vm.type("1234")
        assertEquals(PinError.Locked, vm.state.value.error)
        vm.onConfirm()
        assertFalse(vm.state.value.done)

        now = 60_000L
        vm.onLockEnded()
        assertNull(vm.state.value.error)
        repeat(5) {
            vm.type("0000")
            vm.onConfirm()
        }
        assertEquals(now + 120_000L, vm.state.value.lockedUntilMillis)

        now += 120_000L
        vm.type("1234")
        vm.onConfirm()
        assertTrue(vm.state.value.done)
        assertEquals(0, attempts.gate.lockouts)
    }

    @Test
    fun theLockSurvivesReopeningButTheRecoveryCodeStillWorks() {
        val attempts = MemoryAttempts()
        val store = FakePinStore(pin = "1234", recovery = "12345678")
        val first =
            PinViewModel(
                store,
                replacing = false,
                attempts = attempts,
                recoveryAttempts = MemoryAttempts(),
                clock = { 0L },
            )
        repeat(5) {
            first.type("0000")
            first.onConfirm()
        }
        val reopened =
            PinViewModel(
                store,
                replacing = false,
                attempts = attempts,
                recoveryAttempts = MemoryAttempts(),
                clock = { 1_000L },
            )
        assertEquals(PinError.Locked, reopened.state.value.error)
        reopened.onForgot()
        assertNull(reopened.state.value.error)
        reopened.type("12345678")
        reopened.onConfirm()
        assertEquals(PinStep.Choose, reopened.state.value.step)
        assertEquals(0, attempts.gate.failures)
        assertEquals(0L, attempts.gate.lockedUntilMillis)
    }

    @Test
    fun wrongRecoveryCodesLockOnTheirOwnCounter() {
        val attempts = MemoryAttempts()
        val recovery = MemoryAttempts()
        val store = FakePinStore(pin = "1234", recovery = "12345678")
        val vm =
            PinViewModel(store, replacing = false, attempts = attempts, recoveryAttempts = recovery, clock = { 0L })
        vm.onForgot()
        repeat(5) {
            vm.type("00000000")
            vm.onConfirm()
        }
        assertEquals(PinError.Locked, vm.state.value.error)
        assertEquals(0, attempts.gate.failures)
        assertTrue(vm.onBack())
        assertEquals(PinStep.Unlock, vm.state.value.step)
        assertNull(vm.state.value.error)
        vm.type("1234")
        vm.onConfirm()
        assertTrue(vm.state.value.done)
    }

    private fun PinViewModel.type(digits: String) = digits.forEach(::onDigit)

    private class MemoryAttempts : PinAttemptStore {
        var gate = AttemptGate()

        override fun read(): AttemptGate = gate

        override fun write(gate: AttemptGate) {
            this.gate = gate
        }
    }

    private class FakePinStore(
        private var pin: String? = null,
        private var recovery: String? = null,
        private val nextCode: String = "12345678",
    ) : PinStore {
        var savedPin: String? = null
        var savedRecovery: String? = null

        override fun hasPin(): Boolean = pin != null

        override fun verifyPin(pin: String): Boolean = pin == this.pin

        override fun verifyRecovery(code: String): Boolean = code == recovery

        override fun save(
            pin: String,
            recoveryCode: String,
        ) {
            this.pin = pin
            recovery = recoveryCode
            savedPin = pin
            savedRecovery = recoveryCode
        }

        override fun newRecoveryCode(): String = nextCode
    }
}
