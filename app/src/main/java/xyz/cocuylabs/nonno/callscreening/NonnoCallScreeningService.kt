package xyz.cocuylabs.nonno.callscreening

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.util.Log

/**
 * Classifies incoming calls and logs the risk tier only (never the number).
 *
 * PRODUCT RULE: this service must ALWAYS answer with an allow-everything response.
 * Never reject, never disallow, never silence. Silencing will only exist later behind an
 * explicit opt-in from the family helper. Hidden numbers never reach this service.
 */
class NonnoCallScreeningService : CallScreeningService() {
    private val scorer = CallRiskScorer()

    override fun onScreenCall(callDetails: Call.Details) {
        val risk = runCatching { scorer.score(callDetails.toSignal()) }.getOrNull()
        if (risk != null) Log.i(TAG, "incoming call risk=${risk.level} reasons=${risk.reasons}")
        respondToCall(callDetails, allowEverything())
    }

    private fun Call.Details.toSignal(): CallSignal =
        CallSignal(
            number = handle?.schemeSpecificPart,
            verification = verification(),
        )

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
