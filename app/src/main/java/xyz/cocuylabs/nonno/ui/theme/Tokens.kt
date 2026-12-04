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
}

/** One radius for buttons and cards, a smaller one for fields, one for home icons. */
object Radius {
    val card = 24.dp
    val field = 12.dp
    val icon = 16.dp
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
