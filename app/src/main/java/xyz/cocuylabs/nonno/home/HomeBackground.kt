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

/**
 * One reduced home photo, kept in the app's private files. Nothing is uploaded.
 * The clock, the names, and the fixed bar sit on a tinted plate. The photo shows through it.
 */
class HomeBackground(
    context: Context,
) {
    private val filesDir = context.applicationContext.filesDir

    private val file = File(filesDir, FILE_NAME)
    private val _photo = MutableStateFlow(load())

    val photo: StateFlow<Bitmap?> = _photo.asStateFlow()

    fun save(
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        val decoded = runCatching { decode(resolver, uri) }.getOrNull() ?: return false
        return publish(decoded)
    }

    fun clear() {
        file.delete()
        File(filesDir, "$FILE_NAME.tmp").delete()
        _photo.value = null
    }

    private fun load(): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        return BitmapFactory.decodeFile(file.absolutePath)
    }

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

    private fun publish(bitmap: Bitmap): Boolean {
        val temporary = File(filesDir, "$FILE_NAME.tmp")
        val written =
            runCatching {
                temporary.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
            }.getOrDefault(false)
        if (!written || temporary.length() == 0L) {
            temporary.delete()
            bitmap.recycle()
            return false
        }
        if (file.exists() && !file.delete()) {
            temporary.delete()
            bitmap.recycle()
            return false
        }
        if (!temporary.renameTo(file)) {
            val copied = runCatching { temporary.copyTo(file, overwrite = true) }.isSuccess
            temporary.delete()
            if (!copied) {
                bitmap.recycle()
                return false
            }
        }
        _photo.value = bitmap
        return true
    }

    private companion object {
        const val FILE_NAME = "home-background.jpg"
        const val QUALITY = 85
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
