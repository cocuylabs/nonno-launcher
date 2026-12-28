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

/**
 * The Dynamic Header's «almost full»: under 1 GB or under 5 % free, measured on the phone. A size Android would not
 * give (zero total) never warns.
 */
fun StorageSnapshot.almostFull(): Boolean =
    totalBytes > 0 && freeBytes >= 0 && (freeBytes < ONE_GIGABYTE || freeBytes * 100 < totalBytes * ALMOST_FULL_PERCENT)

private const val BYTES_PER_GIGABYTE = 1024.0 * 1024.0 * 1024.0
private const val ONE_GIGABYTE = 1024L * 1024L * 1024L
private const val ALMOST_FULL_PERCENT = 5
