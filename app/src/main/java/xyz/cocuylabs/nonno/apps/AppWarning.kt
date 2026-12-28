package xyz.cocuylabs.nonno.apps

import androidx.annotation.StringRes
import xyz.cocuylabs.nonno.R

/** The danger note a new app gets on its screen, in its notification and in Settings → Apps. */
internal enum class AppWarning(
    @param:StringRes val title: Int,
    @param:StringRes val body: Int,
    @param:StringRes val tellBody: Int,
) {
    REMOTE_CONTROL(R.string.apps_remote_title, R.string.apps_remote_warning, R.string.apps_remote_tell_body),
    WHATSAPP_COPY(R.string.apps_copy_title, R.string.apps_copy_warning, R.string.apps_copy_tell_body),
    ;

    companion object {
        fun of(
            packageName: String,
            label: String?,
        ): AppWarning? =
            when {
                RemoteControlApps.matches(packageName) -> REMOTE_CONTROL
                WhatsAppCopies.matches(packageName, label) -> WHATSAPP_COPY
                else -> null
            }
    }
}
