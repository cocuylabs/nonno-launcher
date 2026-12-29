package xyz.cocuylabs.nonno.scam

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.MessageIntents
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.ListenButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.features.HeaderSlot
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space
import java.time.LocalDate

internal val SCAM_QUESTIONS =
    listOf(R.string.scam_q1, R.string.scam_q2, R.string.scam_q3, R.string.scam_q4, R.string.scam_q5)

internal val SCAM_CARDS =
    listOf(
        R.string.scam_card_1_title to R.string.scam_card_1_body,
        R.string.scam_card_2_title to R.string.scam_card_2_body,
        R.string.scam_card_3_title to R.string.scam_card_3_body,
        R.string.scam_card_4_title to R.string.scam_card_4_body,
        R.string.scam_card_5_title to R.string.scam_card_5_body,
        R.string.scam_card_6_title to R.string.scam_card_6_body,
        R.string.scam_card_7_title to R.string.scam_card_7_body,
        R.string.scam_card_8_title to R.string.scam_card_8_body,
        R.string.scam_card_9_title to R.string.scam_card_9_body,
        R.string.scam_card_10_title to R.string.scam_card_10_body,
        R.string.scam_card_11_title to R.string.scam_card_11_body,
        R.string.scam_card_12_title to R.string.scam_card_12_body,
    )

/** One question per screen, «Sí» and «No» big; one «Sí» is enough (plan 006). Volver stays on top (rule 2). */
@Composable
internal fun ScamCheckScreen(
    helperE164: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var answers by rememberSaveable { mutableStateOf(listOf<Boolean>()) }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.scam_check_title))
        val done = answers.size >= ScamCheck.QUESTIONS || answers.any { it }
        if (!done) {
            Text(
                stringResource(R.string.scam_check_step, answers.size + 1, ScamCheck.QUESTIONS),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(SCAM_QUESTIONS[answers.size]), style = NonnoType.title)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                WideButton(stringResource(R.string.scam_yes), { answers = answers + true }, Modifier.weight(1f))
                WideButton(
                    stringResource(R.string.scam_no),
                    { answers = answers + false },
                    Modifier.weight(1f),
                    filled = false,
                )
            }
        } else {
            when (ScamCheck.result(answers)) {
                ScamCheck.Result.SIGNS -> DisclaimerNote(stringResource(R.string.scam_result_signs))
                ScamCheck.Result.NO_SIGNS_SEEN -> InfoNote(explanation = stringResource(R.string.scam_result_none))
            }
            ListenButton(
                stringResource(
                    if (ScamCheck.result(answers) ==
                        ScamCheck.Result.SIGNS
                    ) {
                        R.string.scam_result_signs
                    } else {
                        R.string.scam_result_none
                    },
                ),
            )
            if (helperE164 != null) CallHelperButton(helperE164)
        }
    }
}

@Composable
private fun CallHelperButton(helperE164: String) {
    val context = LocalContext.current
    WideButton(stringResource(R.string.call_helper), {
        val allowed =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
                PackageManager.PERMISSION_GRANTED
        MessageIntents.openCall(context, helperE164, canCall = allowed)
    }, action = true)
}

/** The card of the week, read in full from its notice in the Dynamic Header. */
@Composable
internal fun ScamCardScreen(
    index: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, body) = SCAM_CARDS[Math.floorMod(index, SCAM_CARDS.size)]
    NonnoScreen(modifier, onBack = onBack) {
        Text(
            stringResource(R.string.scam_card_week),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ScreenHeader(stringResource(title))
        Text(stringResource(body), style = NonnoType.body)
        ListenButton(stringResource(title) + ". " + stringResource(body))
    }
}

/** The card of the week as a Dynamic Header notice: the lowest priority, so any real notice wins (`INTEGRATION.md` §1). */
@Composable
internal fun weeklyCardNotice(
    index: Int,
    onOpen: ((Int) -> Unit)?,
): HeaderNotice =
    HeaderNotice(
        HeaderSlot.WEEKLY_CARD,
        stringResource(SCAM_CARDS[Math.floorMod(index, SCAM_CARDS.size)].first),
        stringResource(R.string.scam_card_week),
        R.drawable.ic_tile_scam_check,
        action = stringResource(R.string.scam_card_more),
        onClick = onOpen?.let { open -> { open(index) } },
    )

/** Plan 025: the card's title, for the «Hoy» page. */
@Composable
internal fun weeklyCardTitle(index: Int): String =
    stringResource(SCAM_CARDS[Math.floorMod(index, SCAM_CARDS.size)].first)

@Composable
internal fun thisWeeksCard(): Int = remember { WeeklyCard.index(LocalDate.now(), SCAM_CARDS.size) }
