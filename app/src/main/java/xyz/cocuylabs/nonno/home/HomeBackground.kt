package xyz.cocuylabs.nonno.home

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import java.time.LocalDate

/**
 * The family photos (plan 021): up to [PhotoCarousel.MAX] reduced copies in the app's private files, in the
 * helper's order. Nothing is uploaded. Only today's photo is kept decoded ([photo]); the full-size view and the
 * list decode the others when they are looked at, so ten photos do not sit in memory.
 */
class HomeBackground(
    context: Context,
) {
    private val filesDir = context.applicationContext.filesDir
    private val orderFile = File(filesDir, ORDER_FILE)
    private val _names = MutableStateFlow(readNames())
    private var day = LocalDate.now().toEpochDay()
    private val _shown = MutableStateFlow(-1)
    private val _photo = MutableStateFlow<Bitmap?>(null)

    /** The photos' file names, in order. Their count is what the screens need; the names stay private files. */
    val names: StateFlow<List<String>> = _names.asStateFlow()

    /** The place in [names] of the photo on the home screen today, or -1 without photos. */
    val shown: StateFlow<Int> = _shown.asStateFlow()

    /** Today's photo on the home screen and the lock screen. */
    val photo: StateFlow<Bitmap?> = _photo.asStateFlow()

    init {
        pickForDay()
    }

    /** The home screen calls this when the date changes, so the photo moves on once a day. */
    fun showDay(epochDay: Long) {
        if (epochDay == day && (_shown.value >= 0) == _names.value.isNotEmpty()) return
        day = epochDay
        pickForDay()
    }

    /** Adds a photo at the end. False when the list is full or the photo cannot be read. */
    fun add(
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        if (_names.value.size >= PhotoCarousel.MAX) return false
        val decoded = runCatching { decode(resolver, uri) }.getOrNull() ?: return false
        val name = newName()
        if (!write(decoded, name)) return false
        val shownBefore = _names.value.getOrNull(_shown.value)
        writeOrder(_names.value + name)
        keepShowing(shownBefore, decoded, name)
        return true
    }

    /** Replaces the photo at [index], keeping its place. */
    fun replace(
        index: Int,
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        val old = _names.value.getOrNull(index) ?: return add(resolver, uri)
        val decoded = runCatching { decode(resolver, uri) }.getOrNull() ?: return false
        val name = newName()
        if (!write(decoded, name)) return false
        writeOrder(_names.value.toMutableList().also { it[index] = name })
        File(filesDir, old).delete()
        if (index == _shown.value) {
            _photo.value = decoded
        } else {
            decoded.recycle()
        }
        return true
    }

    fun remove(index: Int) {
        val name = _names.value.getOrNull(index) ?: return
        writeOrder(_names.value - name)
        File(filesDir, name).delete()
        pickForDay(again = true)
    }

    fun move(
        index: Int,
        delta: Int,
    ) {
        val moved = PhotoCarousel.move(_names.value, index, delta)
        if (moved == _names.value) return
        writeOrder(moved)
        pickForDay(again = true)
    }

    fun clear() {
        _names.value.forEach { File(filesDir, it).delete() }
        File(filesDir, PhotoCarousel.LEGACY).delete()
        orderFile.delete()
        _names.value = emptyList()
        _shown.value = -1
        _photo.value = null
    }

    /** One photo of the list, decoded now, smaller when [maxEdge] asks; null when it is gone or broken. */
    fun load(
        index: Int,
        maxEdge: Int = HomePhotoScale.MAX_EDGE,
    ): Bitmap? {
        val name = _names.value.getOrNull(index) ?: return null
        return decodeFile(File(filesDir, name), maxEdge)
    }

    /**
     * Today's place in the list; a photo that will not open is skipped and the next one shows (rule 6). [again]
     * decodes even when the place did not move, because a removal or a move changed which photo sits there.
     */
    private fun pickForDay(again: Boolean = false) {
        val names = _names.value
        val start = PhotoCarousel.indexFor(names.size, day)
        if (start < 0) {
            _shown.value = -1
            _photo.value = null
            return
        }
        for (step in names.indices) {
            val index = (start + step) % names.size
            if (!again && index == _shown.value && _photo.value != null) return
            val bitmap = decodeFile(File(filesDir, names[index]), HomePhotoScale.MAX_EDGE) ?: continue
            _shown.value = index
            _photo.value = bitmap
            return
        }
        _shown.value = -1
        _photo.value = null
    }

    /** After an add, the home keeps the photo it had; a first photo shows right away. */
    private fun keepShowing(
        shownBefore: String?,
        added: Bitmap,
        addedName: String,
    ) {
        if (shownBefore == null) {
            _shown.value = _names.value.indexOf(addedName)
            _photo.value = added
            return
        }
        added.recycle()
        _shown.value = _names.value.indexOf(shownBefore)
    }

    private fun readNames(): List<String> {
        val stored =
            runCatching { if (orderFile.exists()) orderFile.readLines() else null }.getOrNull()
        return PhotoCarousel.read(stored) { name ->
            File(filesDir, name).let { it.exists() && it.length() > 0L }
        }
    }

    private fun writeOrder(names: List<String>) {
        val temporary = File(filesDir, "$ORDER_FILE.tmp")
        try {
            temporary.writeText(names.joinToString("\n"))
            if (!temporary.renameTo(orderFile)) temporary.copyTo(orderFile, overwrite = true)
        } catch (_: IOException) {
            // Memory still follows the change; the next start reads what is on disk, and every listed file is real.
        } finally {
            temporary.delete()
        }
        _names.value = names
    }

    private fun newName(): String {
        var stamp = System.currentTimeMillis()
        while (File(filesDir, "home-photo-${stamp.toString(RADIX)}.jpg").exists()) stamp++
        return "home-photo-${stamp.toString(RADIX)}.jpg"
    }

    private fun decodeFile(
        file: File,
        maxEdge: Int,
    ): Bitmap? =
        runCatching {
            if (!file.exists() || file.length() == 0L) return@runCatching null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val options =
                BitmapFactory.Options().apply {
                    inSampleSize = HomePhotoScale.sampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
                }
            BitmapFactory.decodeFile(file.absolutePath, options)
        }.getOrNull()

    private fun decode(
        resolver: ContentResolver,
        uri: Uri,
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val sampled =
            BitmapFactory.Options().apply {
                inSampleSize = HomePhotoScale.sampleSize(bounds.outWidth, bounds.outHeight)
            }
        val raw =
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, sampled) }
                ?: return null
        return fit(turn(raw, readOrientation(resolver, uri)))
    }

    private fun readOrientation(
        resolver: ContentResolver,
        uri: Uri,
    ): Int =
        runCatching {
            resolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

    private fun write(
        bitmap: Bitmap,
        name: String,
    ): Boolean {
        val file = File(filesDir, name)
        val temporary = File(filesDir, "$name.tmp")
        val written =
            runCatching {
                temporary.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
            }.getOrDefault(false)
        val moved =
            written &&
                temporary.length() > 0L &&
                (temporary.renameTo(file) || runCatching { temporary.copyTo(file, overwrite = true) }.isSuccess)
        temporary.delete()
        if (!moved) {
            file.delete()
            bitmap.recycle()
        }
        return moved
    }

    private companion object {
        const val ORDER_FILE = "home-photos.txt"
        const val QUALITY = 85
        const val RADIX = 36
    }
}

