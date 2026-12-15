package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.family.ThemeChoice

/** Minimum touch target size for every interactive element (product rule). */
val MinTouchTarget = Measure.touch

private val LightColors =
    lightColorScheme(
        primary = Primary,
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

private val DarkColors =
    darkColorScheme(
        primary = NightPrimary,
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
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNonnoSurfaces provides if (darkTheme) DarkSurfaces else LightSurfaces) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NonnoTypography,
            content = content,
        )
    }
}

/** System theme unless the family helper chose light or dark in Options. */
@Composable
internal fun NonnoThemeFrom(
    settings: FamilySettings,
    content: @Composable () -> Unit,
) {
    val choice by settings.theme.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val dark =
        when (choice) {
            ThemeChoice.SYSTEM -> isSystemInDarkTheme()
            ThemeChoice.LIGHT -> false
            ThemeChoice.DARK -> true
        }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides
            Density(
                density = density.density,
                fontScale = cappedFontScale(density.fontScale, textSize.scale),
            ),
    ) {
        NonnoTheme(darkTheme = dark, content = content)
    }
}
