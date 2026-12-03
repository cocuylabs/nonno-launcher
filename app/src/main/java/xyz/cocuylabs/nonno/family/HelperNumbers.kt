package xyz.cocuylabs.nonno.family

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil

/** Turns what the helper typed into E.164. A national number uses the US region (JC's parents). */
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

    /** True when both digit strings are the same number, even if one includes the country code. */
    fun sameDigits(
        stored: String,
        callDigits: String,
    ): Boolean {
        val left = stored.filter { it.isDigit() }
        val right = callDigits.filter { it.isDigit() }
        if (left.isEmpty() || right.isEmpty()) return false
        if (left == right) return true
        val shorter = minOf(left.length, right.length)
        if (shorter < MIN_SHARED_DIGITS) return false
        val longer = if (left.length >= right.length) left else right
        val shortText = if (left.length <= right.length) left else right
        return longer.endsWith(shortText)
    }
}
