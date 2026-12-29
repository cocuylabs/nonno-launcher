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
import xyz.cocuylabs.nonno.family.FavoritesStore
import xyz.cocuylabs.nonno.family.HelperNumbers
import xyz.cocuylabs.nonno.family.HomeRegion
import xyz.cocuylabs.nonno.family.ScreeningAnswer
import xyz.cocuylabs.nonno.family.quietCall
import xyz.cocuylabs.nonno.family.screeningAnswer
import java.time.LocalTime

/**
 * Classifies a visible incoming call, answers, then shows a warning.
 *
 * PRODUCT RULE: never reject by default. [CallResponse.Builder.setRejectCall] is used only for a number the
 * helper put on the list by hand and chose to reject (plan 001). [CallResponse.Builder.setSilenceCall] is used
 * for a number the helper chose to silence, or for orange and red after the helper opts in. An emergency number,
 * the paired helper and the always-ring list always ring; any error rings (rule 5).
 * Hidden numbers are not delivered to this service, so they are not scored.
 */
class NonnoCallScreeningService : CallScreeningService() {
    private data class QuietChoice(
        val quiet: CallQuiet,
        val contact: ContactMatch? = null,
    )

    override fun onScreenCall(callDetails: Call.Details) {
        // Plan 003: as the phone app, Android also screens the calls the person makes. Those are never scored,
        // warned about, logged or counted: they are let through as they are.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            callDetails.callDirection == Call.Details.DIRECTION_OUTGOING
        ) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }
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
                val signal =
                    CallSignal(
                        number = number,
                        verification = callDetails.verification(),
                        markedDelivery = digits.isNotEmpty() && log.isMarkedDelivery(digits, now),
                        deliveryWindowActive = deliveryUntil != 0L,
                        repeatedNumber = repeated,
                        prefixCluster = cluster,
                        onSuspectList = reported(number, region),
                        time = LocalTime.now(),
                    )
                val scorer = CallRiskScorer(HomeRegion.callingCode(region))
                Scored(scorer.score(signal), scorer.quietLevel(signal), deliveryUntil)
            }.getOrNull()
        val scored = risk?.risk
        val ring = QuietChoice(CallQuiet.RING)
        // CRITICAL rules 5 and 6: a corrupt pref or a failed lookup must still answer, and ring.
        val choice =
            if (scored == null) {
                ring
            } else {
                runCatching {
                    decide(
                        BanPrefs(this),
                        risk.quietLevel,
                        digits,
                        System.currentTimeMillis(),
                        emergencyRegion,
                    )
                }.onFailure { Log.i(TAG, "decision failed, the call rings: ${it.javaClass.simpleName}") }
                    .getOrDefault(ring)
            }
        respondToCall(callDetails, response(screeningAnswer(choice.quiet)))
        val onList = choice.quiet == CallQuiet.QUIET_BAN || choice.quiet == CallQuiet.REJECT_BAN
        if (onList && scored != null) {
            val levelName = scored.level.name
            val saved = runCatching { BanPrefs(this).recordBanCall(digits, levelName, System.currentTimeMillis()) }
            if (saved.isFailure) Log.i(TAG, "quiet log was not saved")
        }
        val shown = risk ?: return
        Log.i(TAG, "incoming call risk=${shown.risk.level} score=${shown.risk.score}")
        // The phone already rings, so this lookup does not delay the call.
        val warn =
            runCatching {
                val contact = choice.contact ?: ContactBook.lookup(this, digits)
                warnsAbout(
                    risk = shown.risk,
                    savedContact = contact is ContactMatch.Named,
                    whitelisted = BanPrefs(this).whitelist().any { HelperNumbers.sameDigits(it, digits) },
                    emergency = HelperNumbers.isEmergency(digits, emergencyRegion),
                )
            }.getOrDefault(shown.risk.warns)
        // As the phone app, Nonno also screens calls from contacts. Only a call it warns about is remembered, so the
        // call screen and the Dynamic Header never show a saved contact as a risk.
        if (warn) LastScreened.put(digits, shown.risk, System.currentTimeMillis())
        if (warn) {
            val warned = runCatching { CallWarningNotifier.show(this, shown.risk, digits, shown.deliveryUntil) }
            if (warned.isFailure) Log.i(TAG, "call warning was not shown")
        }
        // Plan 015: counts for the weekly summary, after the phone already rings. Never the number.
        val counted =
            runCatching {
                val known = (choice.contact ?: ContactBook.lookup(this, digits)) is ContactMatch.Named
                (application as NonnoApp).container.checkIn.countCall(
                    known,
                    shown.risk.level,
                    choice.quiet != CallQuiet.RING,
                )
            }
        if (counted.isFailure) Log.i(TAG, "weekly count was not saved")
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
        val helper =
            (application as NonnoApp)
                .container.pairingStore
                .record()
                ?.helperE164
        // Plan 002: the helper's favorites always ring, like the always-ring list.
        val alwaysRing = prefs.whitelist() + runCatching { FavoritesStore(this).numbers() }.getOrDefault(emptySet())
        val preview =
            quietCall(
                risky = prefs.silenceRisky(),
                bans = prefs.bans(),
                whitelist = alwaysRing,
                contactsKnown = true,
                inContacts = false,
                emergency = emergency,
                helperDigits = helper,
                level = level,
                digits = digits,
                now = now,
            )
        if (preview == CallQuiet.RING) return QuietChoice(CallQuiet.RING)
        // A number on the list does not depend on contacts (plan 001, D4); only the risky opt-in reads them.
        if (preview != CallQuiet.QUIET_RISKY) return QuietChoice(preview)
        val match = ContactBook.lookup(this, digits)
        val quiet =
            quietCall(
                risky = prefs.silenceRisky(),
                bans = prefs.bans(),
                whitelist = alwaysRing,
                contactsKnown = match != ContactMatch.Unknown,
                inContacts = match is ContactMatch.Named,
                emergency = emergency,
                helperDigits = helper,
                level = level,
                digits = digits,
                now = now,
            )
        return QuietChoice(quiet, match)
    }

    /** Plan 013: the FTC list, on a phone in the US with its switch on. Any doubt is «not reported». */
    private fun reported(
        number: String?,
        region: String?,
    ): Boolean =
        ReportedNumbers.appliesTo(region) &&
            runCatching {
                (application as NonnoApp)
                    .container.familySettings.reportedNumbers.value
            }.getOrDefault(false) &&
            ReportedNumbers.isReported(this, number)

    private class Scored(
        val risk: CallRisk,
        val quietLevel: RiskLevel,
        val deliveryUntil: Long,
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

        fun response(answer: ScreeningAnswer): CallResponse {
            val builder =
                CallResponse
                    .Builder()
                    .setDisallowCall(answer.disallow)
                    .setRejectCall(answer.reject)
                    .setSkipCallLog(false)
                    .setSkipNotification(answer.skipNotification)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) builder.setSilenceCall(answer.silence)
            return builder.build()
        }
    }
}
