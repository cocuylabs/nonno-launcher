package xyz.cocuylabs.nonno.delivery

import android.content.Intent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.help.PinStore
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.WideButton

@Composable
internal fun DeliveryHoursScreen(
    store: DeliveryWindowStore,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.delivery_pick_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.delivery_pick_body), style = MaterialTheme.typography.bodyLarge)
        listOf(
            1 to R.string.delivery_hour_one,
            2 to R.string.delivery_hour_two,
            4 to R.string.delivery_hour_four,
        ).forEach { (hours, label) ->
            WideButton(stringResource(label), onClick = {
                store.start(DeliveryLinks.untilFor(hours, System.currentTimeMillis()))
                onDone()
            })
        }
    }
}

@Composable
internal fun DeliveryStatusScreen(
    untilMillis: Long,
    canEnd: Boolean,
    onEnd: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val time = formatDeliveryTime(untilMillis, locale)
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.delivery_status_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.delivery_status_until, time), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.delivery_status_body), style = MaterialTheme.typography.bodyLarge)
        if (canEnd) {
            WideButton(stringResource(R.string.delivery_end), onEnd, filled = false)
        } else {
            Text(stringResource(R.string.delivery_end_needs_pin), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
internal fun DeliveryOffScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.delivery_off_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.delivery_off_body), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
internal fun DeliverySendScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    val chooserTitle = stringResource(R.string.delivery_send_title)
    val secret = pairing.record()?.takeIf { it.role == PhoneRole.HELPER }?.secret
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.delivery_send_title), style = MaterialTheme.typography.headlineMedium)
        if (secret == null) {
            Text(stringResource(R.string.delivery_send_unpaired), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(stringResource(R.string.delivery_send_body), style = MaterialTheme.typography.bodyLarge)
            listOf(
                1 to R.string.delivery_hour_one,
                2 to R.string.delivery_hour_two,
                4 to R.string.delivery_hour_four,
            ).forEach { (hours, label) ->
                WideButton(stringResource(label), onClick = {
                    val until = DeliveryLinks.untilFor(hours, System.currentTimeMillis())
                    val link = DeliveryLinks.link(secret, hours, until)
                    val body =
                        resources.getString(
                            R.string.delivery_share_body,
                            formatDeliveryTime(until, locale),
                            link,
                        )
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body)
                    context.startActivity(Intent.createChooser(send, chooserTitle))
                })
            }
        }
    }
}

@Composable
internal fun DeliveryLinkResultScreen(
    message: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier) {
        Text(message, style = MaterialTheme.typography.headlineSmall)
        WideButton(stringResource(R.string.delivery_link_close), onClose)
    }
}
