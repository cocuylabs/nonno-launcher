package xyz.cocuylabs.nonno.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.edit
import xyz.cocuylabs.nonno.MainActivity
import kotlin.system.exitProcess

/**
 * What a backup carries (plan 017, step 1): the home screen, allowed apps, numbers, favorites, reminders, the
 * secret word and settings. Never the PIN, the recovery code, the pairing secret (D3), the trial, or what only
 * makes sense on this phone (call log, delivery window, setup progress, region).
 */
internal object BackupScope {
    /** Files saved whole. */
    val WHOLE =
        listOf(
            "nonno_family",
            "nonno_favorites",
            "nonno_medicine",
            "nonno_secret_word",
            "nonno_checkin",
            "nonno_safety",
        )

    /** Files where only some keys travel: the apps the helper allowed, not this phone's install history. */
    val PARTIAL = mapOf("nonno_apps" to setOf("approved"))

    fun allows(
        file: String,
        key: String,
    ): Boolean = file in WHOLE || PARTIAL[file]?.contains(key) == true

    fun collect(context: Context): List<BackupEntry> =
        (WHOLE + PARTIAL.keys).flatMap { file ->
            context
                .getSharedPreferences(file, Context.MODE_PRIVATE)
                .all
                .filter { (key, value) -> value != null && allows(file, key) }
                .map { (key, value) -> BackupEntry(file, key, requireNotNull(value)) }
        }

    /** What the restore screen shows before anything changes (rule 8). */
    fun summary(entries: List<BackupEntry>): BackupSummary {
        fun lines(
            file: String,
            key: String,
        ): Int =
            (entries.firstOrNull { it.file == file && it.key == key }?.value as? String)?.lines()?.count {
                it
                    .isNotBlank()
            }
                ?: 0
        return BackupSummary(
            favorites = lines("nonno_favorites", "favorites"),
            medicines = lines("nonno_medicine", "medicines"),
            apps =
                (entries.firstOrNull { it.file == "nonno_apps" && it.key == "approved" }?.value as? Set<*>)?.size ?: 0,
            settings = entries.count { it.file == "nonno_family" },
        )
    }

    /**
     * Writes the backup over this phone's values, file by file with commit, then starts Nonno again so every store
     * reads the new values. Only keys inside the scope are touched.
     */
    fun restore(
        context: Context,
        entries: List<BackupEntry>,
    ) {
        val app = context.applicationContext
        val byFile = entries.filter { allows(it.file, it.key) }.groupBy { it.file }
        (WHOLE + PARTIAL.keys).forEach { file ->
            app.getSharedPreferences(file, Context.MODE_PRIVATE).edit(commit = true) {
                if (file in WHOLE) clear() else PARTIAL[file].orEmpty().forEach { remove(it) }
                byFile[file].orEmpty().forEach { entry ->
                    when (val value = entry.value) {
                        is String -> putString(entry.key, value)
                        is Int -> putInt(entry.key, value)
                        is Long -> putLong(entry.key, value)
                        is Float -> putFloat(entry.key, value)
                        is Boolean -> putBoolean(entry.key, value)
                        is Set<*> -> putStringSet(entry.key, value.filterIsInstance<String>().toSet())
                    }
                }
            }
        }
        app.startActivity(
            Intent(
                app,
                MainActivity::class.java,
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        exitProcess(0)
    }

    fun write(
        context: Context,
        uri: Uri,
        bytes: ByteArray,
    ): Boolean =
        runCatching {
            context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) } != null
        }.getOrDefault(false)

    /** A backup is a few kilobytes; anything far bigger is not one. */
    private const val MAX_BYTES = 1_000_000

    fun read(
        context: Context,
        uri: Uri,
    ): ByteArray? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readNBytesCompat(MAX_BYTES + 1)
                bytes.takeIf { it.size <= MAX_BYTES }
            }
        }.getOrNull()

    private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (out.size() < limit) {
            val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
            if (read < 0) break
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }
}

data class BackupSummary(
    val favorites: Int,
    val medicines: Int,
    val apps: Int,
    val settings: Int,
)
