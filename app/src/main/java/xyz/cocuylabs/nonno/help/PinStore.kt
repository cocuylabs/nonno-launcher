package xyz.cocuylabs.nonno.help

import android.content.Context
import androidx.core.content.edit
import java.security.SecureRandom
import java.util.Base64

const val PIN_LENGTH = 4
const val RECOVERY_LENGTH = 8

/**
 * Local PIN and recovery code. Only hashes are stored. Nothing is sent off the phone.
 *
 * Scheme (see docs/NEXT.md): the person setting up the phone chooses the PIN with the
 * family helper. A recovery code is shown once. If both are lost, the only reset is
 * clearing Nonno's storage in Android settings.
 */
interface PinStore {
    fun hasPin(): Boolean

    fun verifyPin(pin: String): Boolean

    fun verifyRecovery(code: String): Boolean

    fun save(
        pin: String,
        recoveryCode: String,
    )

    fun newRecoveryCode(): String
}

internal class PinRecord(
    val iterations: Int,
    val pinSalt: ByteArray,
    val pinHash: ByteArray,
    val recoverySalt: ByteArray,
    val recoveryHash: ByteArray,
)

internal interface PinRecordStore {
    fun read(): PinRecord?

    fun write(record: PinRecord)
}

internal object PinRecordCodec {
    private const val ITERATIONS = "iterations"
    private const val PIN_SALT = "pin_salt"
    private const val PIN_HASH = "pin_hash"
    private const val RECOVERY_SALT = "recovery_salt"
    private const val RECOVERY_HASH = "recovery_hash"

    fun encode(record: PinRecord): Map<String, String> =
        mapOf(
            ITERATIONS to record.iterations.toString(),
            PIN_SALT to encodeBytes(record.pinSalt),
            PIN_HASH to encodeBytes(record.pinHash),
            RECOVERY_SALT to encodeBytes(record.recoverySalt),
            RECOVERY_HASH to encodeBytes(record.recoveryHash),
        )

    fun decode(values: Map<String, String>): PinRecord? {
        val iterations = values[ITERATIONS]?.toIntOrNull() ?: return null
        if (iterations <= 0) return null
        return PinRecord(
            iterations = iterations,
            pinSalt = values[PIN_SALT]?.let(::decodeBytes) ?: return null,
            pinHash = values[PIN_HASH]?.let(::decodeBytes) ?: return null,
            recoverySalt = values[RECOVERY_SALT]?.let(::decodeBytes) ?: return null,
            recoveryHash = values[RECOVERY_HASH]?.let(::decodeBytes) ?: return null,
        )
    }

    private fun encodeBytes(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun decodeBytes(value: String): ByteArray? =
        try {
            Base64.getDecoder().decode(value)
        } catch (_: IllegalArgumentException) {
            null
        }
}

internal class SharedPrefsPinRecordStore(
    context: Context,
) : PinRecordStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun read(): PinRecord? = PinRecordCodec.decode(prefs.all.mapValues { it.value?.toString().orEmpty() })

    override fun write(record: PinRecord) {
        prefs.edit {
            clear()
            PinRecordCodec.encode(record).forEach { (key, value) -> putString(key, value) }
        }
    }

    private companion object {
        const val PREFS_NAME = "nonno_pin"
    }
}

internal class HashedPinStore(
    private val records: PinRecordStore,
    private val iterations: Int = PinHasher.DEFAULT_ITERATIONS,
    private val random: SecureRandom = SecureRandom(),
) : PinStore {
    init {
        require(iterations > 0)
    }

    override fun hasPin(): Boolean = records.read() != null

    override fun verifyPin(pin: String): Boolean = verify(pin) { it.pinSalt to it.pinHash }

    override fun verifyRecovery(code: String): Boolean = verify(code) { it.recoverySalt to it.recoveryHash }

    override fun save(
        pin: String,
        recoveryCode: String,
    ) {
        require(pin.length == PIN_LENGTH && pin.all(Char::isDigit))
        require(recoveryCode.length == RECOVERY_LENGTH && recoveryCode.all(Char::isDigit))
        val pinSalt = PinHasher.salt(random)
        val recoverySalt = PinHasher.salt(random)
        records.write(
            PinRecord(
                iterations = iterations,
                pinSalt = pinSalt,
                pinHash = PinHasher.hash(pin, pinSalt, iterations),
                recoverySalt = recoverySalt,
                recoveryHash = PinHasher.hash(recoveryCode, recoverySalt, iterations),
            ),
        )
    }

    override fun newRecoveryCode(): String =
        buildString(RECOVERY_LENGTH) {
            repeat(RECOVERY_LENGTH) { append(random.nextInt(10)) }
        }

    private fun verify(
        secret: String,
        fields: (PinRecord) -> Pair<ByteArray, ByteArray>,
    ): Boolean {
        val record = records.read() ?: return false
        val (salt, expected) = fields(record)
        return PinHasher.matches(secret, salt, expected, record.iterations)
    }
}
