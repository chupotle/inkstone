package com.chupotle.inkstone.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.R

object EInkPalette {
    val Paper = Color(0xFFFFFFFF)
    val Ink = Color(0xFF000000)
    val Canvas = Color(0xFFF2F2F2)
    val SurfaceLow = Color(0xFFF7F7F7)
    val SurfaceHigh = Color(0xFFEBEBEB)
    val SurfaceHighest = Color(0xFFE0E0E0)
    val InkMuted = Color(0xFF222222)
    val OutlineSubtle = Color(0xFF767676)
}

object InkstoneDimens {
    val BoardOuterPadding = 3.dp
    val TileInset = 3.dp
    val CardBorderWidth = 1.5.dp
    val EmphasizedBorderWidth = 2.dp
    val DividerThickness = 1.dp
}

object InkstoneFonts {
    /** Sturdy archival slab serif reserved for large tabular life & damage numerals. */
    val Numerals = FontFamily(
        Font(R.font.bitter_bold, FontWeight.Bold),
        Font(R.font.bitter_bold, FontWeight.ExtraBold),
        Font(R.font.bitter_black, FontWeight.Black),
    )

    /** Clean Material 3 sans-serif for headers, player chips, badges, and menu controls. */
    val Ui = FontFamily.SansSerif
}

data class PlayerStyle(
    val tintBackground: Color,
)

/**
 * Ultra-light, stepped-luminance player tints (87%–97% sRGB Y) tuned for Boox Go 7
 * Carta 1300 contrast enhancement so each seat reads as a gentle, distinct paper tint
 * while keeping pure black (#000000) life totals razor-sharp.
 */
object PlayerStyles {
    val seatStyles: List<PlayerStyle> = listOf(
        // Seat 1 — Paper Ivory (~97% Y)
        PlayerStyle(tintBackground = Color(0xFFFDF9EC)),
        // Seat 2 — Pale Ice (~91% Y)
        PlayerStyle(tintBackground = Color(0xFFDCECF6)),
        // Seat 3 — Blush Clay (~89% Y)
        PlayerStyle(tintBackground = Color(0xFFF7DDD5)),
        // Seat 4 — Whisper Sage (~93% Y)
        PlayerStyle(tintBackground = Color(0xFFE4F2E0)),
        // Seat 5 — Mist Lilac (~87% Y)
        PlayerStyle(tintBackground = Color(0xFFE3DAEE)),
        // Seat 6 — Crisp Mist (~95% Y)
        PlayerStyle(tintBackground = Color(0xFFEFF3F5)),
    )

    fun forSeat(seatIndex: Int): PlayerStyle =
        seatStyles[seatIndex.mod(seatStyles.size)]
}

private val EInkColorScheme = lightColorScheme(
    primary = EInkPalette.Ink,
    onPrimary = EInkPalette.Paper,
    primaryContainer = EInkPalette.SurfaceHighest,
    onPrimaryContainer = EInkPalette.Ink,
    secondary = EInkPalette.InkMuted,
    onSecondary = EInkPalette.Paper,
    secondaryContainer = EInkPalette.SurfaceHigh,
    onSecondaryContainer = EInkPalette.Ink,
    tertiary = EInkPalette.Ink,
    onTertiary = EInkPalette.Paper,
    tertiaryContainer = EInkPalette.Canvas,
    onTertiaryContainer = EInkPalette.Ink,
    background = EInkPalette.Canvas,
    onBackground = EInkPalette.Ink,
    surface = EInkPalette.Paper,
    onSurface = EInkPalette.Ink,
    surfaceVariant = EInkPalette.SurfaceHigh,
    onSurfaceVariant = EInkPalette.InkMuted,
    surfaceContainerLowest = EInkPalette.Paper,
    surfaceContainerLow = EInkPalette.SurfaceLow,
    surfaceContainer = EInkPalette.Canvas,
    surfaceContainerHigh = EInkPalette.SurfaceHigh,
    surfaceContainerHighest = EInkPalette.SurfaceHighest,
    inverseSurface = EInkPalette.Ink,
    inverseOnSurface = EInkPalette.Paper,
    inversePrimary = EInkPalette.Paper,
    outline = EInkPalette.Ink,
    outlineVariant = EInkPalette.OutlineSubtle,
    error = EInkPalette.Ink,
    onError = EInkPalette.Paper,
    errorContainer = EInkPalette.InkMuted,
    onErrorContainer = EInkPalette.Paper,
)

private val EInkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val EInkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = InkstoneFonts.Numerals,
        fontWeight = FontWeight.Black,
        fontSize = 84.sp,
        fontFeatureSettings = "tnum",
        color = EInkPalette.Ink,
    ),
    displayMedium = TextStyle(
        fontFamily = InkstoneFonts.Numerals,
        fontWeight = FontWeight.Black,
        fontSize = 56.sp,
        fontFeatureSettings = "tnum",
        color = EInkPalette.Ink,
    ),
    displaySmall = TextStyle(
        fontFamily = InkstoneFonts.Numerals,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        fontFeatureSettings = "tnum",
        color = EInkPalette.Ink,
    ),
    headlineSmall = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = EInkPalette.Ink,
    ),
    titleLarge = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = EInkPalette.Ink,
    ),
    titleMedium = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        color = EInkPalette.Ink,
    ),
    titleSmall = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        color = EInkPalette.Ink,
    ),
    bodyLarge = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = EInkPalette.Ink,
    ),
    bodyMedium = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = EInkPalette.Ink,
    ),
    bodySmall = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = EInkPalette.InkMuted,
    ),
    labelLarge = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        color = EInkPalette.Ink,
    ),
    labelMedium = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        color = EInkPalette.Ink,
    ),
    labelSmall = TextStyle(
        fontFamily = InkstoneFonts.Ui,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        color = EInkPalette.Ink,
    ),
)

/**
 * E-ink-adapted Material 3 theme: full M3 color roles, shape scale, and typography
 * (clean sans-serif UI + tabular Bitter numerals) with crisp monochrome contrast,
 * optional high-luminance seat tints, and zero ripples/shadows to prevent ghosting.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EInkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EInkColorScheme,
        typography = EInkTypography,
        shapes = EInkShapes,
    ) {
        CompositionLocalProvider(
            LocalRippleConfiguration provides null,
            content = content,
        )
    }
}
