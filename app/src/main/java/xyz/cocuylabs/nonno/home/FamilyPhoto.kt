package xyz.cocuylabs.nonno.home

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import xyz.cocuylabs.nonno.family.FamilySettings

/**
 * Every change to the family photo goes through here (plan 021), so the lock screen follows it: a new photo
 * replaces the lock screen when that is on, and removing the photo also takes it off the lock screen (rule 8).
 */
internal class FamilyPhoto(
    context: Context,
    private val background: HomeBackground,
    private val settings: FamilySettings,
) {
    private val appContext = context.applicationContext

    fun pick(
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        val saved = background.save(resolver, uri)
        if (saved &&
            settings.photoOnLockScreen.value
        ) {
            background.photo.value?.let { LockScreenPhoto.set(appContext, it) }
        }
        return saved
    }

    fun remove() {
        background.clear()
        if (settings.photoOnLockScreen.value) {
            LockScreenPhoto.clear(appContext)
            settings.setPhotoOnLockScreen(false)
        }
    }

    /** False when there is no photo or the phone did not allow it; the setting then stays as it was. */
    fun setOnLockScreen(on: Boolean): Boolean {
        if (!on) {
            LockScreenPhoto.clear(appContext)
            settings.setPhotoOnLockScreen(false)
            return true
        }
        val photo = background.photo.value ?: return false
        val done = LockScreenPhoto.set(appContext, photo)
        if (done) settings.setPhotoOnLockScreen(true)
        return done
    }
}
