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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.ui.theme.EInkPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerTile(
    player: PlayerState,
    rotation: SeatRotation,
    onAdjustLife: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(EInkPalette.Paper)
            .border(width = 1.5.dp, color = EInkPalette.Ink),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .rotateLayout(rotation),
        ) {
            val minSide = minOf(maxWidth, maxHeight)
            val lifeFontSize = (minSide.value * 0.42f).coerceIn(36f, 92f).sp
            val deltaFontSize = (minSide.value * 0.13f).coerceIn(14f, 24f).sp
            val symbolFontSize = (minSide.value * 0.16f).coerceIn(20f, 36f).sp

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
                        fontSize = symbolFontSize,
                        fontWeight = FontWeight.Bold,
                        color = EInkPalette.Ink,
                        modifier = Modifier.padding(start = 18.dp),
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
                        fontSize = symbolFontSize,
                        fontWeight = FontWeight.Bold,
                        color = EInkPalette.Ink,
                        modifier = Modifier.padding(end = 18.dp),
                    )
                }
            }

            // Centered life readout & player label
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = player.name.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = EInkPalette.Ink,
                )

                Text(
                    text = player.lifeTotal.toString(),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = lifeFontSize,
                        fontFeatureSettings = "tnum",
                        color = EInkPalette.Ink,
                    ),
                )

                // Reserve vertical space so the life total never jumps when pendingDelta appears/clears
                val deltaText = when {
                    player.pendingDelta > 0 -> "+${player.pendingDelta}"
                    player.pendingDelta < 0 -> "${player.pendingDelta}"
                    else -> " "
                }
                Text(
                    text = deltaText,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = deltaFontSize,
                        fontFeatureSettings = "tnum",
                        color = EInkPalette.Ink,
                    ),
                )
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
