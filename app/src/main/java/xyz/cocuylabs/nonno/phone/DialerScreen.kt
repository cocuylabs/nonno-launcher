package xyz.cocuylabs.nonno.phone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.Favorite
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Nonno's dialer (plan 003): big keys, «Llamar», and the favorites. With Phone hidden from the home screen only
 * the paired helper, the favorites and emergency numbers can be called from here ([DialPolicy]).
 */
@Composable
internal fun DialerScreen(
    start: String,
    favorites: List<Favorite>,
    helperE164: String?,
    phoneOnHome: Boolean,
    region: String,
    isEmergency: (String) -> Boolean,
    onCall: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var typed by rememberSaveable { mutableStateOf(start) }
    val allowed =
        DialPolicy.canCall(typed, phoneOnHome, isEmergency(typed), helperE164, favorites.map { it.e164 })
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.dialer_title))
        val shown = remember(typed, region) { DialPolicy.grouped(typed, region) }
        Text(
            shown.ifEmpty { " " },
            style = NonnoType.title.copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = typed },
        )
        Keypad(onKey = { typed = DialPolicy.typed(typed, it) })
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
            WideButton(
                stringResource(R.string.dialer_delete),
                { typed = typed.dropLast(1) },
                Modifier.weight(1f),
                filled = false,
                enabled = typed.isNotEmpty(),
            )
            WideButton(
                stringResource(R.string.dialer_call),
                { onCall(typed) },
                Modifier.weight(1f),
                action = true,
                enabled = allowed,
            )
        }
        if (!phoneOnHome && typed.any { it.isDigit() } && !allowed) {
            DisclaimerNote(stringResource(R.string.dialer_only_favorites))
        }
        if (helperE164 != null) {
            ActionRow(stringResource(R.string.dialer_call_helper)) { onCall(helperE164) }
        }
        if (favorites.isNotEmpty()) {
            Text(stringResource(R.string.tile_favorites), style = NonnoType.label)
            favorites.forEach { favorite ->
                ActionRow(favorite.name) { onCall(favorite.e164) }
                Text(
                    HelperNumbers.display(favorite.e164),
                    style = NonnoType.help,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Twelve big keys with their digit read aloud by TalkBack. Shared by the dialer and the call's tones. */
@Composable
internal fun Keypad(
    onKey: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        listOf("123", "456", "789", "*0#").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                row.forEach { key ->
                    WideButton(key.toString(), { onKey(key) }, Modifier.weight(1f), filled = false)
                }
            }
        }
    }
}
