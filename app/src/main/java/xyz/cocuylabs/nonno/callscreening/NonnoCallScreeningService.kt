package xyz.cocuylabs.nonno.callscreening

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.util.Log
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.family.PrefsCallPolicy
import xyz.cocuylabs.nonno.family.shouldSilenceCall
import java.time.LocalTime

/**
 * Classifies a visible incoming call, always lets it ring, then shows a warning.
 *
 * PRODUCT RULE: never [CallResponse.Builder.setRejectCall].
 * [CallResponse.Builder.setSilenceCall] stays false unless the family helper opted in.
 * Contacts are not looked up yet, so a saved contact can be silenced by that opt-in.
 * Hidden numbers are not delivered to this service, so they are not scored.
 */
class NonnoCallScreeningService : CallScreeningService() {
    private val scorer = CallRiskScorer()

    override fun onScreenCall(callDetails: Call.Details) {
        // The phone does not ring until this returns, and it must stay under 5 seconds.
        val number = callDetails.handle?.schemeSpecificPart
        val digits = number.orEmpty().filter { it.isDigit() }
        val risk =
            runCatching {
                val now = System.currentTimeMillis()
                val log = ScreenedCallLog(this)
                val deliveryUntil = (application as NonnoApp).container.deliveryWindows.currentUntil(now)
                val (repeated, cluster) = if (digits.isEmpty()) false to false else log.observe(digits, now)
                val scoredRisk =
                    scorer.score(
                        CallSignal(
                            number = number,
                            verification = callDetails.verification(),
                            markedDelivery = digits.isNotEmpty() && log.isMarkedDelivery(digits, now),
                            deliveryWindowActive = deliveryUntil != 0L,
                            repeatedNumber = repeated,
                            prefixCluster = cluster,
                            time = LocalTime.now(),
                        ),
                    )
                scoredRisk to deliveryUntil
            }.getOrNull()
        val scored = risk?.first
        val silence =
            scored != null &&
                shouldSilenceCall(
                    policy = PrefsCallPolicy(this),
                    level = scored.level,
                    digits = digits,
                    inContacts = false,
                )
        respondToCall(callDetails, response(silence))
        val shown = risk ?: return
        Log.i(TAG, "incoming call risk=${shown.first.level} score=${shown.first.score}")
        CallWarningNotifier.show(this, shown.first, digits, shown.second)
    }

    private fun Call.Details.verification(): CallerVerification =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            when (callerNumberVerificationStatus) {
                Connection.VERIFICATION_STATUS_PASSED -> CallerVerification.PASSED
                Connection.VERIFICATION_STATUS_FAILED -> CallerVerification.FAILED
                else -> CallerVerification.NOT_VERIFIED
            }
        } else {
            CallerVerification.NOT_VERIFIED
        }

    private companion object {
        const val TAG = "NonnoCallScreening"

        fun response(silence: Boolean): CallResponse {
            val builder =
                CallResponse
                    .Builder()
                    .setDisallowCall(false)
                    .setRejectCall(false)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) builder.setSilenceCall(silence)
            return builder.build()
        }
    }
}
