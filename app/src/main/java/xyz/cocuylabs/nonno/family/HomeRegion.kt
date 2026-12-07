package xyz.cocuylabs.nonno.family

import android.content.Context
import android.telephony.TelephonyManager
import androidx.core.content.edit
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

/**
 * The phone's home country: the SIM first, then the network. Neither needs a permission.
 * The last good value is kept, so a missing SIM or airplane mode does not lose it.
 */
internal object HomeRegion {
    private const val PREFS = "nonno_home_region"
    private const val KEY_REGION = "region"

    /** ISO region such as "US" or "BR", or null when the phone has never said. */
    fun current(context: Context): String? =
        runCatching {
            val app = context.applicationContext
            val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val telephony = app.getSystemService(TelephonyManager::class.java)
            val read = pickRegion(telephony?.simCountryIso, telephony?.networkCountryIso)
            if (read != null) {
                if (prefs.getString(KEY_REGION, null) != read) prefs.edit { putString(KEY_REGION, read) }
                read
            } else {
                pickRegion(prefs.getString(KEY_REGION, null), null)
            }
        }.getOrNull()

    /** Region for reading a number typed without a country code. */
    fun numberRegion(context: Context): String = current(context) ?: HelperNumbers.DEFAULT_REGION

    fun pickRegion(
        sim: String?,
        network: String?,
    ): String? {
        val supported = PhoneNumberUtil.getInstance().supportedRegions
        return sequenceOf(sim, network)
            .mapNotNull { it?.trim()?.uppercase(Locale.ROOT) }
            .firstOrNull { it in supported }
    }

    /** Calling code such as "1" or "55". Null when the region is unknown. */
    fun callingCode(region: String?): String? =
        region
            ?.let { PhoneNumberUtil.getInstance().getCountryCodeForRegion(it) }
            ?.takeIf { it > 0 }
            ?.toString()
}
