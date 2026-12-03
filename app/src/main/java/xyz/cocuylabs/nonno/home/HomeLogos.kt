package xyz.cocuylabs.nonno.home

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import xyz.cocuylabs.nonno.apps.HomeApp

/** Real app icons for the home buttons. Nonno's own actions use drawn marks instead. */
internal object HomeLogos {
    fun packageName(
        context: Context,
        app: HomeApp,
    ): String? {
        val intent =
            when (app) {
                HomeApp.PHONE -> Intent(Intent.ACTION_DIAL)
                HomeApp.MESSAGES -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
                HomeApp.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                HomeApp.PHOTOS -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
            }
        return runCatching { intent.resolveActivity(context.packageManager)?.packageName }.getOrNull()
    }

    fun bitmap(
        context: Context,
        packageName: String,
    ): ImageBitmap? {
        val drawable =
            runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull() ?: return null
        return drawable.toBitmap(width = 192, height = 192).asImageBitmap()
    }
}
