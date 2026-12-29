package xyz.cocuylabs.nonno.family

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.ShortNumberInfo

/** Turns what the helper typed into E.164. A national number uses the given region; US when the phone never said. */
internal object HelperNumbers {
    const val DEFAULT_REGION = "US"
    private const val MIN_SHARED_DIGITS = 10

    fun toE164(
        raw: String,
        defaultRegion: String = DEFAULT_REGION,
    ): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val util = PhoneNumberUtil.getInstance()
        val parsed =
            try {
                when {
                    trimmed.startsWith("+") -> util.parse(trimmed, defaultRegion)
                    trimmed.startsWith("00") -> util.parse("+" + trimmed.drop(2), defaultRegion)
                    else -> util.parse(trimmed, defaultRegion)
                }
            } catch (_: NumberParseException) {
                return null
            }
        if (!util.isValidNumber(parsed)) return null
        return util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164)
    }

    /**
     * A number as people read it, in groups: "+1 650 253 0000". Spaces, not hyphens: Android will not break after a
     * hyphen between digits, so large text split a group. A number without its country code (a call dialed locally)
     * is read in [region], the phone's own: «961234567» on a phone in Chile is +56, not +1 (seen on a Xiaomi).
     */
    fun display(
        e164: String,
        region: String = DEFAULT_REGION,
    ): String {
        val util = PhoneNumberUtil.getInstance()
        // A number that is not valid there is shown as it came: «+1» glued to a foreign number dialed without its
        // «+» told the person it was a US number.
        return runCatching {
            val parsed = util.parse(e164, region)
            if (util.isValidNumber(
                    parsed,
                )
            ) {
                util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL)
            } else {
                e164
            }
        }.getOrDefault(e164)
            .replace('-', ' ')
    }

    /** True when both digit strings are the same number, even if one includes the country code. */
    fun sameDigits(
        stored: String,
        callDigits: String,
    ): Boolean {
        val left = stored.filter { it.isDigit() }
        val right = callDigits.filter { it.isDigit() }
        if (left.isEmpty() || right.isEmpty()) return false
        if (left == right) return true
        // Same length but different digits are different numbers. Without this, any two numbers of the same
        // length matched, so one number on the list stopped every call that arrived in the same format.
        if (left.length == right.length) return false
        val shorter = minOf(left.length, right.length)
        if (shorter < MIN_SHARED_DIGITS) return false
        val longer = if (left.length >= right.length) left else right
        val shortText = if (left.length <= right.length) left else right
        return longer.endsWith(shortText)
    }

    /** Emergency numbers always ring, even if someone put them on the quiet list. */
    fun isEmergency(
        digits: String,
        region: String = DEFAULT_REGION,
    ): Boolean {
        val only = digits.filter { it.isDigit() }
        if (only.isEmpty()) return false
        if (only in ALWAYS_RING) return true
        return runCatching { ShortNumberInfo.getInstance().isEmergencyNumber(only, region) }.getOrDefault(false)
    }

    private val ALWAYS_RING = setOf("911", "112", "988", "999")
}
