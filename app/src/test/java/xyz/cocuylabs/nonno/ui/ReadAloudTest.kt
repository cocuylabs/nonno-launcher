package xyz.cocuylabs.nonno.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReadAloudTest {
    @Test
    fun aMissingOrBrokenValueIsOff() {
        assertEquals(ReadAloud.OFF, ReadAloud.fromName(null))
        assertEquals(ReadAloud.OFF, ReadAloud.fromName("LOUD"))
        assertEquals(ReadAloud.AUTO, ReadAloud.fromName("AUTO"))
    }

    @Test
    fun itReadsOnItsOwnOnlyWhenAskedAndWithoutTalkBack() {
        assertTrue(ReadAloud.readsOnOpen(ReadAloud.AUTO, talkBack = false))
        assertFalse(ReadAloud.readsOnOpen(ReadAloud.AUTO, talkBack = true))
        assertFalse(ReadAloud.readsOnOpen(ReadAloud.BUTTON, talkBack = false))
        assertFalse(ReadAloud.readsOnOpen(ReadAloud.OFF, talkBack = false))
    }
}
