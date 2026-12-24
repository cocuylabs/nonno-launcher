package xyz.cocuylabs.nonno.backup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BackupCodecTest {
    private val entries =
        listOf(
            BackupEntry("nonno_family", "palette", "CIRUELA"),
            BackupEntry("nonno_family", "text_size", 2),
            BackupEntry("nonno_family", "since", 1_800_000_000_000L),
            BackupEntry("nonno_family", "scale", 1.5f),
            BackupEntry("nonno_family", "weekly_card", false),
            BackupEntry("nonno_apps", "approved", setOf("com.whatsapp", "com.example.a")),
            BackupEntry("nonno_favorites", "favorites", "+16505550101\tAna María\n+16505550102\tLuis: «tío»"),
            BackupEntry("nonno_apps", "empty", emptySet<String>()),
        )

    @Test
    fun itComesBackTheSame() {
        val code = BackupCodec.newCode()
        val sealed = BackupCodec.seal(BackupCodec.serialize(entries), code)
        val (plain, problem) = BackupCodec.open(sealed, code.lowercase().chunked(4).joinToString("-"))
        assertNull(problem)
        assertEquals(entries, BackupCodec.parse(requireNotNull(plain)))
    }

    @Test
    fun aWrongCodeOpensNothing() {
        val sealed = BackupCodec.seal(BackupCodec.serialize(entries), "ABCD2345")
        assertEquals(BackupProblem.WRONG_CODE, BackupCodec.open(sealed, "ABCD2346").second)
        assertEquals(BackupProblem.WRONG_CODE, BackupCodec.open(sealed, "short").second)
    }

    @Test
    fun aBrokenOrNewerFileSaysSo() {
        val sealed = BackupCodec.seal(BackupCodec.serialize(entries), "ABCD2345")
        assertEquals(BackupProblem.BROKEN, BackupCodec.open(sealed.copyOf(10), "ABCD2345").second)
        assertEquals(BackupProblem.BROKEN, BackupCodec.open("hello".toByteArray() + ByteArray(60), "ABCD2345").second)
        val newer = sealed.copyOf().also { it[7] = 9 }
        assertEquals(BackupProblem.NEWER, BackupCodec.open(newer, "ABCD2345").second)
        val flipped = sealed.copyOf().also { it[it.size - 1] = (it[it.size - 1] + 1).toByte() }
        assertEquals(BackupProblem.WRONG_CODE, BackupCodec.open(flipped, "ABCD2345").second)
    }

    @Test
    fun brokenContentIsRefused() {
        assertNull(BackupCodec.parse("v2\n".toByteArray()))
        assertNull(BackupCodec.parse("v1\nnot\tenough".toByteArray()))
        assertNull(BackupCodec.parse("v1\nYQ==\tYQ==\tz\t1".toByteArray()))
    }

    @Test
    fun codesReadTheSameWithLookalikes() {
        assertEquals("1100ABCD", BackupCodec.normalizeCode("il oo-abcd"))
        assertEquals(BackupCodec.CODE_LENGTH, BackupCodec.newCode().length)
    }
}
