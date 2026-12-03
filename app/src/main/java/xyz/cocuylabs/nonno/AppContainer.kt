package xyz.cocuylabs.nonno

import android.content.Context
import xyz.cocuylabs.nonno.apps.AppLauncher
import xyz.cocuylabs.nonno.apps.PackageManagerAppLauncher
import xyz.cocuylabs.nonno.clock.ClockSource
import xyz.cocuylabs.nonno.clock.SystemClockSource
import xyz.cocuylabs.nonno.help.HashedPinStore
import xyz.cocuylabs.nonno.help.PinStore
import xyz.cocuylabs.nonno.help.SharedPrefsPinRecordStore

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val clockSource: ClockSource = SystemClockSource()
    val appLauncher: AppLauncher = PackageManagerAppLauncher(appContext)

    val pinStore: PinStore = HashedPinStore(SharedPrefsPinRecordStore(appContext))
}
