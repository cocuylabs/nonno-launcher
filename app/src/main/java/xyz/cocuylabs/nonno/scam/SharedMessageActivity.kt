package xyz.cocuylabs.nonno.scam

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.callscreening.RiskLevel
import xyz.cocuylabs.nonno.family.MessageIntents
import xyz.cocuylabs.nonno.family.PhoneRole
import xyz.cocuylabs.nonno.ui.DangerNote
import xyz.cocuylabs.nonno.ui.DisclaimerNote
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.ListenButton
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.OptionGroup
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/** Android's Share → «Check with Nonno» (plan 007). The text lives only in this screen's memory (D2). */
class SharedMessageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        val text = sharedText(intent)
        val helper =
            container.pairingStore
                .record()
                ?.takeIf { it.role == PhoneRole.HOME }
                ?.helperE164
        setContent {
            NonnoThemeFrom(container.familySettings) {
                MessageCheckScreen(text, helper, onBack = { finish() })
            }
        }
    }

    private fun sharedText(intent: Intent?): String =
        runCatching {
            listOfNotNull(
                intent?.getStringExtra(Intent.EXTRA_SUBJECT),
                intent?.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString(),
            ).joinToString("\n").trim()
        }.getOrDefault("")
}

/** Whether Nonno shows up in Android's Share menu: the helper's switch in Safety turns the component on or off. */
internal object SharedMessages {
    private fun component(context: Context) = ComponentName(context, SharedMessageActivity::class.java)

    fun isOn(context: Context): Boolean =
        runCatching {
            context.packageManager.getComponentEnabledSetting(component(context)) !=
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }.getOrDefault(true)

    fun set(
        context: Context,
        on: Boolean,
    ): Boolean {
        val state =
            if (on) PackageManager.COMPONENT_ENABLED_STATE_DEFAULT else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        return runCatching {
            context.packageManager.setComponentEnabledSetting(component(context), state, PackageManager.DONT_KILL_APP)
        }.isSuccess
    }
}

private const val SHOWN_CHARS = 600
private const val SENT_CHARS = 1000

@Composable
internal fun MessageCheckScreen(
    text: String,
    helperE164: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.message_check_title))
        if (text.isBlank()) {
            Text(stringResource(R.string.message_check_empty), style = NonnoType.body)
            return@NonnoScreen
        }
        val risk = remember(text) { MessageRiskScorer.score(text) }
        MessageResult(risk)
        OptionGroup {
            Text(
                stringResource(R.string.message_check_shared),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text.take(SHOWN_CHARS) + if (text.length > SHOWN_CHARS) "…" else "", style = NonnoType.body)
        }
        if (helperE164 != null) {
            val body = stringResource(R.string.message_send_body) + "\n\n" + text.take(SENT_CHARS)
            WideButton(stringResource(R.string.message_send_helper), {
                MessageIntents.openSms(context, helperE164, body)
            })
        }
    }
}

@Composable
internal fun MessageResult(risk: MessageRisk) {
    when (risk.level) {
        RiskLevel.RED -> DangerNote(stringResource(R.string.message_result_red))
        RiskLevel.ORANGE, RiskLevel.YELLOW -> DisclaimerNote(stringResource(R.string.message_result_orange))
        RiskLevel.GREEN -> InfoNote(explanation = stringResource(R.string.message_result_none))
    }
    if (risk.reasons.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            risk.reasons.forEach { Text("• " + stringResource(reasonText(it)), style = NonnoType.body) }
        }
    }
    val summary =
        when (risk.level) {
            RiskLevel.RED -> R.string.message_result_red
            RiskLevel.ORANGE, RiskLevel.YELLOW -> R.string.message_result_orange
            RiskLevel.GREEN -> R.string.message_result_none
        }
    ListenButton(
        (listOf(stringResource(summary)) + risk.reasons.map { stringResource(reasonText(it)) }).joinToString(" "),
    )
}

private fun reasonText(reason: MessageReason): Int =
    when (reason) {
        MessageReason.SHORT_LINK -> R.string.message_reason_short_link
        MessageReason.LOOKALIKE_LINK -> R.string.message_reason_lookalike_link
        MessageReason.NUMBER_LINK -> R.string.message_reason_number_link
        MessageReason.URGENCY -> R.string.message_reason_urgency
        MessageReason.PAYMENT -> R.string.message_reason_payment
        MessageReason.CODE_REQUEST -> R.string.message_reason_code
        MessageReason.PRIZE -> R.string.message_reason_prize
    }
