package xyz.cocuylabs.nonno.scam

import xyz.cocuylabs.nonno.callscreening.RiskLevel
import java.text.Normalizer

/** Why a shared message looks risky (plan 007). Each one is a short sentence on the screen. */
internal enum class MessageReason {
    SHORT_LINK,
    LOOKALIKE_LINK,
    NUMBER_LINK,
    URGENCY,
    PAYMENT,
    CODE_REQUEST,
    PRIZE,
}

internal data class MessageRisk(
    val level: RiskLevel,
    val reasons: List<MessageReason>,
)

/**
 * Scores a message the person shared with Nonno, on the phone and in memory only (D2). GREEN means «no signs
 * we can see», never «safe» (D3, rule 11). One soft sign is ORANGE; a lookalike or numeric link, a request for a
 * code, or two signs together are RED.
 */
internal object MessageRiskScorer {
    /** Longer texts are cut: the signs are at the start, and the regexes stay fast. */
    const val MAX_CHARS = 5000

    private val SHORTENERS =
        setOf(
            "bit.ly",
            "tinyurl.com",
            "t.co",
            "goo.gl",
            "ow.ly",
            "is.gd",
            "cutt.ly",
            "rb.gy",
            "shorturl.at",
            "t.ly",
            "tiny.cc",
            "buff.ly",
            "rebrand.ly",
            "s.id",
            "v.gd",
            "qrco.de",
        )

    /** Brands that scam texts imitate. A link is fine only when the brand is the registered name itself. */
    private val BRANDS =
        listOf(
            "paypal",
            "amazon",
            "apple",
            "icloud",
            "google",
            "microsoft",
            "netflix",
            "usps",
            "fedex",
            "ups",
            "dhl",
            "chase",
            "wellsfargo",
            "bankofamerica",
            "citi",
            "medicare",
            "irs",
            "ssa",
            "walmart",
            "zelle",
            "venmo",
            "coinbase",
            "whatsapp",
            "facebook",
            "instagram",
            "correos",
            "bradesco",
            "itau",
            "nubank",
            "santander",
        )

    private val LINK =
        Regex("""(?:https?://|www\.)?((?:[a-z0-9-]+\.)+[a-z]{2,}|\d{1,3}(?:\.\d{1,3}){3})(?::\d+)?(?:/\S*)?""")
    private val NUMBER_HOST = Regex("""\d{1,3}(?:\.\d{1,3}){3}""")

    private val URGENCY =
        words(
            "urgent",
            "immediately",
            "final notice",
            "last notice",
            "suspended",
            "locked",
            "within 24 hours",
            "act now",
            "expires today",
            "will be closed",
            "will be cut",
            "urgente",
            "inmediatamente",
            "suspendida",
            "suspendido",
            "bloqueada",
            "bloqueado",
            "ultimo aviso",
            "en 24 horas",
            "hoy mismo",
            "vence hoy",
            "sera cerrada",
            "te cortan",
            "imediatamente",
            "suspensa",
            "suspenso",
            "em 24 horas",
            "hoje mesmo",
            "vence hoje",
            "sera encerrada",
        )

    private val PAYMENT =
        words(
            "gift card",
            "gift cards",
            "itunes card",
            "google play card",
            "bitcoin",
            "crypto",
            "wire transfer",
            "western union",
            "moneygram",
            "tarjeta de regalo",
            "tarjetas de regalo",
            "cripto",
            "criptomoneda",
            "cartao-presente",
            "cartao presente",
            "cartoes-presente",
            "criptomoeda",
        )

    private val PRIZE =
        words(
            "you won",
            "you have won",
            "you've won",
            "winner",
            "claim your prize",
            "prize",
            "ganaste",
            "has ganado",
            "ganador",
            "premio",
            "reclama tu",
            "voce ganhou",
            "ganhador",
            "premio",
            "resgate seu",
        )

    // An ordinary text that carries a code («Your code is 123456») is fine; one that asks you to hand it over is not.
    private val CODE_REQUEST =
        Regex(
            listOf(
                "send|share|give|tell|reply with|confirm|provide|read me" to "code|password|pin",
                "envia|envianos|enviame|comparte|dame|dime|danos|responde con|confirma|dictame" to
                    "codigo|clave|contrasena",
                "envie|mande|compartilhe|me passe|informe|responda com|confirme" to "codigo|senha",
            ).joinToString("|") { (verb, thing) -> """\b($verb)\b(?:\W+\w+){0,4}?\W+($thing)\b""" },
        )

    fun score(raw: String): MessageRisk {
        val text = plain(raw.take(MAX_CHARS))
        val reasons = mutableListOf<MessageReason>()
        val hosts = LINK.findAll(text).map { it.groupValues[1] }.toList()
        val short = hosts.any { host -> SHORTENERS.any { host == it || host.endsWith(".$it") } }
        if (short) reasons += MessageReason.SHORT_LINK
        if (hosts.any { looksLike(it) }) reasons += MessageReason.LOOKALIKE_LINK
        if (hosts.any { NUMBER_HOST.matches(it) }) reasons += MessageReason.NUMBER_LINK
        if (URGENCY.containsMatchIn(text)) reasons += MessageReason.URGENCY
        if (PAYMENT.containsMatchIn(text)) reasons += MessageReason.PAYMENT
        if (CODE_REQUEST.containsMatchIn(text)) reasons += MessageReason.CODE_REQUEST
        if (PRIZE.containsMatchIn(text)) reasons += MessageReason.PRIZE
        val grave = reasons.any { it in GRAVE }
        val level =
            when {
                reasons.isEmpty() -> RiskLevel.GREEN
                grave || reasons.size >= 2 -> RiskLevel.RED
                else -> RiskLevel.ORANGE
            }
        return MessageRisk(level, reasons)
    }

    private val GRAVE = setOf(MessageReason.LOOKALIKE_LINK, MessageReason.NUMBER_LINK, MessageReason.CODE_REQUEST)

    /** `xn--` hosts, and hosts that spell a brand (also with 0 for o, 1 for l) without being that brand's own site. */
    private fun looksLike(host: String): Boolean {
        if (NUMBER_HOST.matches(host)) return false
        val labels = host.split('.')
        if (labels.any { it.startsWith("xn--") }) return true
        val registered = labels.takeLast(2).first()
        val spelled =
            host
                .replace('0', 'o')
                .replace('1', 'l')
                .replace('3', 'e')
                .replace('5', 's')
                .replace("rn", "m")
        return BRANDS.any { brand ->
            val exact = Regex("""(^|[.-])$brand([.-]|$)""").containsMatchIn(spelled)
            val inHost = exact || (spelled.contains(brand) && brand.length >= 5)
            inHost && registered != brand
        }
    }

    private fun words(vararg list: String): Regex =
        Regex(list.joinToString("|", """\b(""", """)\b""") { Regex.escape(it) })

    /** Lowercase and without accents, so «código» and «codigo» read the same. */
    private fun plain(text: String): String =
        Normalizer
            .normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("""\p{Mn}+"""), "")
}
