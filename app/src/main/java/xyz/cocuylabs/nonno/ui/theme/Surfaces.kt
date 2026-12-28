package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Color by role, for the chosen [NonnoPalette] (plan 019, Tonal profundo). [dark] is true in dark theme:
 * raised surfaces change tone and draw no shadow. [page] and [card] are the settings page and its cards.
 * [tone], [onTone] and [toneEdge] draw an everyday home button; [medal] and [onMedal] its round mark;
 * [accent] the weekday, quiet-row marks and chevrons; [edge] the neutral border of quiet rows and the Dynamic Header notices.
 */
@Immutable
internal data class NonnoSurfaces(
    val palette: NonnoPalette,
    val dark: Boolean,
    val screen: Color,
    val onScreen: Color,
    val page: Color,
    val card: Color,
    val selected: Color,
    val onSelected: Color,
    val info: Color,
    val onInfo: Color,
    val warning: Color,
    val onWarning: Color,
    val danger: Color,
    val onDanger: Color,
    val raised: Color,
    val onRaised: Color,
    val tone: Color,
    val onTone: Color,
    val toneEdge: Color,
    val medal: Color,
    val onMedal: Color,
    val accent: Color,
    val edge: Color,
)

internal fun lightSurfaces(palette: NonnoPalette) =
    NonnoSurfaces(
        palette = palette,
        dark = false,
        screen = Cream,
        onScreen = Navy,
        page = CreamContainer,
        card = Cream,
        selected = palette.soft,
        onSelected = palette.ink,
        info = palette.soft,
        onInfo = Navy,
        warning = SurfaceWarning,
        onWarning = Navy,
        danger = SurfaceDanger,
        onDanger = Danger,
        raised = SurfaceRaised,
        onRaised = Navy,
        tone = palette.tone,
        onTone = palette.ink,
        toneEdge = palette.full,
        medal = palette.full,
        onMedal = Cream,
        accent = palette.full,
        edge = CreamEdge,
    )

internal fun darkSurfaces(palette: NonnoPalette) =
    NonnoSurfaces(
        palette = palette,
        dark = true,
        screen = NightBackground,
        onScreen = Cream,
        page = NightBackground,
        card = NightContainer,
        selected = palette.softNight,
        onSelected = Cream,
        info = palette.softNight,
        onInfo = Cream,
        warning = NightWarning,
        onWarning = Cream,
        danger = NightDangerSurface,
        onDanger = Cream,
        raised = NightRaised,
        onRaised = Cream,
        tone = palette.toneNight,
        onTone = Cream,
        toneEdge = palette.night,
        medal = palette.night,
        onMedal = NightBackground,
        accent = palette.night,
        edge = NightOutline,
    )

internal val LocalNonnoSurfaces = staticCompositionLocalOf { lightSurfaces(NonnoPalette.DEFAULT) }
