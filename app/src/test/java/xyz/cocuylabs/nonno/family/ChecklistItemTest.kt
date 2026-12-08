package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals

class ChecklistItemTest {
    @Test
    fun knownTicksSurviveAndUnknownOnesAreDropped() {
        val stored = setOf("PLAY_PROTECT", "HELPER_NUMBER", "SOMETHING_FROM_A_NEWER_NONNO", "")
        assertEquals(
            setOf(ChecklistItem.PLAY_PROTECT, ChecklistItem.HELPER_NUMBER),
            ChecklistItem.fromStored(stored),
        )
    }

    @Test
    fun nothingStoredMeansNothingTicked() {
        assertEquals(emptySet(), ChecklistItem.fromStored(emptySet()))
    }
}
