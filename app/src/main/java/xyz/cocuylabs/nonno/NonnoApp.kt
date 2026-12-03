package xyz.cocuylabs.nonno

import android.app.Application

class NonnoApp : Application() {
    /** Manual dependency container. Small on purpose; move to Hilt only if it grows. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.appWatch.start()
        container.deliveryWindows.ensureScheduled()
    }
}
