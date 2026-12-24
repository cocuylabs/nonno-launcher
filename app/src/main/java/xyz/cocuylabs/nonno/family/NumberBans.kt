package xyz.cocuylabs.nonno.family

import xyz.cocuylabs.nonno.callscreening.RiskLevel

/** What the helper chose for a number (plan 001). Silence is the default; reject is never automatic. */
enum class BanAction { SILENCE, REJECT }

/**
 * A number the helper asked Nonno to silence or reject. [untilMillis] of 0 means it does not expire.
 * [silencedCount] counts every call it stopped, silenced or rejected. [note] says why, or who it is.
 */
data class NumberBan(
    val e164: String,
    val bannedAtMillis: Long,
    val untilMillis: Long,
    val silencedCount: Int,
    val action: BanAction = BanAction.SILENCE,
    val note: String = "",
    val lastCallMillis: Long = 0L,
)

/** One call Nonno silenced or rejected. Only the number, the time, the warning level and what was done are kept. */
data class SilencedCall(
    val e164: String,
    val atMillis: Long,
    val level: String,
    val action: BanAction = BanAction.SILENCE,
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

/** What the call screening does: ring, silence a number on the list, reject one, or silence a risky call. */
internal enum class CallQuiet { RING, QUIET_BAN, REJECT_BAN, QUIET_RISKY }

internal object BanList {
    const val DAY_MILLIS = 86_400_000L
    const val LOG_CAP = 100
    const val NOTE_MAX = 80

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

    /** The note, trimmed to [NOTE_MAX] and to one line. */
    fun cleanNote(raw: String): String = raw.replace(Regex("\\s+"), " ").trim().take(NOTE_MAX)

    /** Seven tab-separated fields; the note goes last and is escaped. Saves from 0.3.0 had the first four. */
    fun encode(ban: NumberBan): String =
        listOf(
            ban.e164,
            ban.bannedAtMillis,
            ban.untilMillis,
            ban.silencedCount,
            ban.action.name,
            ban.lastCallMillis,
            escape(ban.note),
        ).joinToString("\t")

    /** A record that makes no sense is dropped, never thrown (rule 6). A four-field record is an old silence. */
    fun decode(raw: String): NumberBan? {
        val parts = raw.split('\t')
        if (parts.size != 4 && parts.size != 7) return null
        val e164 = parts[0]
        if (!e164.startsWith("+")) return null
        val bannedAt = parts[1].toLongOrNull() ?: return null
        val until = parts[2].toLongOrNull() ?: return null
        val count = parts[3].toIntOrNull() ?: return null
        if (bannedAt < 0L || until < 0L || count < 0) return null
        if (parts.size == 4) return NumberBan(e164, bannedAt, until, count)
        val action = BanAction.entries.firstOrNull { it.name == parts[4] } ?: return null
        val lastCall = parts[5].toLongOrNull()?.takeIf { it >= 0L } ?: return null
        return NumberBan(e164, bannedAt, until, count, action, cleanNote(unescape(parts[6])), lastCall)
    }

    private fun escape(note: String): String = note.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

    private fun unescape(raw: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            if (c == '\\' && i + 1 < raw.length) {
                out.append(
                    when (raw[i + 1]) {
                        't' -> '\t'
                        'n' -> '\n'
                        else -> raw[i + 1]
                    },
                )
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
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

    /** Counts a call the list stopped and remembers when it came, so the helper sees it in the list. */
    fun noteCall(
        bans: List<NumberBan>,
        digits: String,
        now: Long,
    ): Pair<List<NumberBan>, NumberBan?> {
        var matched: NumberBan? = null
        val next =
            bans.map { ban ->
                if (matched == null && active(ban, now) && HelperNumbers.sameDigits(ban.e164, digits)) {
                    ban.copy(silencedCount = ban.silencedCount + 1, lastCallMillis = now).also { matched = it }
                } else {
                    ban
                }
            }
        return next to matched
    }

    fun encodeLog(call: SilencedCall): String = "${call.e164}\t${call.atMillis}\t${call.level}\t${call.action.name}"

    fun decodeLog(raw: String): SilencedCall? {
        val parts = raw.split('\t')
        if ((parts.size != 3 && parts.size != 4) || !parts[0].startsWith("+")) return null
        val at = parts[1].toLongOrNull() ?: return null
        if (at < 0L || parts[2].isBlank()) return null
        val action =
            if (parts.size ==
                4
            ) {
                BanAction.entries.firstOrNull { it.name == parts[3] } ?: return null
            } else {
                BanAction.SILENCE
            }
        return SilencedCall(parts[0], at, parts[2], action)
    }

    fun prependLog(
        log: List<SilencedCall>,
        call: SilencedCall,
    ): List<SilencedCall> = (listOf(call) + log).take(LOG_CAP)
}

/**
 * What happens to a call (plan 001). It rings unless the helper put this exact number on the list (silence or
 * reject, as they chose) or turned on silencing for orange and red. Always rings: an emergency number, the
 * paired helper, the always-ring list, a hidden number, and, for the risky opt-in, a saved contact or a call
 * Nonno cannot check against contacts. A number the helper added by hand applies even if it is a saved
 * contact: the helper saw its name when adding it (D4). Only the risky opt-in silences, and it never rejects.
 */
internal fun quietCall(
    risky: Boolean,
    bans: List<NumberBan>,
    whitelist: Set<String>,
    contactsKnown: Boolean,
    inContacts: Boolean,
    emergency: Boolean,
    helperDigits: String?,
    level: RiskLevel,
    digits: String,
    now: Long,
): CallQuiet {
    if (digits.isEmpty() || emergency) return CallQuiet.RING
    if (helperDigits != null && HelperNumbers.sameDigits(helperDigits, digits)) return CallQuiet.RING
    if (whitelist.any { HelperNumbers.sameDigits(it, digits) }) return CallQuiet.RING
    val ban = bans.firstOrNull { BanList.active(it, now) && HelperNumbers.sameDigits(it.e164, digits) }
    if (ban != null) return if (ban.action == BanAction.REJECT) CallQuiet.REJECT_BAN else CallQuiet.QUIET_BAN
    if (!contactsKnown || inContacts) return CallQuiet.RING
    if (risky && (level == RiskLevel.ORANGE || level == RiskLevel.RED)) return CallQuiet.QUIET_RISKY
    return CallQuiet.RING
}

/** How the call screening answers. Only an explicit reject on the list stops the call. */
internal data class ScreeningAnswer(
    val disallow: Boolean,
    val reject: Boolean,
    val silence: Boolean,
    val skipNotification: Boolean,
)

internal fun screeningAnswer(quiet: CallQuiet): ScreeningAnswer =
    when (quiet) {
        CallQuiet.RING -> {
            ScreeningAnswer(disallow = false, reject = false, silence = false, skipNotification = false)
        }

        CallQuiet.QUIET_BAN, CallQuiet.QUIET_RISKY -> {
            ScreeningAnswer(disallow = false, reject = false, silence = true, skipNotification = false)
        }

        // The call log keeps it (skipCallLog stays false), so there is a trace; no missed-call notification.
        CallQuiet.REJECT_BAN -> {
            ScreeningAnswer(disallow = true, reject = true, silence = false, skipNotification = true)
        }
    }
