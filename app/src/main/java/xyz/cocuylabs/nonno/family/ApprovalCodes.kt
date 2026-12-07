package xyz.cocuylabs.nonno.family

import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Six-digit approval codes derived from the pairing secret.
 * The app shows the code; it never sends it. The current and previous 10-minute windows match.
 * The next window matches only in the last [MAX_SKEW_MILLIS] before it starts: the code is made on
 * the helper's phone, whose clock may run a little ahead. A code lives at most about 21 minutes.
 */
internal object ApprovalCodes {
    const val LENGTH = 6
    const val WINDOW_MILLIS = 10 * 60 * 1000L
    const val MAX_SKEW_MILLIS = 60 * 1000L
    private const val MODULUS = 1_000_000L

    fun code(
        secret: String,
        nowMillis: Long,
        windowMillis: Long = WINDOW_MILLIS,
    ): String {
        val bytes = secretBytes(secret) ?: return ""
        val window = Math.floorDiv(nowMillis, windowMillis)
        return digits(bytes, window)
    }

    fun matches(
        secret: String,
        entered: String,
        nowMillis: Long,
        windowMillis: Long = WINDOW_MILLIS,
    ): Boolean {
        val typed = entered.filter { it.isDigit() }
        if (typed.length != LENGTH) return false
        val bytes = secretBytes(secret) ?: return false
        val window = Math.floorDiv(nowMillis, windowMillis)
        val aheadWindow = Math.floorDiv(nowMillis + MAX_SKEW_MILLIS, windowMillis)
        return setOf(window - 1, window, aheadWindow).any { constantTimeEquals(typed, digits(bytes, it)) }
    }

    private fun secretBytes(secret: String): ByteArray? =
        try {
            Crockford.decode(secret).takeIf { it.size == PairingPayload.SECRET_BYTES }
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun digits(
        secret: ByteArray,
        window: Long,
    ): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret, "HmacSHA256"))
        val digest = mac.doFinal("nonno-approve:$window".toByteArray(Charsets.UTF_8))
        var value = 0L
        for (index in 0 until 4) {
            value = (value shl Byte.SIZE_BITS) or (digest[index].toLong() and 0xff)
        }
        return (value % MODULUS).toString().padStart(LENGTH, '0')
    }

    private fun constantTimeEquals(
        left: String,
        right: String,
    ): Boolean = MessageDigest.isEqual(left.toByteArray(Charsets.UTF_8), right.toByteArray(Charsets.UTF_8))
}
