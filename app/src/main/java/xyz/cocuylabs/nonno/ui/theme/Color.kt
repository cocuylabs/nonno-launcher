package xyz.cocuylabs.nonno.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette (see CLAUDE.md). All text/background pairs are WCAG AA or better.
val Cream = Color(0xFFFFFCF5)
val Navy = Color(0xFF14213D)
val NavySecondary = Color(0xFF43506B)
val Primary = Color(0xFF0B4F6C)
val Action = Color(0xFF0A6B3F)
val Danger = Color(0xFFA61B1B)
val Warning = Color(0xFFFFD166)
val NightBackground = Color(0xFF0F1B2E)

// Light surfaces and outline derived from the palette.
val CreamContainer = Color(0xFFF3ECDC)
val CreamOutline = Color(0xFF6B7690)

// Dark scheme accents (lightened for contrast on NightBackground).
val NightPrimary = Color(0xFF8CCBE6)
val NightAction = Color(0xFF7FD9A8)
val NightDanger = Color(0xFFFFB4AB)
val NightContainer = Color(0xFF1B2B45)
val NightOutline = Color(0xFF9AA6C0)
val NightTextSecondary = Color(0xFFC3CBDB)

// Surface roles. Text on each light tint is navy; text on each dark tint is cream.
val SurfaceGroupBottom = Color(0xFFF3EBDD)
val SurfaceInfo = Color(0xFFE7F3F8)
val SurfaceWarning = Color(0xFFFFF4D6)
val SurfaceDanger = Color(0xFFFBEAEA)
val SurfaceRaised = Color(0xFFFFFEFB)
val NightInfo = Color(0xFF173246)
val NightWarning = Color(0xFF3A3118)
val NightDangerSurface = Color(0xFF3E2426)
val NightRaised = Color(0xFF243656)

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
