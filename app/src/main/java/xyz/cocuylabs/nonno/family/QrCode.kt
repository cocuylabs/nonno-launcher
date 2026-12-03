package xyz.cocuylabs.nonno.family

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/** Navy squares on a cream field, so the code stays readable in either theme. */
internal fun pairingQr(
    payload: String,
    size: Int = QR_PIXELS,
): ImageBitmap {
    val hints =
        mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        )
    val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints)
    val bitmap = createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap[x, y] = if (matrix.get(x, y)) INK else PAPER
        }
    }
    return bitmap.asImageBitmap()
}

private const val QR_PIXELS = 512
private const val INK = 0xFF14213D.toInt()
private const val PAPER = 0xFFFFFCF5.toInt()
