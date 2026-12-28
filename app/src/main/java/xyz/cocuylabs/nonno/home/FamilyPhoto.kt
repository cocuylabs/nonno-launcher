package xyz.cocuylabs.nonno.home

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import xyz.cocuylabs.nonno.family.FamilySettings

/**
 * Every change to the family photos goes through here (plan 021), so the lock screen follows it: it shows the
 * photo on the home screen when the helper turned it on, a change to that photo replaces it there, and removing
 * the last photo also takes it off the lock screen (rule 8). The lock screen does not change by itself each day.
 */
internal class FamilyPhoto(
    context: Context,
    private val background: HomeBackground,
    private val settings: FamilySettings,
) {
    private val appContext = context.applicationContext

    /** Adds a photo at the end of the list. */
    fun add(
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        val hadNone = background.names.value.isEmpty()
        val saved = background.add(resolver, uri)
        if (saved && hadNone) followOnLockScreen()
        return saved
    }

    /** The Classic home's «Cambiar la foto»: replaces the photo on the home screen now. */
    fun replaceShown(
        resolver: ContentResolver,
        uri: Uri,
    ): Boolean {
        val saved = background.replace(background.shown.value, resolver, uri)
        if (saved) followOnLockScreen()
        return saved
    }

    fun remove(index: Int) {
        val wasShown = index == background.shown.value
        background.remove(index)
        if (wasShown) followOnLockScreen()
    }

    /** The Classic home's «Quitar la foto»: removes the photo on the home screen now. */
    fun removeShown() = remove(background.shown.value)

    fun move(
        index: Int,
        delta: Int,
    ) {
        background.move(index, delta)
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

    private fun followOnLockScreen() {
        if (!settings.photoOnLockScreen.value) return
        val photo = background.photo.value
        if (photo != null) {
            LockScreenPhoto.set(appContext, photo)
        } else {
            LockScreenPhoto.clear(appContext)
            settings.setPhotoOnLockScreen(false)
        }
    }
}
