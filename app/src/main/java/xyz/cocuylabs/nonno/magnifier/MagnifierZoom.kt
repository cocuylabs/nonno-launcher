package xyz.cocuylabs.nonno.magnifier

/**
 * The magnifier's zoom steps (plan 011, D3): «Acercar» and «Alejar» move one step, never a pinch. The steps stop
 * at what the camera can do; a camera that cannot zoom stays at 1×.
 */
internal object MagnifierZoom {
    private val STEPS = listOf(1f, 2f, 3f, 4f, 6f, 8f)

    /** The steps this camera reaches, always starting at 1× and ending at its maximum when that is not a step. */
    fun steps(maxRatio: Float): List<Float> {
        if (!maxRatio.isFinite() || maxRatio <= 1f) return listOf(1f)
        val inside = STEPS.filter { it <= maxRatio }
        return if (inside.last() < maxRatio &&
            inside.last() < STEPS.last()
        ) {
            inside + minOf(maxRatio, STEPS.last())
        } else {
            inside
        }
    }

    /** The step after [current], or [current] when there is none. */
    fun closer(
        current: Float,
        maxRatio: Float,
    ): Float = steps(maxRatio).firstOrNull { it > current + EPSILON } ?: current

    /** The step before [current], or 1× when there is none. */
    fun farther(
        current: Float,
        maxRatio: Float,
    ): Float = steps(maxRatio).lastOrNull { it < current - EPSILON } ?: 1f

    fun canGoCloser(
        current: Float,
        maxRatio: Float,
    ): Boolean = closer(current, maxRatio) > current + EPSILON

    fun canGoFarther(current: Float): Boolean = current > 1f + EPSILON

    private const val EPSILON = 0.01f
}