/** How far a picked photo is reduced before it is stored. Pure, so the limits stay tested. */
internal object HomePhotoScale {
    const val MAX_EDGE = 1080

    fun sampleSize(
        width: Int,
        height: Int,
        maxEdge: Int = MAX_EDGE,
    ): Int {
        if (width <= 0 || height <= 0 || maxEdge <= 0) return 1
        var sample = 1
        val limit = maxEdge.toLong() * 2
        while (sample < MAX_SAMPLE && (width.toLong() / sample > limit || height.toLong() / sample > limit)) {
            sample *= 2
        }
        return sample
    }

    fun fittedSize(
        width: Int,
        height: Int,
        maxEdge: Int = MAX_EDGE,
    ): Pair<Int, Int> {
        if (width <= 0 || height <= 0 || maxEdge <= 0) return 0 to 0
        val longEdge = maxOf(width, height)
        if (longEdge <= maxEdge) return width to height
        val scale = maxEdge.toDouble() / longEdge.toDouble()
        return (width * scale).toInt().coerceAtLeast(1) to (height * scale).toInt().coerceAtLeast(1)
    }

    private const val MAX_SAMPLE = 64
}

private fun turn(
    source: Bitmap,
    orientation: Int,
): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> {
            matrix.postRotate(90f)
        }

        ExifInterface.ORIENTATION_ROTATE_180 -> {
            matrix.postRotate(180f)
        }

        ExifInterface.ORIENTATION_ROTATE_270 -> {
            matrix.postRotate(270f)
        }

        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
            matrix.preScale(-1f, 1f)
        }

        ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
            matrix.preScale(1f, -1f)
        }

        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.preScale(-1f, 1f)
        }

        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.preScale(-1f, 1f)
        }

        else -> {
            return source
        }
    }
    val turned = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    if (turned != source) source.recycle()
    return turned
}

private fun fit(source: Bitmap): Bitmap {
    val (width, height) = HomePhotoScale.fittedSize(source.width, source.height)
    if (width <= 0 || height <= 0 || (width == source.width && height == source.height)) return source
    val scaled = source.scale(width, height)
    if (scaled != source) source.recycle()
    return scaled
}
