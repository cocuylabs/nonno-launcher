package xyz.cocuylabs.nonno.home

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap

/**
 * Plan 021, D2: the family photo on the phone's own lock screen. Nonno cannot read the wallpaper that was there
 * before without a sensitive permission, so taking it off goes back to the phone's factory lock screen. A phone
 * that does not allow it answers false and nothing changes (rule 6).
 */
internal object LockScreenPhoto {
    fun set(
        context: Context,
        photo: Bitmap,
    ): Boolean =
        runCatching {
            val manager = WallpaperManager.getInstance(context)
            if (!manager.isWallpaperSupported || !manager.isSetWallpaperAllowed) return false
            manager.setBitmap(photo, null, true, WallpaperManager.FLAG_LOCK) != 0
        }.getOrDefault(false)

    fun clear(context: Context): Boolean =
        runCatching {
            WallpaperManager.getInstance(context).clear(WallpaperManager.FLAG_LOCK)
            true
        }.getOrDefault(false)
}
