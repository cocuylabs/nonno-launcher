package xyz.cocuylabs.nonno.family

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.Cream
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.Navy
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space

@Composable
internal fun FamilyHomeScreen(
    pairing: PairingStore,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
    onSendStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val record = pairing.record()
    val message = stringResource(R.string.family_message_body)
    if (record == null || record.role != PhoneRole.HOME || record.helperE164 == null) {
        NonnoScreen(modifier, onBack = onBack) {
            ScreenHeader(stringResource(R.string.family_screen_title))
            Text(
                stringResource(R.string.family_unpaired),
                style = NonnoType.body.copy(fontWeight = FontWeight.Bold),
            )
            Text(stringResource(R.string.family_unpaired_body), style = NonnoType.body)
        }
        return
    }
    NonnoForm(
        modifier = modifier,
        onBack = onBack,
        bottom = {
            WideButton(stringResource(R.string.family_message), onClick = { onMessage(message) })
        },
    ) {
        ScreenHeader(stringResource(R.string.family_screen_title))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.card))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(Space.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            Icon(
                painterResource(R.drawable.ic_tile_family),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(Measure.touch)
                        .clip(RoundedCornerShape(Radius.icon))
                        .background(Cream)
                        .padding(Space.sm),
                tint = Navy,
            )
            Column {
                Text(
                    stringResource(R.string.family_your_helper),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    HelperNumbers.display(record.helperE164),
                    style = NonnoType.label.copy(fontFeatureSettings = "tnum"),
                )
            }
        }
        WideButton(stringResource(R.string.status_send), onClick = onSendStatus, filled = false)
    }
}
