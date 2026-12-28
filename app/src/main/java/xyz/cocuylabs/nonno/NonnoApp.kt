package xyz.cocuylabs.nonno

import android.app.Application
import xyz.cocuylabs.nonno.checkin.CheckInAlarms
import xyz.cocuylabs.nonno.medicine.MedicineAlarms
import xyz.cocuylabs.nonno.phone.DialerRole

class NonnoApp : Application() {
    /** Manual dependency container. Small on purpose; move to Hilt only if it grows. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = AppContainer(this)
        container.appWatch.start()
        container.deliveryWindows.ensureScheduled()
        MedicineAlarms.scheduleNext(this, container.medicines.medicines.value)
        CheckInAlarms.schedule(this, container.checkIn.state.value)
        container.trialStore.startIfNeeded()
        container.trialStore.markPurchasedWhilePaidUpfront(BuildConfig.PAID_UPFRONT)
        // Plan 003: if the person switched phone apps in Android settings, Nonno's dial screen goes back off.
        DialerRole.sync(this)
    }

    companion object {
        /** Set before any window draws, so the launch wordmark can load its artwork. */
        var instance: NonnoApp? = null
            private set
    }
}
