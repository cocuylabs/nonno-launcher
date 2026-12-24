package xyz.cocuylabs.nonno.backup

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** One saved preference: which file, which key, and its value (String, Int, Long, Float, Boolean or Set<String>). */
data class BackupEntry(
    val file: String,
    val key: String,
    val value: Any,
)

enum class BackupProblem { WRONG_CODE, BROKEN, NEWER }

/**
 * The backup file (plan 017): versioned (rule 13) and sealed with AES-GCM under a key derived from an 8-symbol
 * code with PBKDF2. Everything is checked before anything is applied; a wrong code or a broken file changes
 * nothing (rule 6).
 */
internal object BackupCodec {
    const val VERSION = 1
    const val CODE_LENGTH = 8
    private val MAGIC = "NONNOBK".toByteArray(Charsets.US_ASCII)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val KEY_BITS = 256

    /** Slows a guess down: 8 symbols are 40 bits, so each try has to cost. */
    const val ITERATIONS = 210_000
    private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"

    fun newCode(random: SecureRandom = SecureRandom()): String =
        (1..CODE_LENGTH)
            .map {
                ALPHABET[random.nextInt(ALPHABET.length)]
            }.joinToString("")

    /** Spaces, dashes and lowercase are fine; I, L and O read as 1, 1 and 0. */
    fun normalizeCode(raw: String): String =
        raw
            .uppercase()
            .filter { it.isLetterOrDigit() }
            .map {
                when (it) {
                    'I', 'L' -> '1'
                    'O' -> '0'
                    else -> it
                }
            }.joinToString("")

    fun serialize(entries: List<BackupEntry>): ByteArray {
        val lines =
            entries.mapNotNull { entry ->
                val (type, text) =
                    when (val value = entry.value) {
                        is String -> "s" to b64(value)
                        is Int -> "i" to value.toString()
                        is Long -> "l" to value.toString()
                        is Float -> "f" to value.toString()
                        is Boolean -> "b" to value.toString()
                        is Set<*> -> "S" to value.filterIsInstance<String>().joinToString(",") { b64(it) }
                        else -> return@mapNotNull null
                    }
                listOf(b64(entry.file), b64(entry.key), type, text).joinToString("\t")
            }
        return (listOf("v$VERSION") + lines).joinToString("\n").toByteArray(Charsets.UTF_8)
    }

    fun parse(bytes: ByteArray): List<BackupEntry>? =
        runCatching {
            val lines = bytes.toString(Charsets.UTF_8).split("\n")
            if (lines.firstOrNull() != "v$VERSION") return null
            lines.drop(1).filter { it.isNotEmpty() }.map { line ->
                val parts = line.split("\t")
                require(parts.size == 4)
                val value: Any =
                    when (parts[2]) {
                        "s" -> unb64(parts[3])
                        "i" -> parts[3].toInt()
                        "l" -> parts[3].toLong()
                        "f" -> parts[3].toFloat()
                        "b" -> parts[3].toBooleanStrict()
                        "S" -> if (parts[3].isEmpty()) emptySet() else parts[3].split(",").map(::unb64).toSet()
                        else -> error("type")
                    }
                BackupEntry(unb64(parts[0]), unb64(parts[1]), value)
            }
        }.getOrNull()

    fun seal(
        plain: ByteArray,
        code: String,
        random: SecureRandom = SecureRandom(),
    ): ByteArray {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(code, salt), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(header())
        return header() + salt + iv + cipher.doFinal(plain)
    }

    /** The plain bytes, or why not. A file from a newer Nonno says so instead of failing as broken. */
    fun open(
        file: ByteArray,
        code: String,
    ): Pair<ByteArray?, BackupProblem?> {
        val head = MAGIC.size + 1
        if (file.size < head + SALT_BYTES + IV_BYTES + TAG_BITS / 8) return null to BackupProblem.BROKEN
        if (!file.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) return null to BackupProblem.BROKEN
        val version = file[MAGIC.size].toInt()
        if (version > VERSION) return null to BackupProblem.NEWER
        if (version != VERSION) return null to BackupProblem.BROKEN
        if (normalizeCode(code).length != CODE_LENGTH) return null to BackupProblem.WRONG_CODE
        val salt = file.copyOfRange(head, head + SALT_BYTES)
        val iv = file.copyOfRange(head + SALT_BYTES, head + SALT_BYTES + IV_BYTES)
        val body = file.copyOfRange(head + SALT_BYTES + IV_BYTES, file.size)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(code, salt), GCMParameterSpec(TAG_BITS, iv))
            cipher.updateAAD(file.copyOfRange(0, head))
            cipher.doFinal(body) to null
        } catch (_: AEADBadTagException) {
            // GCM cannot tell a wrong code from a damaged file; a wrong code is far more likely.
            null to BackupProblem.WRONG_CODE
        }
    }

    private fun header(): ByteArray = MAGIC + byteArrayOf(VERSION.toByte())

    private fun key(
        code: String,
        salt: ByteArray,
    ): SecretKeySpec {
        val spec = PBEKeySpec(normalizeCode(code).toCharArray(), salt, ITERATIONS, KEY_BITS)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    private fun b64(text: String): String = Base64.getEncoder().encodeToString(text.toByteArray(Charsets.UTF_8))

    private fun unb64(text: String): String = Base64.getDecoder().decode(text).toString(Charsets.UTF_8)
}
