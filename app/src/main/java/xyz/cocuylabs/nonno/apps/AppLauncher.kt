package xyz.cocuylabs.nonno.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.MediaStore

/** The real apps behind the home-screen tiles. */
enum class HomeApp { PHONE, MESSAGES, CAMERA, PHOTOS }

interface AppLauncher {
    /** Returns true if an app was found and started. */
    fun launch(app: HomeApp): Boolean
}

class PackageManagerAppLauncher(
    private val context: Context,
) : AppLauncher {
    override fun launch(app: HomeApp): Boolean {
        val intent = intentFor(app).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) == null) return false
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun intentFor(app: HomeApp): Intent =
        when (app) {
            HomeApp.PHONE -> Intent(Intent.ACTION_DIAL)
            HomeApp.MESSAGES -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
            HomeApp.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            HomeApp.PHOTOS -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
        }
}
