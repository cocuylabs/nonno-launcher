package xyz.cocuylabs.nonno.phone

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/**
 * Android's «dial» screen when Nonno is the phone app (plan 003): the home's Phone button and any `tel:` link
 * land here. Switched off while Nonno does not hold the phone role ([DialerRole]).
 */
class DialerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        val start = DialPolicy.fromLink(intent?.data?.schemeSpecificPart)
        val region = HomeRegion.numberRegion(this)
        val helper =
            container.pairingStore
                .record()
                ?.takeIf { it.role == PhoneRole.HOME }
                ?.helperE164
        setContent {
            val favorites by container.favorites.favorites.collectAsState()
            val tiles by container.familySettings.homeTiles.collectAsState()
            var waiting by remember { mutableStateOf<String?>(null) }
            val permission =
                rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    val number = waiting
                    waiting = null
                    if (granted && number != null && DialerRole.place(this, number)) finish()
                }
            NonnoThemeFrom(container.familySettings) {
                DialerScreen(
                    start = start,
                    favorites = favorites,
                    helperE164 = helper,
                    phoneOnHome = HomeTiles.PHONE !in tiles.hidden,
                    region = region,
                    isEmergency = { HelperNumbers.isEmergency(it, region) },
                    onCall = { number ->
                        if (DialerRole.place(this, number)) {
                            finish()
                        } else if (!DialerRole.canPlaceCalls(this)) {
                            waiting = number
                            permission.launch(Manifest.permission.CALL_PHONE)
                        }
                    },
                    onBack = { finish() },
                )
            }
        }
    }
}
