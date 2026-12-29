package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import xyz.cocuylabs.nonno.R

/** Atkinson Hyperlegible Next (SIL OFL), variable weight font. */
@OptIn(ExperimentalTextApi::class)
val AtkinsonHyperlegible =
    FontFamily(
        listOf(
            FontWeight.Normal,
            FontWeight.Medium,
            FontWeight.SemiBold,
            FontWeight.Bold,
        ).map { weight ->
            Font(
                resId = R.font.atkinson_hyperlegible_next,
                weight = weight,
                variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
            )
        },
    )

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
) = TextStyle(
    fontFamily = AtkinsonHyperlegible,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight,
)

/** In-app text scale. Normal is the current size. It stacks on the system font size, and body text stays at least 20sp. */
enum class TextSize(
    val scale: Float,
) {
    NORMAL(1f),
    LARGE(1.25f),
    LARGER(1.5f),
    LARGEST(1.75f),
    ;

    companion object {
        fun fromName(raw: String?): TextSize = entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

/**
 * Body and label text never go below 20sp (product rule for older adults). Line heights are tight on
 * purpose (JC, 2026-12-24): about 1.15 for rows and buttons, 1.35 for body, 1.4 for help, so a name or a
 * line that wraps to two lines does not eat the screen.
 */
val NonnoTypography =
    Typography(
        displayLarge = style(84, 88, FontWeight.SemiBold),
        displayMedium = style(56, 64, FontWeight.SemiBold),
        displaySmall = style(48, 56, FontWeight.Bold),
        headlineLarge = style(36, 42, FontWeight.Bold),
        headlineMedium = style(32, 38, FontWeight.Bold),
        headlineSmall = style(28, 32, FontWeight.SemiBold),
        titleLarge = style(26, 30, FontWeight.SemiBold),
        titleMedium = style(24, 28, FontWeight.SemiBold),
        titleSmall = style(22, 28, FontWeight.SemiBold),
        bodyLarge = style(22, 30),
        bodyMedium = style(20, 28),
        bodySmall = style(20, 28),
        labelLarge = style(24, 28, FontWeight.Bold),
        labelMedium = style(20, 24, FontWeight.Medium),
        labelSmall = style(20, 24, FontWeight.Medium),
    )

/** Share of the font scale that headings get. Body text scales fully. */
internal const val TITLE_SCALE_SHARE = 0.35f
internal const val LABEL_SCALE_SHARE = 0.6f

/**
 * Big roles grow less than body text, like Android 14's nonlinear font scaling: a heading at
 * [fontScale] ends up [share] of the way to a full-scale size. Measured on the font, the longest title
 * word we ship («emparejamiento», 242 px at 32) still fits a 360 dp screen at 1.75. Below 1 it is linear.
 */
internal fun nonlinearSize(
    sizeSp: Float,
    fontScale: Float,
    share: Float,
): Float {
    if (fontScale <= 1f) return sizeSp
    return sizeSp * (1f + (fontScale - 1f) * share) / fontScale
}

private fun TextStyle.scaledShare(
    fontScale: Float,
    share: Float,
): TextStyle =
    copy(
        fontSize = nonlinearSize(fontSize.value, fontScale, share).sp,
        lineHeight = nonlinearSize(lineHeight.value, fontScale, share).sp,
    )

/** [NonnoTypography] for the current font scale: headings and rows grow less than body text. */
internal fun nonnoTypography(fontScale: Float): Typography =
    NonnoTypography.copy(
        headlineLarge = NonnoTypography.headlineLarge.scaledShare(fontScale, TITLE_SCALE_SHARE),
        headlineMedium = NonnoTypography.headlineMedium.scaledShare(fontScale, TITLE_SCALE_SHARE),
        headlineSmall = NonnoTypography.headlineSmall.scaledShare(fontScale, LABEL_SCALE_SHARE),
        titleLarge = NonnoTypography.titleLarge.scaledShare(fontScale, LABEL_SCALE_SHARE),
    )

/**
 * Type roles from the design tokens. Clock is the basic-home time and the ceiling
 * for its fitted size. Date is a large figure line, such as the free space. Title is
 * a screen header. Label is a row, and the weekday under the clock.
 * Button is a button label. Body is the main sentence. Help is the shorter
 * line. Icon name sits under a classic icon. Code is a recovery or approval
 * code, with tabular figures.
 */
object NonnoType {
    private val type: Typography
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography

    val clock: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.displayLarge.copy(fontFeatureSettings = TABULAR, letterSpacing = CLOCK_TRACKING.em)
    val clockCompact: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.displayMedium.copy(fontFeatureSettings = TABULAR, letterSpacing = CLOCK_TRACKING.em)
    val date: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.headlineSmall
    val title: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.headlineMedium
    val label: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.titleLarge
    val button: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.labelLarge
    val body: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.bodyLarge
    val help: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.bodyMedium
    val iconName: TextStyle
        @Composable @ReadOnlyComposable
        get() = type.labelMedium

    /**
     * The classic home's «Aspecto limpio» (plan 025): 18 instead of 20, the one place below the 20 floor, behind a
     * switch the helper turns on for someone who reads well (JC, 2026-12-29).
     */
    val iconNameClean: TextStyle
        @Composable @ReadOnlyComposable
        get() =
            type.labelMedium.let {
                it.copy(
                    fontSize = it.fontSize * CLEAN_NAME_SHARE,
                    lineHeight =
                        it.lineHeight * CLEAN_NAME_SHARE,
                )
            }
    val code: TextStyle
        @Composable @ReadOnlyComposable
        get() =
            type.displaySmall.copy(
                fontFeatureSettings = TABULAR,
                letterSpacing = 0.08.em,
            )

    private const val CLEAN_NAME_SHARE = 0.9f
    private const val TABULAR = "tnum"
    private const val CLOCK_TRACKING = -0.03
}
