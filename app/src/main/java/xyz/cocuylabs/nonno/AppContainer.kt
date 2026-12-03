package xyz.cocuylabs.nonno

import android.content.Context
import xyz.cocuylabs.nonno.apps.AppLauncher
import xyz.cocuylabs.nonno.apps.PackageManagerAppLauncher
import xyz.cocuylabs.nonno.clock.ClockSource
import xyz.cocuylabs.nonno.clock.SystemClockSource
import xyz.cocuylabs.nonno.help.PinVerifier
import xyz.cocuylabs.nonno.help.PlaceholderPinVerifier

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val clockSource: ClockSource = SystemClockSource()
    val appLauncher: AppLauncher = PackageManagerAppLauncher(appContext)

    // TODO: replace with a PIN chosen by the user and stored hashed (see docs/).
    val pinVerifier: PinVerifier = PlaceholderPinVerifier()
}
