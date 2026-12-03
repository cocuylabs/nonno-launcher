package xyz.cocuylabs.nonno.family

import xyz.cocuylabs.nonno.callscreening.RiskLevel

/** A number the helper asked Nonno to quiet. [untilMillis] of 0 means it does not expire. */
data class NumberBan(
    val e164: String,
    val bannedAtMillis: Long,
    val untilMillis: Long,
    val silencedCount: Int,
)

/** One quieted call. Only the number, the time, and the warning level are kept. */
data class SilencedCall(
    val e164: String,
    val atMillis: Long,
    val level: String,
)

/** How long a new ban lasts. Month is the default. Null days means it does not expire. */
enum class BanSpan(
    val days: Int?,
) {
    WEEK(7),
    MONTH(30),
    QUARTER(90),
    FOREVER(null),
}

internal enum class CallQuiet { RING, QUIET_BAN, QUIET_RISKY }

internal object BanList {
    const val DAY_MILLIS = 86_400_000L
    const val LOG_CAP = 100

    fun untilMillis(
        now: Long,
        span: BanSpan,
    ): Long {
        val days = span.days ?: return 0L
        return now + days * DAY_MILLIS
    }

    fun active(
        ban: NumberBan,
        now: Long,
    ): Boolean = ban.untilMillis == 0L || now < ban.untilMillis

    fun encode(ban: NumberBan): String = "${ban.e164}\t${ban.bannedAtMillis}\t${ban.untilMillis}\t${ban.silencedCount}"

    fun decode(raw: String): NumberBan? {
        val parts = raw.split('\t')
        if (parts.size != 4) return null
        val e164 = parts[0]
        if (!e164.startsWith("+")) return null
        val bannedAt = parts[1].toLongOrNull() ?: return null
        val until = parts[2].toLongOrNull() ?: return null
        val count = parts[3].toIntOrNull() ?: return null
        if (bannedAt < 0L || until < 0L || count < 0) return null
        return NumberBan(e164, bannedAt, until, count)
    }

    /** Old saves had no expiry. They stay until the helper removes them. */
    fun migrate(legacy: Set<String>): List<NumberBan> =
        legacy
            .mapNotNull { raw -> raw.takeIf { it.startsWith("+") } }
            .distinct()
            .sorted()
            .map { NumberBan(it, bannedAtMillis = 0L, untilMillis = 0L, silencedCount = 0) }

    fun without(
        bans: List<NumberBan>,
        e164: String,
    ): List<NumberBan> = bans.filterNot { HelperNumbers.sameDigits(it.e164, e164) }

    fun noteSilence(
        bans: List<NumberBan>,
        digits: String,
        now: Long,
    ): Pair<List<NumberBan>, String?> {
        var matched: String? = null
        val next =
            bans.map { ban ->
                if (matched == null && active(ban, now) && HelperNumbers.sameDigits(ban.e164, digits)) {
                    matched = ban.e164
                    ban.copy(silencedCount = ban.silencedCount + 1)
                } else {
                    ban
                }
            }
        return next to matched
    }

    fun encodeLog(call: SilencedCall): String = "${call.e164}\t${call.atMillis}\t${call.level}"

    fun decodeLog(raw: String): SilencedCall? {
        val parts = raw.split('\t')
        if (parts.size != 3 || !parts[0].startsWith("+")) return null
        val at = parts[1].toLongOrNull() ?: return null
        if (at < 0L || parts[2].isBlank()) return null
        return SilencedCall(parts[0], at, parts[2])
    }

    fun prependLog(
        log: List<SilencedCall>,
        call: SilencedCall,
    ): List<SilencedCall> = (listOf(call) + log).take(LOG_CAP)
}

/**
 * Rings unless the helper asked to quiet this exact number, or turned on quieting for orange and red.
 * A saved contact, a whitelist number, an emergency number, or a hidden number always rings.
 * Without contacts permission nothing is quieted, because Nonno cannot prove it is not a saved contact.
 * This never means the call should be rejected.
 */
internal fun quietCall(
    risky: Boolean,
    bans: List<NumberBan>,
    whitelist: Set<String>,
    contactsKnown: Boolean,
    inContacts: Boolean,
    emergency: Boolean,
    level: RiskLevel,
    digits: String,
    now: Long,
): CallQuiet {
    if (digits.isEmpty() || emergency || !contactsKnown || inContacts) return CallQuiet.RING
    if (whitelist.any { HelperNumbers.sameDigits(it, digits) }) return CallQuiet.RING
    if (bans.any { BanList.active(it, now) && HelperNumbers.sameDigits(it.e164, digits) }) return CallQuiet.QUIET_BAN
    if (risky && (level == RiskLevel.ORANGE || level == RiskLevel.RED)) return CallQuiet.QUIET_RISKY
    return CallQuiet.RING
}
