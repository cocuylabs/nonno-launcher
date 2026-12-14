package xyz.cocuylabs.nonno.family

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Last coarse fix, only after the person taps the help button and allows location. */
internal fun coarseMapLink(context: Context): String? {
    val allowed =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    if (!allowed) return null
    val manager = context.getSystemService(LocationManager::class.java) ?: return null
    val location =
        // With coarse permission only, GPS stays closed; fused and passive still give a fuzzed fix.
        listOfNotNull(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER,
        ).mapNotNull { provider ->
            runCatching {
                if (manager.isProviderEnabled(provider)) manager.getLastKnownLocation(provider) else null
            }.getOrNull()
        }.maxByOrNull { it.time }
            ?: return null
    return "https://maps.google.com/maps?q=${location.latitude},${location.longitude}"
}
