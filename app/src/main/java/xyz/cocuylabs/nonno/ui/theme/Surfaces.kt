package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Color by role. [groupFlat] is true in dark theme: one tone, no gradient.
 * Light [groupTop] to [groupBottom] is a very small lightness step.
 */
@Immutable
internal data class NonnoSurfaces(
    val screen: Color,
    val onScreen: Color,
    val groupTop: Color,
    val groupBottom: Color,
    val groupFlat: Boolean,
    val selected: Color,
    val info: Color,
    val onInfo: Color,
    val warning: Color,
    val onWarning: Color,
    val danger: Color,
    val onDanger: Color,
    val raised: Color,
    val onRaised: Color,
)

internal val LightSurfaces =
    NonnoSurfaces(
        screen = Cream,
        onScreen = Navy,
        groupTop = Cream,
        groupBottom = SurfaceGroupBottom,
        groupFlat = false,
        selected = CreamContainer,
        info = SurfaceInfo,
        onInfo = Navy,
        warning = SurfaceWarning,
        onWarning = Navy,
        danger = SurfaceDanger,
        onDanger = Danger,
        raised = SurfaceRaised,
        onRaised = Navy,
    )

internal val DarkSurfaces =
    NonnoSurfaces(
        screen = NightBackground,
        onScreen = Cream,
        groupTop = NightContainer,
        groupBottom = NightContainer,
        groupFlat = true,
        selected = NightRaised,
        info = NightInfo,
        onInfo = Cream,
        warning = NightWarning,
        onWarning = Cream,
        danger = NightDangerSurface,
        onDanger = Cream,
        raised = NightRaised,
        onRaised = Cream,
    )

internal val LocalNonnoSurfaces = staticCompositionLocalOf { LightSurfaces }
