package xyz.cocuylabs.nonno.family

import java.security.SecureRandom

/** The text inside the pairing QR, and the same text a helper can type. */
internal object PairingPayload {
    const val PREFIX = "nonno:1:"
    const val SECRET_BYTES = 16

    fun newSecret(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(SECRET_BYTES)
        random.nextBytes(bytes)
        return Crockford.encode(bytes)
    }

    fun format(secret: String): String = PREFIX + secret

    /** Accepts the QR text or the grouped letters. Returns the normalized secret, or null. */
    fun parse(raw: String): String? {
        val trimmed = raw.trim()
        val body = if (trimmed.startsWith(PREFIX, ignoreCase = true)) trimmed.substring(PREFIX.length) else trimmed
        val secret =
            try {
                Crockford.normalize(body)
            } catch (_: IllegalArgumentException) {
                return null
            }
        if (secret.isEmpty()) return null
        val decoded =
            try {
                Crockford.decode(secret)
            } catch (_: IllegalArgumentException) {
                return null
            }
        return secret.takeIf { decoded.size == SECRET_BYTES }
    }
}
