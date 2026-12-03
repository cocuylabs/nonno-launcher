package xyz.cocuylabs.nonno.help

import java.security.SecureRandom
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PinHasherTest {
    private val random = SecureRandom()

    @Test
    fun sameSecretAndSaltMatch() {
        val salt = PinHasher.salt(random)
        assertTrue(PinHasher.matches("1234", salt, PinHasher.hash("1234", salt, ITERATIONS), ITERATIONS))
    }

    @Test
    fun differentSecretDoesNotMatch() {
        val salt = PinHasher.salt(random)
        assertFalse(PinHasher.matches("9999", salt, PinHasher.hash("1234", salt, ITERATIONS), ITERATIONS))
    }

    @Test
    fun differentSaltDoesNotMatch() {
        val hash = PinHasher.hash("1234", PinHasher.salt(random), ITERATIONS)
        assertFalse(PinHasher.matches("1234", PinHasher.salt(random), hash, ITERATIONS))
    }

    @Test
    fun defaultIterationsStaySlowEnoughToGuess() {
        assertTrue(PinHasher.DEFAULT_ITERATIONS >= 100_000)
    }

    private companion object {
        const val ITERATIONS = 1_000
    }
}
