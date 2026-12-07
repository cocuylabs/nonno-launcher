package xyz.cocuylabs.nonno.callscreening

/** A saved contact, an always-ring number, or an emergency number never gets a risk warning. */
internal fun warnsAbout(
    risk: CallRisk,
    savedContact: Boolean,
    whitelisted: Boolean,
    emergency: Boolean,
): Boolean = risk.warns && !savedContact && !whitelisted && !emergency
