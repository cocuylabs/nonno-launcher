package xyz.cocuylabs.nonno.delivery

import xyz.cocuylabs.nonno.family.Crockford
import xyz.cocuylabs.nonno.family.PairingPayload
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class DeliveryRequest(
    val hours: Int,
    val untilMillis: Long,
    val signature: String,
)

/** A delivery link signed with the pairing secret. A bad or expired signature never starts a window. */
internal object DeliveryLinks {
    const val SCHEME = "nonno"
    const val HOST = "delivery"

    /** Rest of the local day. The signed link uses this instead of a fixed hour count. */
    const val TODAY = 0
    val HOURS = setOf(1, 2, 4, TODAY)
    const val SKEW_MILLIS = 5 * 60 * 1000L
    const val WARN_BEFORE_MILLIS = 10 * 60 * 1000L
    private const val HOUR_MILLIS = 3_600_000L

    /** A civil day can last 25 hours when the clock falls back. */
    private const val TODAY_CAP_MILLIS = 25 * HOUR_MILLIS

    fun untilFor(
        hours: Int,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long =
        if (hours == TODAY) {
            val date = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
            date
                .plusDays(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        } else {
            nowMillis + hours * HOUR_MILLIS
        }

    fun link(
        secret: String,
        hours: Int,
        untilMillis: Long,
    ): String {
        val signature = signatureHex(secret, hours, untilMillis) ?: return ""
        return "$SCHEME://$HOST?hours=$hours&until=$untilMillis&sig=$signature"
    }

    fun parse(raw: String): DeliveryRequest? {
        val trimmed = raw.trim()
        val prefix = "$SCHEME://$HOST?"
        if (!trimmed.startsWith(prefix)) return null
        val params =
            trimmed
                .substring(prefix.length)
                .split('&')
                .mapNotNull { part ->
                    val pieces = part.split('=', limit = 2)
                    if (pieces.size == 2 && pieces[0].isNotEmpty()) pieces[0] to pieces[1] else null
                }.toMap()
        val hours = params["hours"]?.toIntOrNull() ?: return null
        val until = params["until"]?.toLongOrNull() ?: return null
        val signature = params["sig"] ?: return null
        if (hours !in HOURS || signature.isEmpty()) return null
        return DeliveryRequest(hours, until, signature)
    }

    fun accepts(
        secret: String,
        request: DeliveryRequest,
        nowMillis: Long,
    ): Boolean {
        if (request.hours !in HOURS) return false
        val remaining = request.untilMillis - nowMillis
        val cap = if (request.hours == TODAY) TODAY_CAP_MILLIS else request.hours * HOUR_MILLIS
        if (remaining <= 0 || remaining > cap + SKEW_MILLIS) return false
        val expected = signatureBytes(secret, request.hours, request.untilMillis) ?: return false
        val given = decodeHex(request.signature) ?: return false
        return MessageDigest.isEqual(expected, given)
    }

    private fun signatureHex(
        secret: String,
        hours: Int,
        untilMillis: Long,
    ): String? = signatureBytes(secret, hours, untilMillis)?.toHex()

    private fun signatureBytes(
        secret: String,
        hours: Int,
        untilMillis: Long,
    ): ByteArray? {
        val key =
            try {
                Crockford.decode(secret).takeIf { it.size == PairingPayload.SECRET_BYTES }
            } catch (_: IllegalArgumentException) {
                null
            } ?: return null
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal("nonno-delivery:$hours:$untilMillis".toByteArray(Charsets.UTF_8))
    }
}

internal fun formatDeliveryTime(
    untilMillis: Long,
    locale: Locale,
    zone: ZoneId = ZoneId.systemDefault(),
): String {
    val time = Instant.ofEpochMilli(untilMillis).atZone(zone).toLocalTime()
    return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(time)
}

private fun ByteArray.toHex(): String = joinToString("") { byte -> "%02x".format(byte) }

private fun decodeHex(hex: String): ByteArray? {
    if (hex.length % 2 != 0 || hex.any { it !in '0'..'9' && it !in 'a'..'f' }) return null
    return ByteArray(hex.length / 2) { index ->
        hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
    }
}
