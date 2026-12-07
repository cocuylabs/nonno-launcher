package xyz.cocuylabs.nonno.callscreening

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import android.util.Log
import xyz.cocuylabs.nonno.NonnoApp
import xyz.cocuylabs.nonno.family.BanPrefs
import xyz.cocuylabs.nonno.family.CallQuiet
import xyz.cocuylabs.nonno.family.ContactBook
import xyz.cocuylabs.nonno.family.ContactMatch
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.family.quietCall
import java.time.LocalTime

/**
 * Classifies a visible incoming call, always lets it through, then shows a warning.
 *
 * PRODUCT RULE: never [CallResponse.Builder.setRejectCall].
 * [CallResponse.Builder.setSilenceCall] is used only for a number the helper quieted,
 * or for orange and red after the helper opts in. A saved contact, an emergency number,
 * a whitelist number, or a call we cannot check against contacts always rings.
 * Hidden numbers are not delivered to this service, so they are not scored.
 */
class NonnoCallScreeningService : CallScreeningService() {
    private data class QuietChoice(
        val quiet: CallQuiet,
        val contact: ContactMatch? = null,
    )

    override fun onScreenCall(callDetails: Call.Details) {
        // The phone does not ring until this returns, and it must stay under 5 seconds.
        val number = callDetails.handle?.schemeSpecificPart
        val digits = number.orEmpty().filter { it.isDigit() }
        val region = HomeRegion.current(this)
        val emergencyRegion = region ?: HelperNumbers.DEFAULT_REGION
        val risk =
            runCatching {
                val now = System.currentTimeMillis()
                val log = ScreenedCallLog(this)
                val deliveryUntil = (application as NonnoApp).container.deliveryWindows.currentUntil(now)
                val (repeated, cluster) = if (digits.isEmpty()) false to false else log.observe(digits, now)
                val scoredRisk =
                    CallRiskScorer(HomeRegion.callingCode(region)).score(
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
        val ring = QuietChoice(CallQuiet.RING)
        // CRITICAL rules 5 and 6: a corrupt pref or a failed lookup must still answer, and ring.
        val choice =
            if (scored == null) {
                ring
            } else {
                runCatching {
                    decide(
                        BanPrefs(this),
                        scored.level,
                        digits,
                        System.currentTimeMillis(),
                        emergencyRegion,
                    )
                }.getOrDefault(ring)
            }
        respondToCall(callDetails, response(choice.quiet != CallQuiet.RING))
        if (choice.quiet == CallQuiet.QUIET_BAN && scored != null) {
            val levelName = scored.level.name
            val saved = runCatching { BanPrefs(this).recordBanSilence(digits, levelName, System.currentTimeMillis()) }
            if (saved.isFailure) Log.i(TAG, "quiet log was not saved")
        }
        val shown = risk ?: return
        Log.i(TAG, "incoming call risk=${shown.first.level} score=${shown.first.score}")
        // The phone already rings, so this lookup does not delay the call.
        val warn =
            runCatching {
                val contact = choice.contact ?: ContactBook.lookup(this, digits)
                warnsAbout(
                    risk = shown.first,
                    savedContact = contact is ContactMatch.Named,
                    whitelisted = BanPrefs(this).whitelist().any { HelperNumbers.sameDigits(it, digits) },
                    emergency = HelperNumbers.isEmergency(digits, emergencyRegion),
                )
            }.getOrDefault(shown.first.warns)
        if (warn) {
            val warned = runCatching { CallWarningNotifier.show(this, shown.first, digits, shown.second) }
            if (warned.isFailure) Log.i(TAG, "call warning was not shown")
        }
    }

    /**
     * Contacts are read only when a ban or the risky opt-in would otherwise quiet the call.
     * A failed lookup rings. The call is answered before the quiet log is written.
     */
    private fun decide(
        prefs: BanPrefs,
        level: RiskLevel,
        digits: String,
        now: Long,
        emergencyRegion: String,
    ): QuietChoice {
        val emergency = HelperNumbers.isEmergency(digits, emergencyRegion)
        val preview =
            quietCall(
                risky = prefs.silenceRisky(),
                bans = prefs.bans(),
                whitelist = prefs.whitelist(),
                contactsKnown = true,
                inContacts = false,
                emergency = emergency,
                level = level,
                digits = digits,
                now = now,
            )
        if (preview == CallQuiet.RING) return QuietChoice(CallQuiet.RING)
        val match = ContactBook.lookup(this, digits)
        val quiet =
            quietCall(
                risky = prefs.silenceRisky(),
                bans = prefs.bans(),
                whitelist = prefs.whitelist(),
                contactsKnown = match != ContactMatch.Unknown,
                inContacts = match is ContactMatch.Named,
                emergency = emergency,
                level = level,
                digits = digits,
                now = now,
            )
        return QuietChoice(quiet, match)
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
