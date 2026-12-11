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

enum class SeatEmblem {
    PLAINS,
    ISLAND,
    MOUNTAIN,
    FOREST,
    SWAMP,
    COLORLESS,
}

data class PlayerStyle(
    val emblem: SeatEmblem,
    val invertedHeader: Boolean,
    val tintBackground: Color,
)

/**
 * Rich, stepped-luminance player tints designed so each seat separates cleanly into
 * distinct grayscale bands on monochrome Carta 1300 e-ink panels while keeping pure
 * black (#000000) life totals crisp.
 */
object PlayerStyles {
    val seatStyles: List<PlayerStyle> = listOf(
        // Seat 1 — Plains / Warm Ochre (~88% Y)
        PlayerStyle(
            emblem = SeatEmblem.PLAINS,
            invertedHeader = true,
            tintBackground = Color(0xFFF2DFB0),
        ),
        // Seat 2 — Island / Cerulean Sky (~73% Y)
        PlayerStyle(
            emblem = SeatEmblem.ISLAND,
            invertedHeader = false,
            tintBackground = Color(0xFF9AC2DC),
        ),
        // Seat 3 — Mountain / Terracotta (~63% Y)
        PlayerStyle(
            emblem = SeatEmblem.MOUNTAIN,
            invertedHeader = false,
            tintBackground = Color(0xFFDC8B76),
        ),
        // Seat 4 — Forest / Soft Sage (~78% Y)
        PlayerStyle(
            emblem = SeatEmblem.FOREST,
            invertedHeader = true,
            tintBackground = Color(0xFFAED1A6),
        ),
        // Seat 5 — Swamp / Plum Dusk (~57% Y)
        PlayerStyle(
            emblem = SeatEmblem.SWAMP,
            invertedHeader = true,
            tintBackground = Color(0xFF9C84BA),
        ),
        // Seat 6 — Artifact / Cool Slate (~83% Y)
        PlayerStyle(
            emblem = SeatEmblem.COLORLESS,
            invertedHeader = false,
            tintBackground = Color(0xFFCBD5DB),
        ),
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
