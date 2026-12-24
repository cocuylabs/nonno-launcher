package xyz.cocuylabs.nonno.remote

import xyz.cocuylabs.nonno.family.Crockford
import xyz.cocuylabs.nonno.family.PairingPayload
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** The changes a helper can send (plan 016, D4). Every one can be undone from Settings (rule 8). */
enum class ChangeKind(
    val code: String,
) {
    ACCEPT_NUMBER("accept"),
    SILENCE_NUMBER("silence"),
    REJECT_NUMBER("reject"),
    ADD_FAVORITE("fav_add"),
    REMOVE_FAVORITE("fav_remove"),
    ALLOW_APP("app_allow"),
    ;

    val needsNumber: Boolean get() = this != ALLOW_APP
    val needsName: Boolean get() = this == ADD_FAVORITE

    companion object {
        fun of(code: String?): ChangeKind? = entries.firstOrNull { it.code == code }
    }
}

/** [value] is a number in E.164 or a package name; [name] only for a favorite. [counter] is when it was made. */
data class ChangeRequest(
    val kind: ChangeKind,
    val value: String,
    val name: String,
    val counter: Long,
    val untilMillis: Long,
    val signature: String,
)

/**
 * A change link signed with the pairing secret, like the delivery link. Without the secret the signature does
 * not match (rule 9); a used or older link, an expired one or broken data are refused.
 */
internal object ChangeLinks {
    const val SCHEME = "nonno"
    const val HOST = "change"

    /** A link lasts a week: long enough to open it later, short enough not to linger in a chat. */
    const val LIFETIME_MILLIS = 7L * 24 * 60 * 60 * 1000
    const val SKEW_MILLIS = 5 * 60 * 1000L
    const val NAME_MAX = 40
    private val PACKAGE = Regex("""[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z0-9_]+)+""")

    fun link(
        secret: String,
        kind: ChangeKind,
        value: String,
        name: String,
        nowMillis: Long,
    ): String {
        val cleanName = name.trim().take(NAME_MAX)
        if (!valid(kind, value, cleanName)) return ""
        val until = nowMillis + LIFETIME_MILLIS
        val signature = signatureBytes(secret, kind, value, cleanName, nowMillis, until)?.toHex() ?: return ""
        return "$SCHEME://$HOST?k=${kind.code}&v=${enc(
            value,
        )}&n=${enc(cleanName)}&c=$nowMillis&until=$until&sig=$signature"
    }

    fun parse(raw: String): ChangeRequest? {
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
        val kind = ChangeKind.of(params["k"]) ?: return null
        val value = params["v"]?.let(::dec) ?: return null
        val name = params["n"]?.let(::dec) ?: return null
        val counter = params["c"]?.toLongOrNull() ?: return null
        val until = params["until"]?.toLongOrNull() ?: return null
        val signature = params["sig"]?.takeIf { it.isNotEmpty() } ?: return null
        if (!valid(kind, value, name)) return null
        return ChangeRequest(kind, value, name, counter, until, signature)
    }

    /** True only for a link signed with [secret], not expired, and newer than the last one accepted. */
    fun accepts(
        secret: String,
        request: ChangeRequest,
        nowMillis: Long,
        lastCounter: Long,
    ): Boolean {
        if (request.counter <= lastCounter) return false
        if (request.untilMillis <= nowMillis) return false
        if (request.untilMillis - request.counter != LIFETIME_MILLIS) return false
        if (request.counter > nowMillis + SKEW_MILLIS) return false
        val expected =
            signatureBytes(secret, request.kind, request.value, request.name, request.counter, request.untilMillis)
                ?: return false
        val given = decodeHex(request.signature) ?: return false
        return MessageDigest.isEqual(expected, given)
    }

    private fun valid(
        kind: ChangeKind,
        value: String,
        name: String,
    ): Boolean {
        val valueOk = if (kind.needsNumber) value.matches(Regex("""\+\d{6,15}""")) else value.matches(PACKAGE)
        val nameOk = if (kind.needsName) name.isNotBlank() && name.length <= NAME_MAX else name.isEmpty()
        return valueOk && nameOk
    }

    private fun signatureBytes(
        secret: String,
        kind: ChangeKind,
        value: String,
        name: String,
        counter: Long,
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
        // Each field is URL-encoded, so no value can carry a «:» and shift the others.
        val message = listOf("nonno-change", kind.code, enc(value), enc(name), counter, untilMillis).joinToString(":")
        return mac.doFinal(message.toByteArray(Charsets.UTF_8))
    }

    private fun enc(text: String): String = URLEncoder.encode(text, Charsets.UTF_8.name())

    private fun dec(text: String): String? = runCatching { URLDecoder.decode(text, Charsets.UTF_8.name()) }.getOrNull()

    private fun ByteArray.toHex(): String = joinToString("") { byte -> "%02x".format(byte) }

    private fun decodeHex(hex: String): ByteArray? {
        if (hex.length % 2 != 0 || hex.any { it !in '0'..'9' && it !in 'a'..'f' }) return null
        return ByteArray(hex.length / 2) { index -> hex.substring(index * 2, index * 2 + 2).toInt(16).toByte() }
    }
}
