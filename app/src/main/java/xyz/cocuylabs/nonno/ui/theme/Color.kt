package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.ui.graphics.Color

// Fixed brand colors (see CLAUDE.md). Every text pair passes 7:1, every border 3:1 (PaletteContrastTest).
val Cream = Color(0xFFFFFCF5)
val Navy = Color(0xFF14213D)
val NavySecondary = Color(0xFF43506B)

// Darkened from 0A6B3F so cream on it passes 7:1 (JC, 2026-12-24, plan 019).
val Action = Color(0xFF09623A)
val Danger = Color(0xFFA61B1B)
val Warning = Color(0xFFFFD166)
val NightBackground = Color(0xFF0F1B2E)

// Light surfaces and outline derived from the palette.
val CreamContainer = Color(0xFFF3ECDC)
val CreamOutline = Color(0xFF6B7690)

/** Neutral border of quiet rows and the Dynamic Header notices: 3.3:1 on cream. It drops under 3:1 on [CreamContainer]. */
val CreamEdge = Color(0xFF878C99)

// Dark scheme accents (lightened for contrast on NightBackground).
val NightAction = Color(0xFF7FD9A8)
val NightDanger = Color(0xFFFFB4AB)
val NightContainer = Color(0xFF1B2B45)
val NightOutline = Color(0xFF9AA6C0)
val NightTextSecondary = Color(0xFFC3CBDB)

// Surface roles. Text on each light tint is navy; text on each dark tint is cream.
val SurfaceWarning = Color(0xFFFFF4D6)
val SurfaceDanger = Color(0xFFFBEAEA)
val SurfaceRaised = Color(0xFFFFFEFB)
val NightWarning = Color(0xFF3A3118)
val NightDangerSurface = Color(0xFF3E2426)
val NightRaised = Color(0xFF243656)

/**
 * The family's main color (plan 019, Tonal profundo). A measured list, not a free picker: none is green, red
 * or yellow, because those mean call, help and open. [full] fills and borders, [tone] is the home button
 * block (34 % on cream; [toneNight] 30 % on night), [ink] the name on the tone (35 % color, rest navy),
 * [soft] the chosen and info ground (10 %; [softNight] 16 %).
 */
enum class NonnoPalette(
    val full: Color,
    val night: Color,
    val tone: Color,
    val toneNight: Color,
    val ink: Color,
    val soft: Color,
    val softNight: Color,
) {
    PETROLEO(
        Color(0xFF0B4F6C),
        Color(0xFF8CCBE6),
        Color(0xFFACC1C6),
        Color(0xFF345065),
        Color(0xFF11314D),
        Color(0xFFE7EBE7),
        Color(0xFF23374B),
    ),
    MARINO(
        Color(0xFF1F3A6B),
        Color(0xFFA9C3EE),
        Color(0xFFB3BAC6),
        Color(0xFF3D4D68),
        Color(0xFF182A4D),
        Color(0xFFE9E9E7),
        Color(0xFF28364D),
    ),
    INDIGO(
        Color(0xFF3B3B8F),
        Color(0xFFB9B8F2),
        Color(0xFFBCBAD2),
        Color(0xFF424A69),
        Color(0xFF222A5A),
        Color(0xFFEBE9EB),
        Color(0xFF2A344D),
    ),
    CIRUELA(
        Color(0xFF5E2A5C),
        Color(0xFFE2B4DD),
        Color(0xFFC8B5C1),
        Color(0xFF4E4962),
        Color(0xFF2E2448),
        Color(0xFFEFE7E6),
        Color(0xFF31334A),
    ),
    CACAO(
        Color(0xFF6A3B22),
        Color(0xFFE9BE9E),
        Color(0xFFCCBAAD),
        Color(0xFF504C50),
        Color(0xFF322A34),
        Color(0xFFF0E9E0),
        Color(0xFF323540),
    ),
    GRAFITO(
        Color(0xFF33404F),
        Color(0xFFC2CCD8),
        Color(0xFFBABCBD),
        Color(0xFF455061),
        Color(0xFF1F2C43),
        Color(0xFFEBE9E4),
        Color(0xFF2C3749),
    ),
    ;

    companion object {
        val DEFAULT = PETROLEO

        /** A missing or unknown value is Petróleo, the color Nonno always had (CRITICAL rules 6 and 13). */
        fun fromName(raw: String?): NonnoPalette = entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}

/** Scrim over the home when a sheet or dialog is open. 56% night in light, 64% black in dark. */
val ScrimLight = Color(0x8F0F1B2E)
val ScrimDark = Color(0xA3000000)

/**
 * Plates over a home photo (clock, names, fixed bar). The words stay opaque.
 * JC chose this on 2026-12-09 so the photo shows through. Contrast then depends
 * on the photo.
 */
const val PHOTO_PLATE_ALPHA = 0.85f

fun Color.asPhotoPlate(): Color = copy(alpha = PHOTO_PLATE_ALPHA)
