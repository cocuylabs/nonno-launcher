package xyz.cocuylabs.nonno.help

import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.KeySpec
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted PBKDF2-HMAC-SHA256 for the PIN and the recovery code.
 *
 * A 4-digit PIN is a gate against opening Help by accident, not a defense against
 * someone who can read the app's private files. The iteration count slows guessing
 * if those files are copied off the phone. There is no default PIN.
 */
internal object PinHasher {
    const val DEFAULT_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256

    fun salt(random: SecureRandom): ByteArray {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return bytes
    }

    fun hash(
        secret: String,
        salt: ByteArray,
        iterations: Int,
    ): ByteArray {
        val spec: KeySpec = PBEKeySpec(secret.toCharArray(), salt, iterations, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            (spec as PBEKeySpec).clearPassword()
        }
    }

    fun matches(
        secret: String,
        salt: ByteArray,
        expected: ByteArray,
        iterations: Int,
    ): Boolean {
        val actual = hash(secret, salt, iterations)
        return MessageDigest.isEqual(actual, expected)
    }
}
