package com.chupotle.inkstone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.ui.theme.InkstoneDimens
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import com.chupotle.inkstone.ui.theme.PlayerStyles

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerTile(
    player: PlayerState,
    rotation: SeatRotation,
    onAdjustLife: (Int) -> Unit,
    onOpenCommanderDamage: () -> Unit,
    modifier: Modifier = Modifier,
    isFirstPlayer: Boolean = false,
    colorModeEnabled: Boolean = false,
    topClearance: Dp = 0.dp,
    onDismissFirstPlayer: () -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val style = remember(player.id) { PlayerStyles.forSeat(player.id) }
    val tileBg = when {
        isFirstPlayer -> colorScheme.inverseSurface
        colorModeEnabled -> style.tintBackground
        else -> colorScheme.surface
    }
    val tileFg = if (isFirstPlayer) colorScheme.inverseOnSurface else colorScheme.onSurface
    val pillBg = tileFg
    val pillFg = if (isFirstPlayer) colorScheme.inverseSurface else colorScheme.surface
    val headerInteraction = remember(player.id) { MutableInteractionSource() }
    val cmdBadgesInteraction = remember(player.id) { MutableInteractionSource() }
    val firstPlayerInteraction = remember(player.id) { MutableInteractionSource() }

    val nonZeroCmdDamage = remember(player.commanderDamageReceived) {
        player.commanderDamageReceived.entries
            .filter { it.value > 0 }
            .sortedWith(compareBy({ it.key.attackerId }, { it.key.isPartner }))
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = tileBg,
        contentColor = tileFg,
        border = BorderStroke(InkstoneDimens.CardBorderWidth, colorScheme.outline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .rotateLayout(rotation),
        ) {
            val hasCmdDamage = nonZeroCmdDamage.isNotEmpty()
            val minSide = minOf(maxWidth, maxHeight)
            val cmdBadgeIconSize = (minSide.value * 0.105f).coerceIn(16f, 26f).dp
            val cmdBadgeTagFontSize = (minSide.value * 0.068f).coerceIn(11f, 16f).sp
            val cmdBadgeFontSize = (minSide.value * 0.10f).coerceIn(15f, 24f).sp

            // Budget vertical space for the center column so the life total and pending delta pill
            // never clip or overlap the center hub or bottom commander damage row on small tiles.
            val reservedBottomDp = if (hasCmdDamage) (cmdBadgeFontSize.value + 28f) else 0f
            val availableCenterHeight = (maxHeight.value - topClearance.value - reservedBottomDp).coerceAtLeast(96f)
            val centerMinSide = minOf(maxWidth.value, availableCenterHeight)
            val isTightCenter = availableCenterHeight < 165f
            val isNarrowTile = maxWidth < 250.dp

            val lifeString = player.lifeTotal.toString()
            val digitScale = if (lifeString.length >= 3) 0.80f else 1.0f
            val lifeScaleFactor = if (isTightCenter) 0.50f else 0.56f
            val lifeFontSize = (centerMinSide * lifeScaleFactor * digitScale).coerceIn(36f, 132f).sp
            val deltaFontSize = (centerMinSide * 0.14f).coerceIn(13f, 26f).sp
            val statusLabelFontSize = (centerMinSide * 0.068f).coerceIn(11f, 15f).sp
            val symbolFontSize = (minSide.value * 0.21f).coerceIn(24f, 44f).sp
            val nameFontSize = (centerMinSide * 0.082f).coerceIn(12f, 17f).sp
            val headerIconSize = (nameFontSize.value * 0.90f).coerceIn(11f, 15f).dp
            val headerTopPad = if (isTightCenter) 4.dp else 12.dp
            val headerBottomPad = if (isTightCenter) 4.dp else 8.dp
            val plateTopPad = if (isTightCenter) 2.dp else 0.dp
            val plateBottomPad = if (isTightCenter) 6.dp else 12.dp
            val plateHorizontalPad = when {
                isNarrowTile -> 10.dp
                maxWidth < 300.dp -> 14.dp
                else -> 20.dp
            }
            val statusTopSpacer = if (isTightCenter) 4.dp else 6.dp

            // Crisp 1-bit full-card diagonal hatching when player is at lethal (0 life or 21+ cmd)
            if (player.isLethal) {
                LethalHatchPattern(color = tileFg, modifier = Modifier.fillMaxSize())
            }

            // Concentric rounded inner frame (16dp outer - 4dp inset = 12dp) on the First Player card
            if (isFirstPlayer) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .border(
                            width = InkstoneDimens.EmphasizedBorderWidth,
                            color = tileFg,
                            shape = MaterialTheme.shapes.small,
                        ),
                )
            }

            // Two full-height tap halves: left = subtract (-1 tap / -5 long-press), right = add (+1 / +5)
            // Always kept interactive (even when lethal) for Platinum Angel / Lich's Mastery / undo.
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
                )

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
                )
            }

            // Non-overlapping vertical stack: center life/status region sits strictly below any
            // edge-adjacent center hub and strictly above the bottom commander damage row.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topClearance),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Center region: M3 framed life/status plate (when lethal) + aligned - / + indicators
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    val plateShape = MaterialTheme.shapes.large
                    val plateModifier = Modifier
                        .align(Alignment.Center)
                        .then(
                            if (player.isLethal && isNarrowTile) {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (player.isLethal) {
                                Modifier
                                    .background(tileBg, shape = plateShape)
                                    .border(
                                        width = InkstoneDimens.CardBorderWidth,
                                        color = tileFg,
                                        shape = plateShape,
                                    )
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            start = plateHorizontalPad,
                            end = plateHorizontalPad,
                            top = plateTopPad,
                            bottom = plateBottomPad,
                        )

                    Column(
                        modifier = plateModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        // M3 pill assist chip for player seat + crossed-swords cue to open Commander Damage.
                        val chipBg = if (isFirstPlayer) colorScheme.surface else colorScheme.surfaceContainerLow
                        val chipFg = colorScheme.onSurface

                        // Generous vertical touch target around the pill chip without widening
                        // horizontally into the left (-) / right (+) life tap zones.
                        Box(
                            modifier = Modifier
                                .semantics { contentDescription = "Commander damage for ${player.name}" }
                                .clickable(
                                    interactionSource = headerInteraction,
                                    indication = null,
                                    onClick = onOpenCommanderDamage,
                                )
                                .padding(top = headerTopPad, bottom = headerBottomPad),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = chipBg,
                                contentColor = chipFg,
                                border = BorderStroke(1.25.dp, tileFg),
                                shadowElevation = 0.dp,
                                tonalElevation = 0.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = player.name,
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Ui,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = nameFontSize,
                                            letterSpacing = 0.2.sp,
                                            color = chipFg,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    CommanderDamageMark(
                                        color = chipFg,
                                        modifier = Modifier.size(headerIconSize),
                                    )
                                }
                            }
                        }

                        Text(
                            text = lifeString,
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Numerals,
                                fontWeight = FontWeight.Black,
                                fontSize = lifeFontSize,
                                lineHeight = lifeFontSize * 0.92f,
                                letterSpacing = (-2).sp,
                                fontFeatureSettings = "tnum",
                                color = tileFg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )

                        Spacer(modifier = Modifier.height(statusTopSpacer))

                        // M3 pill status slot below life total: pending delta > First Player > Lethal
                        val hasDelta = player.pendingDelta != 0
                        when {
                            hasDelta -> {
                                val deltaText = if (player.pendingDelta > 0) "+${player.pendingDelta}" else "${player.pendingDelta}"
                                Surface(
                                    shape = CircleShape,
                                    color = pillBg,
                                    contentColor = pillFg,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = deltaText,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Numerals,
                                            fontWeight = FontWeight.Black,
                                            fontSize = deltaFontSize,
                                            fontFeatureSettings = "tnum",
                                            color = pillFg,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            isFirstPlayer -> {
                                Surface(
                                    modifier = Modifier.clickable(
                                        interactionSource = firstPlayerInteraction,
                                        indication = null,
                                        onClick = onDismissFirstPlayer,
                                    ),
                                    shape = CircleShape,
                                    color = pillBg,
                                    contentColor = pillFg,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = "Goes first",
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Ui,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = statusLabelFontSize,
                                            letterSpacing = 0.3.sp,
                                            color = pillFg,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            player.isLethal -> {
                                val lethalLabel = when {
                                    player.isLethalLife && player.hasLethalCommanderDamage -> "Lethal · Life & Cmd"
                                    player.hasLethalCommanderDamage -> "Lethal · 21+ Cmd"
                                    else -> "Lethal · 0 Life"
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = pillBg,
                                    contentColor = pillFg,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = lethalLabel,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Ui,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = statusLabelFontSize,
                                            letterSpacing = 0.2.sp,
                                            color = pillFg,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            else -> {
                                // Reserve steady vertical height so the life numeral never jumps
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = " ",
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Numerals,
                                            fontWeight = FontWeight.Black,
                                            fontSize = deltaFontSize,
                                            color = tileFg,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // Visual - / + indicators aligned to the life region; framed in M3 circular chips
                    // over the hatch on wide tiles, or seated inside the unified plate on narrow tiles.
                    val showSymbolChips = player.isLethal && !isNarrowTile
                    val symbolChipModifier = if (showSymbolChips) {
                        Modifier
                            .background(tileBg, shape = CircleShape)
                            .border(width = InkstoneDimens.CardBorderWidth, color = tileFg, shape = CircleShape)
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                            .then(symbolChipModifier)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "−",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.Bold,
                                fontSize = symbolFontSize,
                                color = tileFg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .then(symbolChipModifier)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "+",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.Bold,
                                fontSize = symbolFontSize,
                                color = tileFg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }

                // M3 split-pill commander damage badges (only shown when non-zero):
                // Leading crossed-swords mark + pill chips (e.g. (P2 | 7))
                if (hasCmdDamage) {
                    val trayShape = MaterialTheme.shapes.small
                    val trayVerticalPad = if (isTightCenter) 3.dp else 5.dp
                    Row(
                        modifier = Modifier
                            .padding(top = 2.dp, bottom = 6.dp, start = 12.dp, end = 12.dp)
                            .then(
                                if (player.isLethal) {
                                    Modifier
                                        .background(tileBg, shape = trayShape)
                                        .border(
                                            width = InkstoneDimens.CardBorderWidth,
                                            color = tileFg,
                                            shape = trayShape,
                                        )
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(
                                interactionSource = cmdBadgesInteraction,
                                indication = null,
                                onClick = onOpenCommanderDamage,
                            )
                            .padding(horizontal = 10.dp, vertical = trayVerticalPad),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        CommanderDamageMark(
                            color = tileFg,
                            modifier = Modifier.size(cmdBadgeIconSize),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            nonZeroCmdDamage.forEach { (source, damage) ->
                                val isLethal = damage >= PlayerState.LETHAL_COMMANDER_DAMAGE
                                val seatTag = buildString {
                                    append("P")
                                    append(source.attackerId + 1)
                                    if (source.isPartner) append("B")
                                }
                                val damageLabel = if (isLethal) "$damage!" else damage.toString()
                                val invertChip = isLethal xor isFirstPlayer
                                val tagBg = if (invertChip) colorScheme.surface else colorScheme.inverseSurface
                                val tagFg = if (invertChip) colorScheme.onSurface else colorScheme.inverseOnSurface
                                val numBg = if (invertChip) colorScheme.inverseSurface else colorScheme.surface
                                val numFg = if (invertChip) colorScheme.inverseOnSurface else colorScheme.onSurface
                                val chipShape = CircleShape

                                Row(
                                    modifier = Modifier
                                        .height(IntrinsicSize.Min)
                                        .clip(chipShape)
                                        .border(InkstoneDimens.CardBorderWidth, tileFg, shape = chipShape),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .background(tagBg)
                                            .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = seatTag,
                                            style = TextStyle(
                                                fontFamily = InkstoneFonts.Ui,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = cmdBadgeTagFontSize,
                                                letterSpacing = 0.3.sp,
                                                color = tagFg,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                            ),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .background(numBg)
                                            .padding(start = 7.dp, end = 9.dp, top = 4.dp, bottom = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = damageLabel,
                                            style = TextStyle(
                                                fontFamily = InkstoneFonts.Numerals,
                                                fontWeight = FontWeight.Black,
                                                fontSize = cmdBadgeFontSize,
                                                fontFeatureSettings = "tnum",
                                                color = numFg,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Crisp 1-bit crossed-swords silhouette indicating commander damage.
 */
@Composable
internal fun CommanderDamageMark(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f

        val swordBlade = Path().apply {
            moveTo(cx, cy - s * 0.58f)
            lineTo(cx + s * 0.095f, cy - s * 0.42f)
            lineTo(cx + s * 0.085f, cy + s * 0.19f)
            lineTo(cx - s * 0.085f, cy + s * 0.19f)
            lineTo(cx - s * 0.095f, cy - s * 0.42f)
            close()
        }

        for (angle in listOf(-45f, 45f)) {
            withTransform({ rotate(degrees = angle, pivot = Offset(cx, cy)) }) {
                drawPath(swordBlade, color = color)
                // Crossguard
                drawRect(
                    color = color,
                    topLeft = Offset(cx - s * 0.24f, cy + s * 0.18f),
                    size = Size(s * 0.48f, s * 0.095f),
                )
                // Grip
                drawRect(
                    color = color,
                    topLeft = Offset(cx - s * 0.06f, cy + s * 0.27f),
                    size = Size(s * 0.12f, s * 0.20f),
                )
                // Pommel
                drawCircle(
                    color = color,
                    radius = s * 0.085f,
                    center = Offset(cx, cy + s * 0.49f),
                )
            }
        }
    }
}

/**
 * Crisp 1-bit 45° diagonal hatching across the full card to mark an eliminated seat.
 * Uses 3dp strokes on a 15dp axis step (~10.6dp perpendicular pitch, ~28% ink coverage)
 * so dead seats stand out across the table without reading as solid black like First Player.
 */
@Composable
private fun LethalHatchPattern(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clipToBounds()) {
        val w = size.width
        val h = size.height
        val stroke = 3.dp.toPx()
        val step = 15.dp.toPx()
        val maxD = w + h

        // Draw lines along x + y = d extending past the bounds so clipToBounds()
        // yields flush, gap-free edges along every side of the card.
        var d = step / 2f
        while (d < maxD) {
            val sx = (d - h).coerceAtLeast(0f)
            val sy = d - sx
            val ex = d.coerceAtMost(w)
            val ey = d - ex
            drawLine(
                color = color,
                start = Offset(sx - stroke, sy + stroke),
                end = Offset(ex + stroke, ey - stroke),
                strokeWidth = stroke,
            )
            d += step
        }
    }
}

/**
 * Rotates both layout measurement bounds and drawing for 90° / 270° seats so that
 * rotated player cards measure cleanly against their effective width and height.
 */
internal fun Modifier.rotateLayout(rotation: SeatRotation): Modifier = when (rotation) {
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
