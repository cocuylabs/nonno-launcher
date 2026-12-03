package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Minimum touch target size for every interactive element (product rule). */
val MinTouchTarget = 56.dp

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
        error = Danger,
        onError = Cream,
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
        error = NightDanger,
        onError = NightBackground,
    )

@Composable
fun NonnoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NonnoTypography,
        content = content,
    )
}
