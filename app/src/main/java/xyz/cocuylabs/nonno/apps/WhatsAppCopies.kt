package xyz.cocuylabs.nonno.apps

import java.text.Normalizer
import java.util.Locale

/**
 * Unofficial copies of WhatsApp (GB WhatsApp, FM WhatsApp, WhatsApp Plus and the like, plan 013). WhatsApp's own
 * help center calls them fake apps that may carry malware and get the account banned
 * (faq.whatsapp.com/1217634902127718, read 2026-12-28). Their package ids change all the time, so the name is
 * checked instead of a list: a name that is WhatsApp, with at most a short prefix or a known suffix, on an app
 * that is not one of WhatsApp's own. Apps that only mention WhatsApp («Status saver for WhatsApp») do not match.
 */
internal object WhatsAppCopies {
    /** WhatsApp and WhatsApp Business, the only Android apps WhatsApp publishes. */
    val OFFICIAL = setOf("com.whatsapp", "com.whatsapp.w4b")

    private val COPY_NAME = Regex("^[a-z0-9]{0,3}whatsapp(plus|pro|gold|aero|delta|mod|prime|lite|business)?$")

    fun matches(
        packageName: String,
        label: String?,
    ): Boolean {
        val name = packageName.trim()
        if (name.isEmpty() || name in OFFICIAL || label == null) return false
        return COPY_NAME.matches(normalized(label))
    }

    private fun normalized(label: String): String =
        Normalizer
            .normalize(label.replace("+", "plus"), Normalizer.Form.NFD)
            .lowercase(Locale.ROOT)
            .filter { it in 'a'..'z' || it in '0'..'9' }
}
