package xyz.cocuylabs.nonno.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

/** Prefilled messages. The person still presses Send in WhatsApp or the text app. */
internal object MessageIntents {
    private val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

    /**
     * Keeps the `+`. Without it a text app reads `56…` as a number in its own country,
     * so a message from a US phone to a Chilean helper never arrives.
     */
    fun smsAddress(e164: String): String = "+" + e164.filter { it.isDigit() }

    /** wa.me wants the full international number as bare digits, with no `+`. */
    fun whatsAppDigits(e164: String): String = e164.filter { it.isDigit() }

    /** The same rule as [smsAddress]: without the `+`, the dialer reads the number as local. */
    fun telAddress(e164: String): String = smsAddress(e164)

    /** Opens the dialer with the number typed; the person still presses Call. */
    fun dial(e164: String): Intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", telAddress(e164), null))

    /** Places the call at once. Needs CALL_PHONE; callers fall back to [dial] without it. */
    fun call(e164: String): Intent = Intent(Intent.ACTION_CALL, Uri.fromParts("tel", telAddress(e164), null))

    fun sms(
        e164: String,
        body: String,
    ): Intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", smsAddress(e164), null)).putExtra("sms_body", body)

    fun whatsApp(
        e164: String,
        body: String,
    ): Intent {
        val uri = "https://wa.me/${whatsAppDigits(e164)}?text=${Uri.encode(body)}".toUri()
        return Intent(Intent.ACTION_VIEW, uri)
    }

    fun openSms(
        context: Context,
        e164: String,
        body: String,
    ): Boolean = open(context, sms(e164, body))

    fun openWhatsApp(
        context: Context,
        e164: String,
        body: String,
    ): Boolean {
        val base = whatsApp(e164, body)
        if (WHATSAPP_PACKAGES.any { pkg -> open(context, Intent(base).setPackage(pkg)) }) return true
        return open(context, base)
    }

    fun openDial(
        context: Context,
        e164: String,
    ): Boolean = open(context, dial(e164))

    /** Calls at once when CALL_PHONE is granted; otherwise opens the dialer. */
    fun openCall(
        context: Context,
        e164: String,
        canCall: Boolean,
    ): Boolean {
        if (canCall) {
            val placed =
                try {
                    context.startActivity(call(e164))
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            if (placed) return true
        }
        return openDial(context, e164)
    }

    private fun open(
        context: Context,
        intent: Intent,
    ): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
}
