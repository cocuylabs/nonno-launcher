package xyz.cocuylabs.nonno.delivery

import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.PairingStore
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.ui.ChoiceCard
import xyz.cocuylabs.nonno.ui.ChoiceCards
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.UxFlags

@Composable
internal fun DeliveryHoursScreen(
    store: DeliveryWindowStore,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!UxFlags.deliveryConfirm) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.delivery_pick_title))
            Text(stringResource(R.string.delivery_pick_body), style = NonnoType.body)
            DisclaimerNote(stringResource(R.string.notice_delivery))
            deliveryChoices.forEach { (hours, label) ->
                WideButton(stringResource(label), onClick = {
                    store.start(DeliveryLinks.untilFor(hours, System.currentTimeMillis()))
                    onDone()
                })
            }
        }
        return
    }
    val locale = LocalConfiguration.current.locales[0]
    val now = System.currentTimeMillis()
    var selected by rememberSaveable { mutableIntStateOf(2) }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.delivery_open_action), onClick = {
                store.start(DeliveryLinks.untilFor(selected, System.currentTimeMillis()))
                onDone()
            })
        },
    ) {
        ScreenHeader(stringResource(R.string.delivery_pick_title))
        DisclaimerNote(stringResource(R.string.notice_delivery))
        Text(stringResource(R.string.delivery_span_while), style = NonnoType.help)
        ChoiceCards(
            deliveryChoices.filter { it.first != DeliveryLinks.TODAY }.map { (hours, label) ->
                val until = formatDeliveryTime(DeliveryLinks.untilFor(hours, now), locale)
                ChoiceCard(
                    label = stringResource(label),
                    hint = stringResource(R.string.delivery_until_hint, until),
                    selected = selected == hours,
                    onClick = { selected = hours },
                )
            },
        )
        Text(stringResource(R.string.delivery_span_day), style = NonnoType.help)
        val todayUntil = formatDeliveryTime(DeliveryLinks.untilFor(DeliveryLinks.TODAY, now), locale)
        ChoiceCards(
            listOf(
                ChoiceCard(
                    label = stringResource(R.string.delivery_hour_today),
                    hint = stringResource(R.string.delivery_until_hint, todayUntil),
                    selected = selected == DeliveryLinks.TODAY,
                    onClick = { selected = DeliveryLinks.TODAY },
                ),
            ),
            columns = 1,
        )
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
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            if (canEnd) {
                WideButton(stringResource(R.string.delivery_end), onEnd, filled = false)
            }
        },
    ) {
        ScreenHeader(stringResource(R.string.delivery_status_title))
        Text(stringResource(R.string.delivery_open_label), style = NonnoType.help)
        Text(time, style = NonnoType.code)
        Text(stringResource(R.string.delivery_still_rings), style = NonnoType.body)
        DisclaimerNote(stringResource(R.string.delivery_status_body))
        Text(
            stringResource(if (canEnd) R.string.delivery_end_asks_pin else R.string.delivery_end_needs_pin),
            style = NonnoType.help,
        )
    }
}

@Composable
internal fun DeliveryOffScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.delivery_off_title))
        Text(stringResource(R.string.delivery_off_body), style = NonnoType.body)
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
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.delivery_send_title))
        if (secret == null) {
            Text(stringResource(R.string.delivery_send_unpaired), style = NonnoType.body)
        } else {
            Text(stringResource(R.string.delivery_send_body), style = NonnoType.body)
            deliveryChoices.forEach { (hours, label) ->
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

private val deliveryChoices =
    listOf(
        1 to R.string.delivery_hour_one,
        2 to R.string.delivery_hour_two,
        4 to R.string.delivery_hour_four,
        DeliveryLinks.TODAY to R.string.delivery_hour_today,
    )

@Composable
internal fun DeliveryLinkResultScreen(
    message: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier) {
        Text(message, style = NonnoType.title)
        WideButton(stringResource(R.string.delivery_link_close), onClose)
    }
}
