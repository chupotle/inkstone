package com.chupotle.inkstone.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.PlayerStyles
import com.chupotle.inkstone.ui.theme.SeatPattern

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerTile(
    player: PlayerState,
    rotation: SeatRotation,
    onAdjustLife: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = remember(player.id) { PlayerStyles.forSeat(player.id) }

    Box(
        modifier = modifier
            .background(EInkPalette.Paper)
            .border(width = 2.dp, color = EInkPalette.Ink),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .rotateLayout(rotation),
        ) {
            val minSide = minOf(maxWidth, maxHeight)
            val lifeString = player.lifeTotal.toString()
            val digitScale = if (lifeString.length >= 3) 0.80f else 1.0f
            val lifeFontSize = (minSide.value * 0.56f * digitScale).coerceIn(48f, 132f).sp
            val deltaFontSize = (minSide.value * 0.14f).coerceIn(16f, 26f).sp
            val symbolFontSize = (minSide.value * 0.22f).coerceIn(28f, 48f).sp
            val nameFontSize = (minSide.value * 0.082f).coerceIn(13f, 17f).sp

            // Stark 1-bit geometric identity bar along the bottom edge of each seat
            SeatPatternBar(
                pattern = style.pattern,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(14.dp),
            )

            // Two full-height tap halves: left = subtract (-1 tap / -5 long-press), right = add (+1 / +5)
            Row(modifier = Modifier.fillMaxSize()) {
                val minusInteraction = remember(player.id) { MutableInteractionSource() }
                val plusInteraction = remember(player.id) { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { contentDescription = "Decrease ${player.name} life" }
                        .combinedClickable(
                            interactionSource = minusInteraction,
                            indication = null,
                            onClick = { onAdjustLife(-1) },
                            onLongClick = { onAdjustLife(-5) },
                        ),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "−",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = symbolFontSize,
                            color = EInkPalette.Ink,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        modifier = Modifier.padding(start = 16.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { contentDescription = "Increase ${player.name} life" }
                        .combinedClickable(
                            interactionSource = plusInteraction,
                            indication = null,
                            onClick = { onAdjustLife(+1) },
                            onLongClick = { onAdjustLife(+5) },
                        ),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "+",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = symbolFontSize,
                            color = EInkPalette.Ink,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
            }

            // Centered large, bold tabletop-readable life total & stark player badge
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val headerBg = if (style.invertedHeader) EInkPalette.Ink else EInkPalette.Paper
                val headerFg = if (style.invertedHeader) EInkPalette.Paper else EInkPalette.Ink

                Box(
                    modifier = Modifier
                        .background(headerBg, shape = RoundedCornerShape(3.dp))
                        .border(2.dp, EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${style.emblem} ${player.name.uppercase()}",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = nameFontSize,
                            letterSpacing = 1.4.sp,
                            color = headerFg,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = lifeString,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = lifeFontSize,
                        lineHeight = lifeFontSize * 0.92f,
                        letterSpacing = (-2).sp,
                        fontFeatureSettings = "tnum",
                        color = EInkPalette.Ink,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                Spacer(modifier = Modifier.height(6.dp))

                // High-contrast inverted badge for pending delta; reserves steady height when idle
                val hasDelta = player.pendingDelta != 0
                val deltaText = when {
                    player.pendingDelta > 0 -> "+${player.pendingDelta}"
                    player.pendingDelta < 0 -> "${player.pendingDelta}"
                    else -> " "
                }
                Box(
                    modifier = Modifier
                        .then(
                            if (hasDelta) {
                                Modifier
                                    .background(EInkPalette.Ink, shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            } else {
                                Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = deltaText,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = deltaFontSize,
                            fontFeatureSettings = "tnum",
                            color = if (hasDelta) EInkPalette.Paper else EInkPalette.Ink,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatPatternBar(
    pattern: SeatPattern,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .background(EInkPalette.Paper)
            .clipToBounds(),
    ) {
        val w = size.width
        val h = size.height
        val topRule = 2.dp.toPx()

        // Crisp top border separating the pattern bar from the white tile body
        drawRect(
            color = EInkPalette.Ink,
            topLeft = Offset.Zero,
            size = Size(w, topRule),
        )

        val innerTop = topRule
        val innerH = (h - innerTop).coerceAtLeast(1f)

        when (pattern) {
            SeatPattern.SOLID -> {
                drawRect(
                    color = EInkPalette.Ink,
                    topLeft = Offset(0f, innerTop),
                    size = Size(w, innerH),
                )
            }

            SeatPattern.DIAGONAL_STRIPE -> {
                val step = 12.dp.toPx()
                val stroke = 4.dp.toPx()
                var x = -innerH
                while (x < w + innerH) {
                    drawLine(
                        color = EInkPalette.Ink,
                        start = Offset(x, h),
                        end = Offset(x + innerH, innerTop),
                        strokeWidth = stroke,
                    )
                    x += step
                }
            }

            SeatPattern.CHECKER -> {
                val cell = (innerH / 2f).coerceAtLeast(4.dp.toPx())
                var col = 0
                var x = 0f
                while (x < w) {
                    val y = innerTop + if (col % 2 == 0) 0f else cell
                    drawRect(
                        color = EInkPalette.Ink,
                        topLeft = Offset(x, y),
                        size = Size(cell, cell),
                    )
                    x += cell
                    col++
                }
            }

            SeatPattern.DOUBLE_RULE -> {
                val ruleH = 3.dp.toPx()
                drawRect(
                    color = EInkPalette.Ink,
                    topLeft = Offset(0f, innerTop + innerH * 0.25f),
                    size = Size(w, ruleH),
                )
                drawRect(
                    color = EInkPalette.Ink,
                    topLeft = Offset(0f, h - ruleH - 1.dp.toPx()),
                    size = Size(w, ruleH),
                )
            }

            SeatPattern.CROSSHATCH -> {
                val step = 12.dp.toPx()
                val stroke = 2.5.dp.toPx()
                var x = -innerH
                while (x < w + innerH) {
                    drawLine(
                        color = EInkPalette.Ink,
                        start = Offset(x, h),
                        end = Offset(x + innerH, innerTop),
                        strokeWidth = stroke,
                    )
                    drawLine(
                        color = EInkPalette.Ink,
                        start = Offset(x, innerTop),
                        end = Offset(x + innerH, h),
                        strokeWidth = stroke,
                    )
                    x += step
                }
            }

            SeatPattern.DOTS -> {
                val spacing = 14.dp.toPx()
                val radius = (innerH * 0.32f).coerceAtLeast(2.5.dp.toPx())
                val cy = innerTop + innerH / 2f
                var x = spacing / 2f
                while (x < w) {
                    drawCircle(
                        color = EInkPalette.Ink,
                        radius = radius,
                        center = Offset(x, cy),
                    )
                    x += spacing
                }
            }
        }
    }
}

/**
 * Rotates both layout measurement bounds and drawing for 90° / 270° seats so that
 * rotated player tiles measure cleanly against their effective width and height.
 */
private fun Modifier.rotateLayout(rotation: SeatRotation): Modifier = when (rotation) {
    SeatRotation.DEG_0 -> this
    SeatRotation.DEG_180 -> this.rotate(180f)
    SeatRotation.DEG_90, SeatRotation.DEG_270 -> this
        .layout { measurable, constraints ->
            val swapped = Constraints(
                minWidth = constraints.minHeight,
                maxWidth = constraints.maxHeight,
                minHeight = constraints.minWidth,
                maxHeight = constraints.maxWidth,
            )
            val placeable = measurable.measure(swapped)
            layout(placeable.height, placeable.width) {
                val xOffset = (placeable.height - placeable.width) / 2
                val yOffset = (placeable.width - placeable.height) / 2
                placeable.place(xOffset, yOffset)
            }
        }
        .rotate(rotation.degrees)
}
