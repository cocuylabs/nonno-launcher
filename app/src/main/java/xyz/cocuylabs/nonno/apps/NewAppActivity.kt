package xyz.cocuylabs.nonno.apps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/** Opened from the new-app notification. The person approves with the PIN or the helper code. */
class NewAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        setContent {
            NonnoThemeFrom(container.familySettings) {
                NewAppsScreen(
                    store = container.quarantineStore,
                    directory = container.appDirectory,
                    pinStore = container.pinStore,
                    pairing = container.pairingStore,
                    onBack = { finish() },
                )
            }
        }
    }
}
