package xyz.cocuylabs.nonno.delivery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/** Opened by a signed nonno://delivery link. A bad signature does not change the window. */
class DeliveryLinkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        val now = System.currentTimeMillis()
        val request = intent.dataString?.let(DeliveryLinks::parse)
        val secret = container.pairingStore.record()?.secret
        val accepted = request != null && secret != null && DeliveryLinks.accepts(secret, request, now)
        val blocked = container.familySettings.deliveryStart.value == DeliveryStart.OFF
        // A link only extends the window. Ending it early asks for the PIN, so an older link must not shorten it.
        val current = container.deliveryWindows.currentUntil(now)
        val shownUntil = if (accepted) maxOf(current, request.untilMillis) else current
        if (accepted && !blocked && request.untilMillis > current) container.deliveryWindows.start(request.untilMillis)
        val message =
            when {
                blocked -> {
                    getString(R.string.delivery_link_off)
                }

                accepted -> {
                    getString(
                        R.string.delivery_link_ok,
                        formatDeliveryTime(shownUntil, resources.configuration.locales[0]),
                    )
                }

                else -> {
                    getString(R.string.delivery_link_bad)
                }
            }
        setContent {
            NonnoThemeFrom(container.familySettings) {
                DeliveryLinkResultScreen(message = message, onClose = { finish() })
            }
        }
    }
}
