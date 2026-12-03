package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PairViewModelTest {
    private val secret = Crockford.encode(ByteArray(PairingPayload.SECRET_BYTES) { index -> (index + 1).toByte() })
    private val store = MemoryPairingStore()

    @Test
    fun homePairingSavesOnlyAfterARealNumber() {
        val viewModel = homeModel()
        assertIs<PairStep.Consent>(viewModel.state.value.step)
        viewModel.onAgree()
        viewModel.onNumberChange("123")
        viewModel.onNumberContinue()
        assertTrue((viewModel.state.value.step as PairStep.HelperNumber).invalid)
        assertNull(store.saved)

        viewModel.onNumberChange("6502530000")
        viewModel.onNumberContinue()
        val shown = viewModel.state.value.step
        assertIs<PairStep.ShowCode>(shown)
        assertEquals(secret, store.saved?.secret)
        assertEquals(PhoneRole.HOME, store.saved?.role)
        assertEquals("+16502530000", store.saved?.helperE164)
        assertFalse(
            viewModel.state.value
                .toString()
                .contains(secret),
        )
        viewModel.onFinishedShowing()
        assertTrue(viewModel.state.value.done)
    }

    @Test
    fun backFromTheNumberReturnsToConsent() {
        val viewModel = homeModel()
        viewModel.onAgree()
        assertTrue(viewModel.onBack())
        assertIs<PairStep.Consent>(viewModel.state.value.step)
        assertFalse(viewModel.onBack())
    }

    @Test
    fun helperPairingStoresTheSecretAndMakesACode() {
        val now = 50_000L
        val viewModel =
            PairViewModel(
                store = store,
                mode = PairMode.HELPER,
                clock = { now },
                newSecret = { secret },
            )
        viewModel.onEnterChange("not-a-code")
        viewModel.onEnterContinue()
        assertTrue((viewModel.state.value.step as PairStep.EnterCode).invalid)
        assertNull(store.saved)

        viewModel.onEnterChange(Crockford.group(secret).joinToString(" "))
        viewModel.onEnterContinue()
        val approval = viewModel.state.value.step
        assertIs<PairStep.Approval>(approval)
        assertEquals(PhoneRole.HELPER, store.saved?.role)
        assertNull(store.saved?.helperE164)
        assertEquals(ApprovalCodes.code(secret, now), approval.code)
        assertFalse(viewModel.toString().contains(secret))
    }

    @Test
    fun checkingACodeNeedsTheSharedSecret() {
        val now = 80_000L
        val viewModel = PairViewModel(store, PairMode.CHECK, clock = { now })
        viewModel.onCheckChange("12ab345678")
        viewModel.onCheck()
        assertEquals(CheckResult.UNPAIRED, (viewModel.state.value.step as PairStep.Check).result)

        store.saved = PairingRecord(PhoneRole.HOME, secret, "+16502530000")
        val code = ApprovalCodes.code(secret, now)
        viewModel.onCheckChange(code)
        viewModel.onCheck()
        assertEquals(CheckResult.VALID, (viewModel.state.value.step as PairStep.Check).result)

        viewModel.onCheckChange(if (code == "000000") "000001" else "000000")
        viewModel.onCheck()
        assertEquals(CheckResult.INVALID, (viewModel.state.value.step as PairStep.Check).result)
    }

    private fun homeModel() =
        PairViewModel(
            store = store,
            mode = PairMode.HOME,
            newSecret = { secret },
        )
}

private class MemoryPairingStore : PairingStore {
    var saved: PairingRecord? = null

    override fun record(): PairingRecord? = saved

    override fun save(record: PairingRecord) {
        saved = record
    }

    override fun clear() {
        saved = null
    }
}
