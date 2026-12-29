package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.family.ThemeChoice
import xyz.cocuylabs.nonno.ui.LocalReadAloud
import xyz.cocuylabs.nonno.ui.LocalTapWindow
import xyz.cocuylabs.nonno.ui.NonnoVoice

/** The phone's own font scale, before Nonno's text size is applied. Previews of a text size need it. */
internal val LocalSystemFontScale = staticCompositionLocalOf { 1f }

/** Minimum touch target size for every interactive element (product rule). */
val MinTouchTarget = Measure.touch

private fun lightColors(palette: NonnoPalette) =
    lightColorScheme(
        primary = palette.full,
        onPrimary = Cream,
        secondary = Action,
        onSecondary = Cream,
        tertiary = Warning,
        onTertiary = Navy,
        background = Cream,
        onBackground = Navy,
        surface = Cream,
        onSurface = Navy,
        surfaceVariant = CreamContainer,
        onSurfaceVariant = NavySecondary,
        surfaceContainer = CreamContainer,
        outline = CreamOutline,
        // OutlinedButton draws its border in outlineVariant; Material's default is under 2:1 on our backgrounds.
        outlineVariant = CreamOutline,
        error = Danger,
        onError = Cream,
        scrim = ScrimLight,
    )

private fun darkColors(palette: NonnoPalette) =
    darkColorScheme(
        primary = palette.night,
        onPrimary = NightBackground,
        secondary = NightAction,
        onSecondary = NightBackground,
        tertiary = Warning,
        onTertiary = Navy,
        background = NightBackground,
        onBackground = Cream,
        surface = NightBackground,
        onSurface = Cream,
        surfaceVariant = NightContainer,
        onSurfaceVariant = NightTextSecondary,
        surfaceContainer = NightContainer,
        outline = NightOutline,
        outlineVariant = NightOutline,
        error = NightDanger,
        onError = NightBackground,
        scrim = ScrimDark,
    )

@Composable
fun NonnoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: NonnoPalette = NonnoPalette.DEFAULT,
    content: @Composable () -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    val typography = remember(fontScale) { nonnoTypography(fontScale) }
    val surfaces = remember(darkTheme, palette) { if (darkTheme) darkSurfaces(palette) else lightSurfaces(palette) }
    val colors = remember(darkTheme, palette) { if (darkTheme) darkColors(palette) else lightColors(palette) }
    CompositionLocalProvider(LocalNonnoSurfaces provides surfaces) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            content = content,
        )
    }
}

/** System theme unless the family helper chose light or dark in Options, in the family's main color. */
@Composable
internal fun NonnoThemeFrom(
    settings: FamilySettings,
    maxFontScale: Float = MAX_FONT_SCALE,
    content: @Composable () -> Unit,
) {
    val choice by settings.theme.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val palette by settings.palette.collectAsState()
    val readAloud by settings.readAloud.collectAsState()
    val tapGuard by settings.tapGuard.collectAsState()
    val context = LocalContext.current
    // With TalkBack a double tap activates; the filter would eat it (plan 012, rule 12).
    val tapWindow = if (NonnoVoice.talkBackOn(context)) 0L else tapGuard.windowMillis
    val dark =
        when (choice) {
            ThemeChoice.SYSTEM -> isSystemInDarkTheme()
            ThemeChoice.LIGHT -> false
            ThemeChoice.DARK -> true
        }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalSystemFontScale provides density.fontScale,
        LocalReadAloud provides readAloud,
        LocalTapWindow provides tapWindow,
        LocalDensity provides
            Density(
                density = density.density,
                fontScale = cappedFontScale(density.fontScale, textSize.scale, maxFontScale),
            ),
    ) {
        NonnoTheme(darkTheme = dark, palette = palette, content = content)
    }
}
