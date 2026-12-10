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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.R

object EInkPalette {
    val Paper = Color(0xFFFFFFFF)
    val Ink = Color(0xFF000000)
}

object InkstoneFonts {
    /** Sturdy archival slab serif for huge tabletop numerals and crisp UI controls. */
    val Display = FontFamily(
        Font(R.font.bitter_bold, FontWeight.Bold),
        Font(R.font.bitter_bold, FontWeight.ExtraBold),
        Font(R.font.bitter_black, FontWeight.Black),
    )

    /** Carved-stone inscription serif for player badges and menu headers. */
    val Heading = FontFamily(
        Font(R.font.cinzel_bold, FontWeight.Bold),
        Font(R.font.cinzel_extrabold, FontWeight.ExtraBold),
        Font(R.font.cinzel_extrabold, FontWeight.Black),
    )
}

/**
 * Pure 1-bit (black & white) geometric fill patterns for player seat identity bars.
 *
 * Avoids mid-grays and pastels that dither or wash out on Carta 1300 / Boox fast refresh
 * modes (A2/Speed/DU), keeping every seat unmistakable from across the table.
 */
enum class SeatPattern {
    SOLID,
    DIAGONAL_STRIPE,
    CHECKER,
    DOUBLE_RULE,
    CROSSHATCH,
    DOTS,
}

enum class SeatEmblem {
    DIAMOND,
    CIRCLE,
    TRIANGLE,
    SQUARE,
    PLUS,
    RING,
}

data class PlayerStyle(
    val pattern: SeatPattern,
    val emblem: SeatEmblem,
    val invertedHeader: Boolean,
)

object PlayerStyles {
    val seatStyles: List<PlayerStyle> = listOf(
        // Seat 1 — Solid black band + solid inverted header
        PlayerStyle(pattern = SeatPattern.SOLID, emblem = SeatEmblem.DIAMOND, invertedHeader = true),
        // Seat 2 — Crisp diagonal stripes + outlined white header
        PlayerStyle(pattern = SeatPattern.DIAGONAL_STRIPE, emblem = SeatEmblem.CIRCLE, invertedHeader = false),
        // Seat 3 — Bold checkerboard + outlined white header (alternates vertically with Seat 1)
        PlayerStyle(pattern = SeatPattern.CHECKER, emblem = SeatEmblem.TRIANGLE, invertedHeader = false),
        // Seat 4 — Bold double ink rule + solid inverted header (alternates with Seats 2 & 3)
        PlayerStyle(pattern = SeatPattern.DOUBLE_RULE, emblem = SeatEmblem.SQUARE, invertedHeader = true),
        // Seat 5 — Crisp crosshatch lattice + solid inverted header
        PlayerStyle(pattern = SeatPattern.CROSSHATCH, emblem = SeatEmblem.PLUS, invertedHeader = true),
        // Seat 6 — Bold dot row + outlined white header
        PlayerStyle(pattern = SeatPattern.DOTS, emblem = SeatEmblem.RING, invertedHeader = false),
    )

    fun forSeat(seatIndex: Int): PlayerStyle =
        seatStyles[seatIndex.mod(seatStyles.size)]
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
        fontFamily = InkstoneFonts.Display,
        fontWeight = FontWeight.Black,
        fontSize = 84.sp,
        fontFeatureSettings = "tnum",
        color = EInkPalette.Ink,
    ),
    titleMedium = TextStyle(
        fontFamily = InkstoneFonts.Heading,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        color = EInkPalette.Ink,
    ),
    bodyMedium = TextStyle(
        fontFamily = InkstoneFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = EInkPalette.Ink,
    ),
    labelLarge = TextStyle(
        fontFamily = InkstoneFonts.Heading,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        color = EInkPalette.Ink,
    ),
)

/**
 * Pure 1-bit high-contrast, zero-ripple Material 3 theme tuned for monochrome e-ink panels.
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
