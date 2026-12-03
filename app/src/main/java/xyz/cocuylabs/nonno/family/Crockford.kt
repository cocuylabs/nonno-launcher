package xyz.cocuylabs.nonno.family

/** Crockford base32, without the check symbol. I/L, O, and U are accepted as lookalikes. */
internal object Crockford {
    const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
    private const val BITS_PER_SYMBOL = 5

    fun encode(data: ByteArray): String {
        val out = StringBuilder()
        var buffer = 0
        var bits = 0
        for (byte in data) {
            buffer = (buffer shl Byte.SIZE_BITS) or (byte.toInt() and 0xff)
            bits += Byte.SIZE_BITS
            while (bits >= BITS_PER_SYMBOL) {
                bits -= BITS_PER_SYMBOL
                out.append(ALPHABET[(buffer shr bits) and 0x1f])
            }
        }
        if (bits > 0) {
            out.append(ALPHABET[(buffer shl (BITS_PER_SYMBOL - bits)) and 0x1f])
        }
        return out.toString()
    }

    fun decode(text: String): ByteArray {
        val normalized = normalize(text)
        val out = ArrayList<Byte>(normalized.length)
        var buffer = 0
        var bits = 0
        for (symbol in normalized) {
            val index = ALPHABET.indexOf(symbol)
            if (index < 0) throw IllegalArgumentException("Not a pairing symbol")
            buffer = (buffer shl BITS_PER_SYMBOL) or index
            bits += BITS_PER_SYMBOL
            if (bits >= Byte.SIZE_BITS) {
                bits -= Byte.SIZE_BITS
                out.add(((buffer shr bits) and 0xff).toByte())
            }
        }
        return out.toByteArray()
    }

    fun normalize(text: String): String =
        buildString(text.length) {
            for (raw in text.trim().uppercase()) {
                when (raw) {
                    ' ', '-' -> Unit
                    'I', 'L' -> append('1')
                    'O' -> append('0')
                    'U' -> append('V')
                    else -> append(raw)
                }
            }
        }

    fun group(secret: String): List<String> =
        secret.chunked(GROUP).chunked(GROUPS_PER_LINE).map { it.joinToString(" ") }

    private const val GROUP = 4
    private const val GROUPS_PER_LINE = 2
}
