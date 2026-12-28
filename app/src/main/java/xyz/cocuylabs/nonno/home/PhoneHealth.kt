package xyz.cocuylabs.nonno.home

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import xyz.cocuylabs.nonno.apps.StorageSnapshot
import xyz.cocuylabs.nonno.apps.almostFull
import xyz.cocuylabs.nonno.family.callScreeningHeld
import xyz.cocuylabs.nonno.ui.features.HeaderSlot

/**
 * What the phone says about itself (plan 004). Each field is null when Android would not say: an unknown never
 * becomes a warning (rules 6 and 11).
 */
internal data class PhoneReading(
    val silent: Boolean? = null,
    val doNotDisturb: Boolean? = null,
    val airplane: Boolean? = null,
    val batteryPercent: Int? = null,
    val charging: Boolean? = null,
    val noInternet: Boolean? = null,
    /** Android took the call filter away from Nonno, or its notifications are off: calls ring with no warning. */
    val callsUnwarned: Boolean? = null,
    val storage: StorageSnapshot? = null,
)

/** Which Dynamic Header notices the helper keeps on. All start on: they warn of a problem (`INTEGRATION.md`). */
data class PhoneNoticeToggles(
    val silent: Boolean = true,
    val airplane: Boolean = true,
    val battery: Boolean = true,
    val internet: Boolean = true,
    val protection: Boolean = true,
    val storage: Boolean = true,
    val dangerApp: Boolean = true,
    val riskyCall: Boolean = true,
    val access: Boolean = true,
)

/** A problem the Dynamic Header can name, with its fixed priority. */
internal enum class PhoneProblem(
    val slot: HeaderSlot,
) {
    AIRPLANE(HeaderSlot.NO_SIGNAL),
    PROTECTION_OFF(HeaderSlot.PROTECTION_OFF),
    SILENT(HeaderSlot.SILENT),
    DO_NOT_DISTURB(HeaderSlot.SILENT),
    LOW_BATTERY(HeaderSlot.LOW_BATTERY),

    // Calls still work without internet, so it sits under the check-in, which it would otherwise hide all day
    // for someone with no data plan away from home.
    NO_INTERNET(HeaderSlot.NO_INTERNET),
    STORAGE_FULL(HeaderSlot.STORAGE_FULL),
}

internal object PhoneHealth {
    /** Plan 004, Abierto: 15 % and not charging. */
    const val LOW_BATTERY_PERCENT = 15

    /** The problems the phone confirms, highest priority first. Do not disturb wins over plain silence. */
    fun problems(
        reading: PhoneReading,
        toggles: PhoneNoticeToggles,
    ): List<PhoneProblem> =
        buildList {
            if (toggles.airplane && reading.airplane == true) add(PhoneProblem.AIRPLANE)
            if (toggles.protection && reading.callsUnwarned == true) add(PhoneProblem.PROTECTION_OFF)
            if (toggles.silent) {
                when {
                    reading.doNotDisturb == true -> add(PhoneProblem.DO_NOT_DISTURB)
                    reading.silent == true -> add(PhoneProblem.SILENT)
                }
            }
            val battery = reading.batteryPercent
            if (toggles.battery && battery != null && battery <= LOW_BATTERY_PERCENT && reading.charging == false) {
                add(PhoneProblem.LOW_BATTERY)
            }
            if (toggles.internet && reading.noInternet == true && reading.airplane != true) {
                add(PhoneProblem.NO_INTERNET)
            }
            if (toggles.storage && reading.storage?.almostFull() == true) add(PhoneProblem.STORAGE_FULL)
        }.sortedBy { it.slot.ordinal }
}

