package xyz.cocuylabs.nonno.apps

import java.util.Locale

data class StorageSnapshot(
    val freeBytes: Long,
    val totalBytes: Long,
)

/** Gigabytes with one decimal, in the given locale. Negative sizes show as zero. */
fun formatStorageAmount(
    bytes: Long,
    locale: Locale,
): String {
    val safe = bytes.coerceAtLeast(0)
    val gigabytes = safe.toDouble() / BYTES_PER_GIGABYTE
    return String.format(locale, "%.1f", gigabytes)
}

private const val BYTES_PER_GIGABYTE = 1024.0 * 1024.0 * 1024.0
