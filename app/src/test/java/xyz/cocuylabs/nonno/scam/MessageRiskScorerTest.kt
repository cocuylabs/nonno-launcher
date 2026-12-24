package xyz.cocuylabs.nonno.scam

import xyz.cocuylabs.nonno.callscreening.RiskLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MessageRiskScorerTest {
    private fun level(text: String) = MessageRiskScorer.score(text).level

    private fun reasons(text: String) = MessageRiskScorer.score(text).reasons

    @Test
    fun commonScamTextsAreRed() {
        assertEquals(
            RiskLevel.RED,
            level("USPS: Your package could not be delivered. Update your address: usps.com-track.info/p"),
        )
        assertEquals(RiskLevel.RED, level("Chase: your account is locked. Verify now at http://192.168.4.20/login"))
        assertEquals(RiskLevel.RED, level("Hola mamá, cambié de número. Envíame el código que te llegó por mensaje"))
        assertEquals(RiskLevel.RED, level("Seu cartão foi bloqueado. Confirme a sua senha em bit.ly/3xYz"))
        assertEquals(RiskLevel.RED, level("Your Amazon order is suspended: amaz0n-support.com"))
        assertEquals(RiskLevel.RED, level("Congratulations, you won a prize! Pay the fee with gift cards"))
    }

    @Test
    fun theReasonsAreNamed() {
        assertTrue(MessageReason.SHORT_LINK in reasons("Mira esto bit.ly/abc"))
        assertTrue(MessageReason.LOOKALIKE_LINK in reasons("paypa1.com/secure"))
        assertTrue(MessageReason.LOOKALIKE_LINK in reasons("http://xn--pypal-4ve.com"))
        assertTrue(MessageReason.NUMBER_LINK in reasons("http://10.0.0.1/a"))
        assertTrue(MessageReason.PAYMENT in reasons("paga con tarjetas de regalo"))
        assertTrue(MessageReason.PRIZE in reasons("¡Ganaste un premio!"))
        assertTrue(MessageReason.URGENCY in reasons("Último aviso: su cuenta será cerrada"))
    }

    @Test
    fun oneSoftSignIsOrange() {
        assertEquals(RiskLevel.ORANGE, level("Mira este video bit.ly/abc"))
    }

    @Test
    fun ordinaryMessagesHaveNoSigns() {
        assertEquals(RiskLevel.GREEN, level("Hola mamá, ¿cómo estás? Paso a las 5 por ti"))
        assertEquals(RiskLevel.GREEN, level("Your verification code is 482913. Do not share it with anyone."))
        assertEquals(RiskLevel.GREEN, level("Tu cita con el Dr. López es mañana a las 10. Responde SI para confirmar"))
        assertEquals(RiskLevel.GREEN, level("Feliz cumpleaños, abuela! Felicidades"))
        assertEquals(RiskLevel.GREEN, level("Your order shipped: https://www.amazon.com/gp/your-account/order-details"))
        assertEquals(RiskLevel.GREEN, level("Track it at https://tools.usps.com/go/TrackConfirmAction"))
        assertEquals(RiskLevel.GREEN, level("Parabéns pelo aniversário, vó!"))
        assertEquals(RiskLevel.GREEN, level(""))
    }

    @Test
    fun aVeryLongTextIsCut() {
        val long = "a ".repeat(100_000) + "bit.ly/x"
        assertEquals(RiskLevel.GREEN, level(long))
    }
}
