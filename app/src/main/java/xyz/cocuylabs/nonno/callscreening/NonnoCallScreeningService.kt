package xyz.cocuylabs.nonno.callscreening

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.util.Log
import java.time.LocalTime

/**
 * Classifies a visible incoming call, always lets it ring, then shows a warning.
 *
 * PRODUCT RULE: never [CallResponse.Builder.setRejectCall], and never silence.
 * Silencing waits for an explicit opt-in from the family helper, which is off.
 * Hidden numbers are not delivered to this service, so they are not scored.
 */
class NonnoCallScreeningService : CallScreeningService() {
    private val scorer = CallRiskScorer()

    override fun onScreenCall(callDetails: Call.Details) {
        // Answer first. The phone does not ring until this returns, and it must stay under 5 seconds.
        respondToCall(callDetails, allowEverything())
        val number = callDetails.handle?.schemeSpecificPart
        val digits = number.orEmpty().filter { it.isDigit() }
        val risk =
            runCatching {
                val now = System.currentTimeMillis()
                val log = ScreenedCallLog(this)
                val (repeated, cluster) = if (digits.isEmpty()) false to false else log.observe(digits, now)
                scorer.score(
                    CallSignal(
                        number = number,
                        verification = callDetails.verification(),
                        markedDelivery = digits.isNotEmpty() && log.isMarkedDelivery(digits, now),
                        repeatedNumber = repeated,
                        prefixCluster = cluster,
                        time = LocalTime.now(),
                    ),
                )
            }.getOrNull()
        if (risk == null) return
        Log.i(TAG, "incoming call risk=${risk.level} score=${risk.score}")
        CallWarningNotifier.show(this, risk, digits)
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

        fun allowEverything(): CallResponse {
            val builder =
                CallResponse
                    .Builder()
                    .setDisallowCall(false)
                    .setRejectCall(false)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) builder.setSilenceCall(false)
            return builder.build()
        }
    }
}
