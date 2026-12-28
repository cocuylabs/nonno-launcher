package xyz.cocuylabs.nonno.home

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.HeaderNotice

/** The Dynamic Header words and fix for each phone problem (plan 004). Nonno never turns off airplane mode or Do not disturb itself. */
@Composable
internal fun phoneNotices(problems: List<PhoneProblem>): List<HeaderNotice> {
    val context = LocalContext.current
    return problems.map { problem ->
        when (problem) {
            PhoneProblem.AIRPLANE -> {
                HeaderNotice(
                    problem.slot,
                    stringResource(R.string.notice_airplane_title),
                    stringResource(R.string.notice_airplane_status),
                    R.drawable.ic_band_airplane,
                    action = stringResource(R.string.notice_airplane_action),
                ) { PhoneFixes.open(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS) }
            }

            PhoneProblem.SILENT -> {
                HeaderNotice(
                    problem.slot,
                    stringResource(R.string.notice_silent_title),
                    stringResource(R.string.notice_silent_status),
                    R.drawable.ic_band_silent,
                    action = stringResource(R.string.notice_silent_action),
                ) { PhoneFixes.turnSoundOn(context) }
            }

            PhoneProblem.DO_NOT_DISTURB -> {
                HeaderNotice(
                    problem.slot,
                    stringResource(R.string.notice_dnd_title),
                    stringResource(R.string.notice_dnd_status),
                    R.drawable.ic_band_silent,
                    action = stringResource(R.string.notice_dnd_action),
                ) { PhoneFixes.openSound(context) }
            }

            PhoneProblem.LOW_BATTERY -> {
                HeaderNotice(
                    problem.slot,
                    stringResource(R.string.notice_battery_title),
                    stringResource(R.string.notice_battery_status),
                    R.drawable.ic_band_battery,
                    onClick = null,
                )
            }

            PhoneProblem.NO_INTERNET -> {
                HeaderNotice(
                    problem.slot,
                    stringResource(R.string.notice_internet_title),
                    stringResource(R.string.notice_internet_status),
                    R.drawable.ic_band_no_internet,
                    action = stringResource(R.string.notice_internet_action),
                ) { PhoneFixes.openInternet(context) }
            }
        }
    }
}

internal object PhoneFixes {
    /** Turns the ringer back on when Android lets an app do it; otherwise opens the sound settings. */
    fun turnSoundOn(context: Context) {
        val done =
            runCatching {
                val audio = context.getSystemService(AudioManager::class.java) ?: return@runCatching false
                audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
                if (audio.getStreamVolume(AudioManager.STREAM_RING) == 0) {
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_RING)
                    audio.setStreamVolume(AudioManager.STREAM_RING, (max + 1) / 2, AudioManager.FLAG_SHOW_UI)
                }
                audio.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
                    audio.getStreamVolume(AudioManager.STREAM_RING) > 0
            }.getOrDefault(false)
        if (!done) openSound(context)
    }

    fun openSound(context: Context) {
        val panel =
            if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.Q
            ) {
                Settings.Panel.ACTION_VOLUME
            } else {
                Settings.ACTION_SOUND_SETTINGS
            }
        if (!open(context, panel)) open(context, Settings.ACTION_SOUND_SETTINGS)
    }

    /** Android's internet panel (Wi-Fi and mobile data) on Android 10+, the Wi-Fi settings before that. */
    fun openInternet(context: Context) {
        val panel =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            } else {
                Settings.ACTION_WIFI_SETTINGS
            }
        if (!open(context, panel)) open(context, Settings.ACTION_WIRELESS_SETTINGS)
    }

    fun open(
        context: Context,
        action: String,
    ): Boolean =
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
}
