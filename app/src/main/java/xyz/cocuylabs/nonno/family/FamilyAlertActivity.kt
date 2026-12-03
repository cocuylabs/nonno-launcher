package xyz.cocuylabs.nonno.family

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.CallWarningNotifier
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

/** Opens a prefilled message after "I don't know them". The person still presses Send. */
class FamilyAlertActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        NotificationManagerCompat.from(this).cancel(CallWarningNotifier.NOTIFICATION_ID)
        val container = (application as NonnoApp).container
        val digits = intent.getStringExtra(CallWarningNotifier.EXTRA_DIGITS).orEmpty().filter { it.isDigit() }
        setContent {
            NonnoThemeFrom(container.familySettings) {
                val record = container.pairingStore.record()
                val body =
                    if (digits.isEmpty()) {
                        stringResource(R.string.alert_body_hidden)
                    } else {
                        stringResource(R.string.alert_body, digits)
                    }
                if (record?.role == PhoneRole.HOME && record.helperE164 != null) {
                    SendMessageScreen(container.pairingStore, body, onBack = { finish() })
                } else {
                    UnpairedAlert(onClose = { finish() })
                }
            }
        }
    }
}

@Composable
private fun UnpairedAlert(onClose: () -> Unit) {
    NonnoScreen {
        ScreenTitle(stringResource(R.string.alert_title))
        Text(stringResource(R.string.alert_no_helper), style = MaterialTheme.typography.bodyLarge)
        WideButton(stringResource(R.string.alert_close), onClose)
    }
}
