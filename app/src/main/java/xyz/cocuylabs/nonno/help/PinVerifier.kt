package xyz.cocuylabs.nonno.help

const val PIN_LENGTH = 4

interface PinVerifier {
    fun isValid(pin: String): Boolean
}

/** Placeholder until the real, user-chosen PIN storage exists. Do not ship as-is. */
class PlaceholderPinVerifier : PinVerifier {
    override fun isValid(pin: String): Boolean = pin == PLACEHOLDER_PIN

    private companion object {
        const val PLACEHOLDER_PIN = "0000"
    }
}
