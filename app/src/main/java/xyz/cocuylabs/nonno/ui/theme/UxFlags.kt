package xyz.cocuylabs.nonno.ui.theme

/**
 * Ideas from the design kit that change a red-rule behaviour. They stay off
 * until the family confirms them. Turning one on does not reject a call.
 */
internal object UxFlags {
    /**
     * Basic home: delivery, storage, and Help sit in a quiet group under the
     * daily grid. While this is off, the helper can still reorder every button.
     */
    var quietHomeRows: Boolean = false

    /**
     * Delivery: pick a length, then confirm. While this is off, one tap opens
     * the window, as it does today.
     */
    var deliveryConfirm: Boolean = false
}
