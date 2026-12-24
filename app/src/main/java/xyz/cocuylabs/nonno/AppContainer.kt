package xyz.cocuylabs.nonno

import android.content.Context
import xyz.cocuylabs.nonno.apps.AppDirectory
import xyz.cocuylabs.nonno.apps.AppLauncher
import xyz.cocuylabs.nonno.apps.AppWatch
import xyz.cocuylabs.nonno.apps.PackageManagerAppLauncher
import xyz.cocuylabs.nonno.apps.QuarantineStore
import xyz.cocuylabs.nonno.checkin.CheckInStore
import xyz.cocuylabs.nonno.clock.ClockSource
import xyz.cocuylabs.nonno.clock.SystemClockSource
import xyz.cocuylabs.nonno.delivery.DeliveryWindowStore
import xyz.cocuylabs.nonno.family.AccessWatch
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.family.FavoritesStore
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.SafetyStore
import xyz.cocuylabs.nonno.family.SecretWordStore
import xyz.cocuylabs.nonno.family.SharedPrefsPairingStore
import xyz.cocuylabs.nonno.help.HashedPinStore
import xyz.cocuylabs.nonno.help.PinAttemptStore
import xyz.cocuylabs.nonno.help.PinStore
import xyz.cocuylabs.nonno.help.SharedPrefsPinAttemptStore
import xyz.cocuylabs.nonno.help.SharedPrefsPinRecordStore
import xyz.cocuylabs.nonno.home.FamilyPhoto
import xyz.cocuylabs.nonno.home.HomeBackground
import xyz.cocuylabs.nonno.medicine.MedicineStore
import xyz.cocuylabs.nonno.remote.ChangeInbox
import xyz.cocuylabs.nonno.setup.SetupStore
import xyz.cocuylabs.nonno.trial.TrialStore

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val clockSource: ClockSource = SystemClockSource()
    val appLauncher: AppLauncher = PackageManagerAppLauncher(appContext)

    val pinStore: PinStore = HashedPinStore(SharedPrefsPinRecordStore(appContext))
    val pinAttempts: PinAttemptStore = SharedPrefsPinAttemptStore(appContext, SharedPrefsPinAttemptStore.PIN_PREFS)
    val recoveryAttempts: PinAttemptStore =
        SharedPrefsPinAttemptStore(appContext, SharedPrefsPinAttemptStore.RECOVERY_PREFS)
    val pairingStore: PairingStore = SharedPrefsPairingStore(appContext)
    val familySettings: FamilySettings = FamilySettings(appContext)
    val homeBackground: HomeBackground = HomeBackground(appContext)
    val deliveryWindows: DeliveryWindowStore = DeliveryWindowStore(appContext)
    val quarantineStore: QuarantineStore = QuarantineStore(appContext)
    internal val appDirectory: AppDirectory = AppDirectory(appContext)
    internal val appWatch: AppWatch = AppWatch(appContext, quarantineStore, appDirectory)
    internal val safetyStore: SafetyStore = SafetyStore(appContext)
    internal val accessWatch: AccessWatch = AccessWatch(appContext, safetyStore)
    internal val trialStore: TrialStore = TrialStore(appContext)
    internal val familyPhoto: FamilyPhoto = FamilyPhoto(appContext, homeBackground, familySettings)
    val setupStore: SetupStore = SetupStore(appContext)
    val favorites: FavoritesStore = FavoritesStore(appContext)
    val medicines: MedicineStore = MedicineStore(appContext)
    val secretWord: SecretWordStore = SecretWordStore(appContext)
    val checkIn: CheckInStore = CheckInStore(appContext)
    val changes: ChangeInbox = ChangeInbox(appContext)

    init {
        familySettings.settlePhotoPlace(hadPhotoBefore = homeBackground.photo.value != null)
    }
}
