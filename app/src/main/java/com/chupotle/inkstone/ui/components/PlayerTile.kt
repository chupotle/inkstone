package com.chupotle.inkstone.ui.components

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
import androidx.compose.ui.draw.rotate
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
import com.chupotle.inkstone.ui.theme.PlayerTints

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerTile(
    player: PlayerState,
    rotation: SeatRotation,
    onAdjustLife: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = remember(player.id) { PlayerTints.forSeat(player.id) }

    Box(
        modifier = modifier
            .background(tint.background)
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
            val nameFontSize = (minSide.value * 0.085f).coerceIn(13f, 18f).sp

            // Subtle tinted bottom accent strip with crisp black hairline for clear seat identity
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(tint.accent)
                    .border(width = 1.5.dp, color = EInkPalette.Ink),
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

            // Centered large, bold tabletop-readable life total & player header
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "${tint.emblem} ${player.name.uppercase()}",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = nameFontSize,
                        letterSpacing = 1.4.sp,
                        color = EInkPalette.Ink,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                Spacer(modifier = Modifier.height(4.dp))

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
