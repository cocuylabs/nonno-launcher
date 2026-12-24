package xyz.cocuylabs.nonno.setup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SetupProgressTest {
    @Test
    fun itStartsAtTheFirstStep() {
        assertEquals(SetupStep.HOME_ROLE, SetupProgress().next)
        assertEquals(1, SetupProgress().number)
    }

    @Test
    fun doneAndSkippedStepsMoveOn() {
        val p = SetupProgress().did(SetupStep.HOME_ROLE).skip(SetupStep.CALLS)
        assertEquals(SetupStep.PAIRING, p.next)
        assertEquals(3, p.number)
    }

    @Test
    fun afterTheLastStepComesTheSummary() {
        val all = SetupStep.entries.fold(SetupProgress()) { p, s -> p.skip(s) }
        assertNull(all.next)
    }

    @Test
    fun goingAgainOffersOnlyTheSkippedSteps() {
        val p = SetupProgress().did(SetupStep.HOME_ROLE).skip(SetupStep.CALLS).again()
        assertEquals(SetupStep.CALLS, p.next)
    }

    @Test
    fun doingASkippedStepClearsTheSkip() {
        val p = SetupProgress().skip(SetupStep.CALLS).did(SetupStep.CALLS)
        assertEquals(emptySet(), p.skipped)
    }

    @Test
    fun itReadsBackAndDropsWhatItDoesNotKnow() {
        val p = SetupProgress().did(SetupStep.PAIRING).skip(SetupStep.APPS)
        assertEquals(p, SetupProgress.decode(p.encode()))
        assertEquals(SetupProgress(), SetupProgress.decode(setOf("done:NOPE", "garbage", "skip:")))
    }
}
