package xyz.cocuylabs.nonno.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

/** Prefilled messages. The person still presses Send in WhatsApp or the text app. */
internal object MessageIntents {
    private val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

    fun sms(
        e164: String,
        body: String,
    ): Intent {
        val digits = e164.filter { it.isDigit() }
        return Intent(Intent.ACTION_SENDTO, "smsto:$digits".toUri()).putExtra("sms_body", body)
    }

    fun whatsApp(
        e164: String,
        body: String,
    ): Intent {
        val digits = e164.filter { it.isDigit() }
        val uri = "https://wa.me/$digits?text=${Uri.encode(body)}".toUri()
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
