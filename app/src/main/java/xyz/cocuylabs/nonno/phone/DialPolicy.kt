package xyz.cocuylabs.nonno.phone

import com.google.i18n.phonenumbers.PhoneNumberUtil
import xyz.cocuylabs.nonno.family.HelperNumbers
import java.util.Locale

/** What Nonno's dialer lets the person call (plan 003, step 4). Pure, so the safety rules stay tested. */
internal object DialPolicy {
    /**
     * An emergency number always goes, without the PIN or any confirmation (rule 5). The paired helper and the
     * favorites always go (rule 4, plan 002). Any other number goes only while Phone is on the home screen,
     * because the helper who hid Phone chose favorites only.
     */
    fun canCall(
        digits: String,
        phoneOnHome: Boolean,
        emergency: Boolean,
        helperE164: String?,
        favorites: Collection<String>,
    ): Boolean {
        if (digits.none { it.isDigit() }) return false
        if (emergency) return true
        if (helperE164 != null && HelperNumbers.sameDigits(helperE164, digits)) return true
        if (favorites.any { HelperNumbers.sameDigits(it, digits) }) return true
        return phoneOnHome
    }

    /** What the keypad accepts: digits, «*», «#» and a leading «+», up to [MAX_TYPED]. */
    fun typed(
        current: String,
        key: Char,
    ): String {
        if (current.length >= MAX_TYPED) return current
        return when {
            key.isDigit() || key == '*' || key == '#' -> current + key
            key == '+' && current.isEmpty() -> "+"
            else -> current
        }
    }

    /** A `tel:` link's number, cleaned the same way, so a link cannot smuggle anything else into the call. */
    fun fromLink(raw: String?): String = raw.orEmpty().fold("") { typed, key -> typed(typed, key) }

    /** «650 555 0101» as it is typed, in the phone's country style; anything unusual shows as typed (rule 6). */
    fun grouped(
        typed: String,
        region: String,
    ): String =
        runCatching {
            val formatter = PhoneNumberUtil.getInstance().getAsYouTypeFormatter(region)
            typed.fold("") { _, key -> formatter.inputDigit(key) }
        }.getOrDefault(typed)

    const val MAX_TYPED = 24
}

/** «3:05», «1:02:09». The call screen shows how long the call has lasted. */
internal object CallClock {
    fun format(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0)
        val hours = safe / SECONDS_PER_HOUR
        val minutes = safe % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
        val rest = safe % SECONDS_PER_MINUTE
        return if (hours > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, rest)
        } else {
            String.format(Locale.ROOT, "%d:%02d", minutes, rest)
        }
    }

    private const val SECONDS_PER_MINUTE = 60
    private const val SECONDS_PER_HOUR = 3600
}
