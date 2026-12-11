package xyz.cocuylabs.nonno.ui

import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import org.xmlpull.v1.XmlPullParser
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R

/**
 * Launch window: the Nonno wordmark scaled to the full width, centered.
 * The system splash icon is a circle; this replaces that picture.
 */
class SplashWordmarkDrawable : Drawable() {
    private var source: Resources? = null

    private val mark: Drawable? by lazy {
        val resources = source ?: NonnoApp.instance?.resources ?: return@lazy null
        @Suppress("DEPRECATION")
        resources.getDrawable(R.drawable.nonno_wordmark).mutate()
    }

    override fun inflate(
        r: Resources,
        parser: XmlPullParser,
        attrs: AttributeSet,
        theme: Resources.Theme?,
    ) {
        super.inflate(r, parser, attrs, theme)
        source = r
    }

    override fun draw(canvas: Canvas) {
        val resources = source ?: NonnoApp.instance?.resources
        val night =
            resources != null &&
                resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                Configuration.UI_MODE_NIGHT_YES
        canvas.drawColor(if (night) NIGHT else CREAM)
        val word = mark ?: return
        val width = bounds.width()
        val height = bounds.height()
        if (width <= 0 || height <= 0) return
        val sourceWidth = word.intrinsicWidth.coerceAtLeast(1)
        val sourceHeight = word.intrinsicHeight.coerceAtLeast(1)
        val side = ((resources?.displayMetrics?.density ?: 1f) * SIDE_DP).toInt().coerceAtMost(width / 4)
        val wordWidth = width - side * 2
        val fitted = (wordWidth.toLong() * sourceHeight / sourceWidth).toInt().coerceAtMost(height)
        val top = bounds.top + (height - fitted) / 2
        word.colorFilter = PorterDuffColorFilter(if (night) CREAM else NAVY, PorterDuff.Mode.SRC_IN)
        word.setBounds(bounds.left + side, top, bounds.left + side + wordWidth, top + fitted)
        word.draw(canvas)
    }

    override fun setAlpha(alpha: Int) = Unit

    override fun setColorFilter(colorFilter: ColorFilter?) = Unit

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE

    private companion object {
        const val CREAM = 0xFFFFFCF5.toInt()
        const val NAVY = 0xFF14213D.toInt()
        const val NIGHT = 0xFF0F1B2E.toInt()
        const val SIDE_DP = 24f
    }
}
