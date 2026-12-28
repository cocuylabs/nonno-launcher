package xyz.cocuylabs.nonno.magnifier

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/**
 * The magnifier (plan 011): the camera, bigger, with buttons instead of pinches (D3). Its own activity so the
 * camera follows this screen's lifecycle and closes the moment the person leaves; the home button still goes home.
 */
class MagnifierActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        setContent {
            NonnoThemeFrom(container.familySettings) {
                MagnifierScreen(onBack = { finish() })
            }
        }
    }

    companion object {
        /** A phone without a camera never shows the button (rule 6). */
        fun available(context: Context): Boolean =
            runCatching {
                context.packageManager.hasSystemFeature(
                    PackageManager.FEATURE_CAMERA_ANY,
                )
            }.getOrDefault(false)

        fun open(context: Context): Boolean =
            runCatching { context.startActivity(Intent(context, MagnifierActivity::class.java)) }.isSuccess
    }
}
