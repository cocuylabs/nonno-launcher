package xyz.cocuylabs.nonno.help

import java.security.SecureRandom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HashedPinStoreTest {
    @Test
    fun placeholderPinIsNotValidUntilChosen() {
        val store = store()
        assertFalse(store.hasPin())
        assertFalse(store.verifyPin("0000"))
        assertFalse(store.verifyRecovery("00000000"))
    }

    @Test
    fun savedPinAndRecoveryVerify() {
        val store = store()
        store.save("1234", "12345678")
        assertTrue(store.hasPin())
        assertTrue(store.verifyPin("1234"))
        assertTrue(store.verifyRecovery("12345678"))
        assertFalse(store.verifyPin("0000"))
        assertFalse(store.verifyRecovery("87654321"))
    }

    @Test
    fun savingAgainReplacesTheOldPin() {
        val store = store()
        store.save("1234", "12345678")
        store.save("9876", "11112222")
        assertFalse(store.verifyPin("1234"))
        assertTrue(store.verifyPin("9876"))
        assertTrue(store.verifyRecovery("11112222"))
    }

    @Test
    fun verificationUsesTheIterationCountThatWasStored() {
        val records = MemoryPinRecordStore()
        val store = HashedPinStore(records, iterations = 1_000, random = SecureRandom())
        store.save("1234", "12345678")
        val saved = records.read()!!
        records.write(
            PinRecord(
                iterations = 2_000,
                pinSalt = saved.pinSalt,
                pinHash = saved.pinHash,
                recoverySalt = saved.recoverySalt,
                recoveryHash = saved.recoveryHash,
            ),
        )
        assertFalse(store.verifyPin("1234"))
    }

    @Test
    fun twoSavesUseDifferentSalts() {
        val records = MemoryPinRecordStore()
        val store = HashedPinStore(records, iterations = 1_000, random = SecureRandom())
        store.save("1234", "12345678")
        val first = records.read()!!.pinSalt.toList()
        store.save("1234", "12345678")
        assertNotEquals(first, records.read()!!.pinSalt.toList())
    }

    @Test
    fun recoveryCodeIsEightDigits() {
        val code = store().newRecoveryCode()
        assertEquals(RECOVERY_LENGTH, code.length)
        assertTrue(code.all(Char::isDigit))
    }

    @Test
    fun saveRejectsAPinThatIsNotFourDigits() {
        assertFailsWith<IllegalArgumentException> { store().save("123", "12345678") }
        assertFailsWith<IllegalArgumentException> { store().save("12ab", "12345678") }
    }

    @Test
    fun codecRoundTripAndCorruptValue() {
        val records = MemoryPinRecordStore()
        store(records).save("1234", "12345678")
        val encoded = PinRecordCodec.encode(records.read()!!)
        val decoded = PinRecordCodec.decode(encoded)
        assertEquals(1_000, decoded!!.iterations)
        assertNull(PinRecordCodec.decode(emptyMap()))
        assertNull(PinRecordCodec.decode(encoded + ("pin_salt" to "not-base64")))
    }

    private fun store(records: PinRecordStore = MemoryPinRecordStore()) =
        HashedPinStore(records, iterations = 1_000, random = SecureRandom())

    private class MemoryPinRecordStore : PinRecordStore {
        private var record: PinRecord? = null

        override fun read(): PinRecord? = record

        override fun write(record: PinRecord) {
            this.record = record
        }
    }
}
