package xyz.cocuylabs.nonno.family

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SecretWordTest {
    @Test
    fun aWordIsOneShortLine() {
        assertEquals("mariposa azul", SecretWordStore.clean("  mariposa\n azul "))
        assertEquals(SecretWordStore.MAX, SecretWordStore.clean("a".repeat(100))?.length)
    }

    @Test
    fun blankMeansNoWord() {
        assertNull(SecretWordStore.clean("   "))
        assertNull(SecretWordStore.clean(null))
    }
}
