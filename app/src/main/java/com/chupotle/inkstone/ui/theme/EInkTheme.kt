package com.chupotle.inkstone.ui.theme

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object EInkPalette {
    val Paper = Color(0xFFFFFFFF)
    val Ink = Color(0xFF000000)
    // Used sparingly for secondary borders/indicators while staying sharp on 16-level e-ink
    val InkMuted = Color(0xFF333333)
}

/**
 * Light, high-contrast e-ink friendly tint for a player seat.
 *
 * Ordered so adjacent seats in 2–6 player layouts alternate luminance on monochrome e-ink
 * (e.g. Boox Go 7 B&W) while offering subtle MTG-inspired pastel splashes on color panels.
 * Every background retains >15:1 contrast with pure black (#000000) ink.
 */
data class PlayerTint(
    val background: Color,
    val accent: Color,
    val emblem: String,
)

object PlayerTints {
    val seatTints: List<PlayerTint> = listOf(
        // Seat 1 — Pure Paper + Stone Slate accent
        PlayerTint(
            background = Color(0xFFFFFFFF),
            accent = Color(0xFFD6D6D6),
            emblem = "◆",
        ),
        // Seat 2 — Pale Sky (Island)
        PlayerTint(
            background = Color(0xFFDFECF4),
            accent = Color(0xFFB3CFE0),
            emblem = "●",
        ),
        // Seat 3 — Pale Terracotta/Rose (Mountain)
        PlayerTint(
            background = Color(0xFFF3E2DC),
            accent = Color(0xFFE0BEB2),
            emblem = "▲",
        ),
        // Seat 4 — Pale Sage (Forest)
        PlayerTint(
            background = Color(0xFFEDF5EA),
            accent = Color(0xFFBDD6B6),
            emblem = "■",
        ),
        // Seat 5 — Pale Lavender (Swamp)
        PlayerTint(
            background = Color(0xFFE9E2F2),
            accent = Color(0xFFC9BCE0),
            emblem = "✦",
        ),
        // Seat 6 — Warm Parchment (Plains/Artifact)
        PlayerTint(
            background = Color(0xFFF6F1DF),
            accent = Color(0xFFE0D4AF),
            emblem = "✚",
        ),
    )

    fun forSeat(seatIndex: Int): PlayerTint =
        seatTints[seatIndex.mod(seatTints.size)]
}

private val EInkColorScheme = lightColorScheme(
    primary = EInkPalette.Ink,
    onPrimary = EInkPalette.Paper,
    secondary = EInkPalette.Ink,
    onSecondary = EInkPalette.Paper,
    background = EInkPalette.Paper,
    onBackground = EInkPalette.Ink,
    surface = EInkPalette.Paper,
    onSurface = EInkPalette.Ink,
    surfaceVariant = EInkPalette.Paper,
    onSurfaceVariant = EInkPalette.Ink,
    outline = EInkPalette.Ink,
    outlineVariant = EInkPalette.Ink,
)

private val EInkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 84.sp,
        fontFeatureSettings = "tnum",
        color = EInkPalette.Ink,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        color = EInkPalette.Ink,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = EInkPalette.Ink,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        color = EInkPalette.Ink,
    ),
)

/**
 * Pure high-contrast, zero-ripple Material 3 theme tuned for e-ink panels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EInkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EInkColorScheme,
        typography = EInkTypography,
    ) {
        CompositionLocalProvider(
            LocalRippleConfiguration provides null,
            content = content,
        )
    }
}