/** Reads each field on its own; one that fails stays null and never warns. */
internal fun readPhone(
    context: Context,
    lostNetwork: Network? = null,
): PhoneReading {
    val audio = runCatching { context.getSystemService(AudioManager::class.java) }.getOrNull()
    val silent =
        runCatching {
            audio?.let {
                it.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
                    it.getStreamVolume(AudioManager.STREAM_RING) == 0
            }
        }.getOrNull()
    val dnd =
        runCatching {
            context.getSystemService(NotificationManager::class.java)?.currentInterruptionFilter?.let {
                it != NotificationManager.INTERRUPTION_FILTER_ALL &&
                    it != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
            }
        }.getOrNull()
    val airplane =
        runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0,
            ) != 0
        }.getOrNull()
    val battery =
        runCatching {
            ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.getOrNull()
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    return PhoneReading(
        noInternet = readNoInternet(context, lostNetwork),
        silent = silent,
        doNotDisturb = dnd,
        airplane = airplane,
        batteryPercent = if (level >= 0 && scale > 0) level * PERCENT / scale else null,
        charging =
            when (status) {
                -1 -> null
                else -> status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            },
        callsUnwarned = readCallsUnwarned(context),
        storage =
            runCatching {
                val stat = StatFs(Environment.getDataDirectory().absolutePath)
                StorageSnapshot(stat.availableBytes, stat.totalBytes)
            }.getOrNull(),
    )
}

/**
 * True when calls would ring with no warning: Android took the call filter away (Android 10 and later, where the
 * filter is a role), or Nonno's notifications are off. Unknown stays null and never warns (rule 6).
 */
private fun readCallsUnwarned(context: Context): Boolean? {
    val screening = runCatching { callScreeningHeld(context) }.getOrNull()
    val notifications = runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }.getOrNull()
    if (screening == false || notifications == false) return true
    return if (screening == null && notifications == null) null else false
}

/**
 * True only when Android has no network that offers internet. A network that is there but not working (a hotel
 * login page) does not warn: saying «no internet» with internet would break rule 11, so this under-warns.
 * Right after [lostNetwork] goes, Android can still report it as active (seen on the emulator), so it counts as gone.
 */
private fun readNoInternet(
    context: Context,
    lostNetwork: Network?,
): Boolean? =
    runCatching {
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return@runCatching null
        val network = connectivity.activeNetwork?.takeIf { it != lostNetwork } ?: return@runCatching true
        val capabilities = connectivity.getNetworkCapabilities(network) ?: return@runCatching null
        !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrNull()

/**
 * The phone's state, read again whenever the sound, Do not disturb, airplane mode, the battery or the network
 * changes, and each time the home comes back to the front (the call filter, the notifications and the space have no
 * broadcast of their own).
 */
@Composable
internal fun rememberPhoneReading(): State<PhoneReading> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(runCatching { readPhone(context) }.getOrDefault(PhoneReading())) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    state.value = runCatching { readPhone(context) }.getOrDefault(PhoneReading())
                }
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    DisposableEffect(context) {
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    receiverContext: Context,
                    intent: Intent,
                ) {
                    state.value = runCatching { readPhone(context) }.getOrDefault(PhoneReading())
                }
            }
        val filter =
            IntentFilter().apply {
                addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
                // Not public, but Android sends it when the ringer volume moves; a ringer at zero is silent too.
                addAction(VOLUME_CHANGED_ACTION)
                addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
                addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
        val registered =
            runCatching {
                ContextCompat.registerReceiver(
                    context,
                    receiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED,
                )
            }.isSuccess
        val main = Handler(Looper.getMainLooper())
        val connectivity = runCatching { context.getSystemService(ConnectivityManager::class.java) }.getOrNull()
        val network =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = reread()

                override fun onLost(network: Network) = reread(lost = network)

                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) = reread()

                private fun reread(lost: Network? = null) {
                    state.value = runCatching { readPhone(context, lost) }.getOrDefault(PhoneReading())
                }
            }
        val watching =
            connectivity != null && runCatching { connectivity.registerDefaultNetworkCallback(network, main) }.isSuccess
        onDispose {
            if (watching) {
                val stopped = runCatching { connectivity.unregisterNetworkCallback(network) }
                if (stopped.isFailure) state.value = PhoneReading()
            }
            if (registered) {
                val unregistered = runCatching { context.unregisterReceiver(receiver) }
                if (unregistered.isFailure) state.value = PhoneReading()
            }
        }
    }
    return state
}

private const val PERCENT = 100
private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
