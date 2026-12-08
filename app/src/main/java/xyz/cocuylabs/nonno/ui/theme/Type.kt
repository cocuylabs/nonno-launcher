package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.material3.Typography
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

/** Body and label text never go below 20sp (product rule for older adults). */
val NonnoTypography =
    Typography(
        displayLarge = style(96, 104, FontWeight.Bold),
        displayMedium = style(56, 64, FontWeight.Bold),
        displaySmall = style(48, 56, FontWeight.Bold),
        headlineLarge = style(36, 44, FontWeight.Bold),
        headlineMedium = style(32, 40, FontWeight.Bold),
        headlineSmall = style(28, 36, FontWeight.SemiBold),
        titleLarge = style(26, 34, FontWeight.SemiBold),
        titleMedium = style(24, 32, FontWeight.SemiBold),
        titleSmall = style(22, 30, FontWeight.SemiBold),
        bodyLarge = style(22, 32),
        bodyMedium = style(20, 30),
        bodySmall = style(20, 28),
        labelLarge = style(24, 30, FontWeight.Bold),
        labelMedium = style(20, 26, FontWeight.Medium),
        labelSmall = style(20, 26, FontWeight.Medium),
    )

/**
 * Type roles from the design tokens. Clock is the basic-home time and the ceiling
 * for its fitted size. Date is a large figure line, such as the free space. Title is
 * a screen header. Label is a row.
 * Button is a button label. Body is the main sentence. Help is the shorter
 * line. Icon name sits under a classic icon. Code is a recovery or approval
 * code, with tabular figures.
 */
object NonnoType {
    val clock: TextStyle get() = NonnoTypography.displayLarge.copy(fontFeatureSettings = TABULAR)
    val clockCompact: TextStyle get() = NonnoTypography.displayMedium.copy(fontFeatureSettings = TABULAR)
    val date: TextStyle get() = NonnoTypography.headlineSmall
    val title: TextStyle get() = NonnoTypography.headlineMedium
    val label: TextStyle get() = NonnoTypography.titleLarge
    val button: TextStyle get() = NonnoTypography.labelLarge
    val body: TextStyle get() = NonnoTypography.bodyLarge
    val help: TextStyle get() = NonnoTypography.bodyMedium
    val iconName: TextStyle get() = NonnoTypography.labelMedium
    val code: TextStyle
        get() =
            NonnoTypography.displaySmall.copy(
                fontFeatureSettings = TABULAR,
                letterSpacing = 0.08.em,
            )

    private const val TABULAR = "tnum"
}
