package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Gaps and padding. Screen spacing stays on this list.
 * A 56 dp touch target, a 64 dp icon, a 72 dp key, and the 2 dp stroke
 * stay as their own tokens: the product rules already require them, and
 * they are not gaps.
 */
object Space {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp

    /**
     * The side margin of every screen. One padding per level (JC, 2026-12-29): with 24 here, a card and a note inside
     * it left a note's text a third of a 360 dp phone's width.
     */
    val edge = 16.dp
}

/** Home tile, card and button, quiet row, field and note, home icon, and the label that sits on a photo. */
object Radius {
    val tile = 28.dp
    val card = 24.dp
    val row = 20.dp
    val field = 12.dp
    val icon = 16.dp
    val label = 8.dp
}

/** Sizes that are not gaps: touch, key, icon, and the basic tile. */
object Measure {
    val touch = 56.dp
    val key = 72.dp
    val icon = 64.dp
    val iconMin = 48.dp

    /** The classic home's «Aspecto limpio» (plan 025): marks of 52, like an ordinary launcher. */
    val iconClean = 52.dp
    val logoPlate = 48.dp
    val medal = 48.dp
    val tileMin = 132.dp
    val row = 72.dp
    val quietMark = 28.dp

    /** The family photo: a circle by the clock (F3) and the height of its frame on top (F2), plan 021. */
    val photoCircle = 120.dp

    // The call screen (plan 003): the caller's initial, and Contestar and Colgar, the largest buttons in Nonno.
    val callAvatar = 112.dp
    val callButton = 96.dp
    val photoFrame = 220.dp
    val previewCell = 20.dp

    /** The three bars of a drag handle: each [handleBar] tall, [handleGap] apart. */
    val handleBar = 3.dp
    val handleGap = 6.dp

    /** Side padding of a name on its plate over a photo. */
    val labelInset = 6.dp
    val mark = 32.dp
    val qr = 240.dp
    val wordmark = 160.dp
}

/** Flat, or raised. In dark theme a raised surface changes tone and draws no shadow. */
object Elevation {
    val flat = 0.dp
    val raised = 4.dp
}

/** Stroke around a choice. Not a gap, so it sits outside [Space]. */
val Stroke = 2.dp

/** Selected choice. Thicker than [Stroke], and on the spacing scale. */
val StrokeSelected = Space.xxs

/** The ring around the family photo by the clock. */
val StrokePhoto = 3.dp
