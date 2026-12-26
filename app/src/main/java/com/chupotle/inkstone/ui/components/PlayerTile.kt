package com.chupotle.inkstone.ui.components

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import com.chupotle.inkstone.ui.theme.PlayerStyles
import com.chupotle.inkstone.ui.theme.SeatEmblem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    onDismissFirstPlayer: () -> Unit = {},
) {
    val style = remember(player.id) { PlayerStyles.forSeat(player.id) }
    val tileBg = when {
        isFirstPlayer -> EInkPalette.Ink
        colorModeEnabled -> style.tintBackground
        else -> EInkPalette.Paper
    }
    val tileFg = if (isFirstPlayer) EInkPalette.Paper else EInkPalette.Ink
    val pillBg = tileFg
    val pillFg = if (isFirstPlayer) EInkPalette.Ink else EInkPalette.Paper
    val headerInteraction = remember(player.id) { MutableInteractionSource() }
    val cmdBadgesInteraction = remember(player.id) { MutableInteractionSource() }
    val firstPlayerInteraction = remember(player.id) { MutableInteractionSource() }

    val nonZeroCmdDamage = remember(player.commanderDamageReceived) {
        player.commanderDamageReceived.entries
            .filter { it.value > 0 }
            .sortedWith(compareBy({ it.key.attackerId }, { it.key.isPartner }))
    }

    Box(
        modifier = modifier
            .background(tileBg)
            .border(width = 2.dp, color = EInkPalette.Ink),
        contentAlignment = Alignment.Center,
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
            // never clip or overlap the bottom commander damage row on small tiles.
            val reservedBottomDp = if (hasCmdDamage) (cmdBadgeFontSize.value + 24f) else 0f
            val availableCenterHeight = (maxHeight.value - reservedBottomDp).coerceAtLeast(96f)
            val centerMinSide = minOf(maxWidth.value, availableCenterHeight)
            val isTightCenter = availableCenterHeight < 165f

            val lifeString = player.lifeTotal.toString()
            val digitScale = if (lifeString.length >= 3) 0.80f else 1.0f
            val lifeScaleFactor = if (isTightCenter) 0.50f else 0.56f
            val lifeFontSize = (centerMinSide * lifeScaleFactor * digitScale).coerceIn(36f, 132f).sp
            val deltaFontSize = (centerMinSide * 0.14f).coerceIn(13f, 26f).sp
            val symbolFontSize = (minSide.value * 0.22f).coerceIn(26f, 48f).sp
            val nameFontSize = (centerMinSide * 0.082f).coerceIn(11f, 17f).sp
            val headerTopPad = if (isTightCenter) 4.dp else 16.dp
            val headerBottomPad = if (isTightCenter) 4.dp else 8.dp
            val statusTopSpacer = if (isTightCenter) 3.dp else 6.dp

            // Crisp 1-bit diagonal warning corner slashes when player is at lethal (0 life or 21+ cmd)
            if (player.isLethal) {
                LethalCornerMarks(color = tileFg, modifier = Modifier.fillMaxSize())
            }

            // Crisp white inner frame on the inverted First Player tile
            if (isFirstPlayer) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                        .border(width = 2.5.dp, color = tileFg),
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
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "−",
                        style = TextStyle(
                            fontFamily = InkstoneFonts.Display,
                            fontWeight = FontWeight.Black,
                            fontSize = symbolFontSize,
                            color = tileFg,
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
                            fontFamily = InkstoneFonts.Display,
                            fontWeight = FontWeight.Black,
                            fontSize = symbolFontSize,
                            color = tileFg,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
            }

            // Non-overlapping vertical stack: center life/status region sits strictly above
            // the bottom commander damage row so pending deltas never overlap badges.
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Centered large, bold tabletop-readable life total & tappable Cinzel player badge
                Column(
                    modifier = Modifier
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val headerBg = when {
                        isFirstPlayer -> EInkPalette.Paper
                        style.invertedHeader -> EInkPalette.Ink
                        else -> EInkPalette.Paper
                    }
                    val headerFg = when {
                        isFirstPlayer -> EInkPalette.Ink
                        style.invertedHeader -> EInkPalette.Paper
                        else -> EInkPalette.Ink
                    }

                    // Generous vertical touch target around the header badge without widening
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
                        Row(
                            modifier = Modifier
                                .background(headerBg, shape = RoundedCornerShape(3.dp))
                                .border(2.dp, tileFg, shape = RoundedCornerShape(3.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SeatEmblemMark(
                                emblem = style.emblem,
                                color = headerFg,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = player.name.uppercase(),
                                style = TextStyle(
                                    fontFamily = InkstoneFonts.Heading,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = nameFontSize,
                                    letterSpacing = 1.4.sp,
                                    color = headerFg,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                ),
                            )
                        }
                    }

                    Text(
                        text = lifeString,
                        style = TextStyle(
                            fontFamily = InkstoneFonts.Display,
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

                    // Status slot below life total: pending delta takes priority, then First Player, then Lethal flag
                    val hasDelta = player.pendingDelta != 0
                    when {
                        hasDelta -> {
                            val deltaText = if (player.pendingDelta > 0) "+${player.pendingDelta}" else "${player.pendingDelta}"
                            Box(
                                modifier = Modifier
                                    .background(pillBg, shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = deltaText,
                                    style = TextStyle(
                                        fontFamily = InkstoneFonts.Display,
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
                            Box(
                                modifier = Modifier
                                    .background(pillBg, shape = RoundedCornerShape(4.dp))
                                    .clickable(
                                        interactionSource = firstPlayerInteraction,
                                        indication = null,
                                        onClick = onDismissFirstPlayer,
                                    )
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "GOES FIRST",
                                    style = TextStyle(
                                        fontFamily = InkstoneFonts.Heading,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        letterSpacing = 1.2.sp,
                                        color = pillFg,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                )
                            }
                        }

                        player.isLethal -> {
                            val lethalLabel = when {
                                player.isLethalLife && player.hasLethalCommanderDamage -> "LETHAL · LIFE & CMD"
                                player.hasLethalCommanderDamage -> "LETHAL · 21+ CMD"
                                else -> "LETHAL · 0 LIFE"
                            }
                            Box(
                                modifier = Modifier
                                    .background(pillBg, shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = lethalLabel,
                                    style = TextStyle(
                                        fontFamily = InkstoneFonts.Heading,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        letterSpacing = 1.sp,
                                        color = pillFg,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                )
                            }
                        }

                        else -> {
                            // Reserve steady vertical height so the life numeral never jumps
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = " ",
                                    style = TextStyle(
                                        fontFamily = InkstoneFonts.Display,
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

                // Stark monochrome commander damage badges (only shown when non-zero):
                // Leading crossed-swords icon + split-pill seat number & damage chips (e.g. [P2|7])
                if (hasCmdDamage) {
                    Row(
                        modifier = Modifier
                            .padding(top = 2.dp, bottom = 8.dp, start = 12.dp, end = 12.dp)
                            .clickable(
                                interactionSource = cmdBadgesInteraction,
                                indication = null,
                                onClick = onOpenCommanderDamage,
                            ),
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
                                val tagBg = if (invertChip) EInkPalette.Paper else EInkPalette.Ink
                                val tagFg = if (invertChip) EInkPalette.Ink else EInkPalette.Paper
                                val numBg = if (invertChip) EInkPalette.Ink else EInkPalette.Paper
                                val numFg = if (invertChip) EInkPalette.Paper else EInkPalette.Ink
                                val chipShape = RoundedCornerShape(4.dp)

                                Row(
                                    modifier = Modifier
                                        .height(IntrinsicSize.Min)
                                        .clip(chipShape)
                                        .border(2.dp, tileFg, shape = chipShape),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .background(tagBg)
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = seatTag,
                                            style = TextStyle(
                                                fontFamily = InkstoneFonts.Heading,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = cmdBadgeTagFontSize,
                                                letterSpacing = 0.5.sp,
                                                color = tagFg,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                            ),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .background(numBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = damageLabel,
                                            style = TextStyle(
                                                fontFamily = InkstoneFonts.Display,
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

@Composable
internal fun SeatEmblemMark(
    emblem: SeatEmblem,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) / 2f

        when (emblem) {
            // Plains — 8-ray sunburst
            SeatEmblem.PLAINS -> {
                drawCircle(color = color, radius = r * 0.44f, center = Offset(cx, cy))
                val rayInner = r * 0.56f
                val rayOuter = r * 0.98f
                val halfAngle = (13.0 * PI / 180.0)
                val rays = Path()
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val tipX = cx + (rayOuter * cos(angle)).toFloat()
                    val tipY = cy + (rayOuter * sin(angle)).toFloat()
                    val leftX = cx + (rayInner * cos(angle - halfAngle)).toFloat()
                    val leftY = cy + (rayInner * sin(angle - halfAngle)).toFloat()
                    val rightX = cx + (rayInner * cos(angle + halfAngle)).toFloat()
                    val rightY = cy + (rayInner * sin(angle + halfAngle)).toFloat()
                    rays.moveTo(leftX, leftY)
                    rays.lineTo(tipX, tipY)
                    rays.lineTo(rightX, rightY)
                    rays.close()
                }
                drawPath(rays, color = color)
            }

            // Island — water droplet with subtle inner highlight cutout
            SeatEmblem.ISLAND -> {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    moveTo(w * 0.50f, h * 0.04f)
                    cubicTo(w * 0.50f, h * 0.04f, w * 0.86f, h * 0.44f, w * 0.86f, h * 0.66f)
                    cubicTo(w * 0.86f, h * 0.86f, w * 0.70f, h * 0.96f, w * 0.50f, h * 0.96f)
                    cubicTo(w * 0.30f, h * 0.96f, w * 0.14f, h * 0.86f, w * 0.14f, h * 0.66f)
                    cubicTo(w * 0.14f, h * 0.44f, w * 0.50f, h * 0.04f, w * 0.50f, h * 0.04f)
                    close()

                    // Small specular highlight crescent along lower-left curve
                    moveTo(w * 0.34f, h * 0.58f)
                    cubicTo(w * 0.27f, h * 0.66f, w * 0.29f, h * 0.78f, w * 0.41f, h * 0.84f)
                    cubicTo(w * 0.35f, h * 0.76f, w * 0.34f, h * 0.67f, w * 0.37f, h * 0.60f)
                    close()
                }
                drawPath(path, color = color)
            }

            // Mountain — stylized curling flame with inner core cutout
            SeatEmblem.MOUNTAIN -> {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    moveTo(w * 0.56f, h * 0.04f)
                    cubicTo(w * 0.54f, h * 0.24f, w * 0.86f, h * 0.36f, w * 0.86f, h * 0.64f)
                    cubicTo(w * 0.86f, h * 0.84f, w * 0.70f, h * 0.96f, w * 0.50f, h * 0.96f)
                    cubicTo(w * 0.28f, h * 0.96f, w * 0.14f, h * 0.82f, w * 0.14f, h * 0.62f)
                    cubicTo(w * 0.14f, h * 0.46f, w * 0.22f, h * 0.36f, w * 0.28f, h * 0.28f)
                    cubicTo(w * 0.28f, h * 0.40f, w * 0.34f, h * 0.45f, w * 0.38f, h * 0.42f)
                    cubicTo(w * 0.36f, h * 0.26f, w * 0.46f, h * 0.12f, w * 0.56f, h * 0.04f)
                    close()

                    // Inner flame tongue cutout
                    moveTo(w * 0.51f, h * 0.56f)
                    cubicTo(w * 0.58f, h * 0.64f, w * 0.64f, h * 0.72f, w * 0.60f, h * 0.80f)
                    cubicTo(w * 0.57f, h * 0.86f, w * 0.44f, h * 0.86f, w * 0.41f, h * 0.79f)
                    cubicTo(w * 0.38f, h * 0.72f, w * 0.45f, h * 0.64f, w * 0.51f, h * 0.56f)
                    close()
                }
                drawPath(path, color = color)
            }

            // Forest — deciduous tree canopy + flared trunk
            SeatEmblem.FOREST -> {
                drawCircle(color = color, radius = r * 0.46f, center = Offset(w * 0.50f, h * 0.29f))
                drawCircle(color = color, radius = r * 0.40f, center = Offset(w * 0.28f, h * 0.48f))
                drawCircle(color = color, radius = r * 0.40f, center = Offset(w * 0.72f, h * 0.48f))
                drawCircle(color = color, radius = r * 0.36f, center = Offset(w * 0.50f, h * 0.50f))
                val trunk = Path().apply {
                    moveTo(w * 0.42f, h * 0.62f)
                    lineTo(w * 0.58f, h * 0.62f)
                    lineTo(w * 0.64f, h * 0.96f)
                    lineTo(w * 0.36f, h * 0.96f)
                    close()
                }
                drawPath(trunk, color = color)
            }

            // Swamp — crisp 1-bit skull with punched eye & nose sockets
            SeatEmblem.SWAMP -> {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    // Single continuous outer cranium + cheekbones + toothed jaw contour
                    moveTo(w * 0.50f, h * 0.06f)
                    cubicTo(w * 0.78f, h * 0.06f, w * 0.88f, h * 0.24f, w * 0.88f, h * 0.46f)
                    cubicTo(w * 0.88f, h * 0.60f, w * 0.80f, h * 0.69f, w * 0.70f, h * 0.73f)
                    lineTo(w * 0.70f, h * 0.93f)
                    lineTo(w * 0.60f, h * 0.93f)
                    lineTo(w * 0.60f, h * 0.82f)
                    lineTo(w * 0.54f, h * 0.82f)
                    lineTo(w * 0.54f, h * 0.93f)
                    lineTo(w * 0.46f, h * 0.93f)
                    lineTo(w * 0.46f, h * 0.82f)
                    lineTo(w * 0.40f, h * 0.82f)
                    lineTo(w * 0.40f, h * 0.93f)
                    lineTo(w * 0.30f, h * 0.93f)
                    lineTo(w * 0.30f, h * 0.73f)
                    cubicTo(w * 0.20f, h * 0.69f, w * 0.12f, h * 0.60f, w * 0.12f, h * 0.46f)
                    cubicTo(w * 0.12f, h * 0.24f, w * 0.22f, h * 0.06f, w * 0.50f, h * 0.06f)
                    close()

                    // Eye sockets (cutouts)
                    addOval(Rect(w * 0.23f, h * 0.34f, w * 0.44f, h * 0.56f))
                    addOval(Rect(w * 0.56f, h * 0.34f, w * 0.77f, h * 0.56f))

                    // Nose cavity (cutout)
                    moveTo(w * 0.50f, h * 0.56f)
                    lineTo(w * 0.56f, h * 0.70f)
                    lineTo(w * 0.44f, h * 0.70f)
                    close()
                }
                drawPath(path, color = color)
            }

            // Colorless / Artifact — four-point concave diamond with hollow center
            SeatEmblem.COLORLESS -> {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    moveTo(cx, h * 0.03f)
                    quadraticTo(w * 0.62f, h * 0.38f, w * 0.97f, cy)
                    quadraticTo(w * 0.62f, h * 0.62f, cx, h * 0.97f)
                    quadraticTo(w * 0.38f, h * 0.62f, w * 0.03f, cy)
                    quadraticTo(w * 0.38f, h * 0.38f, cx, h * 0.03f)
                    close()

                    // Inner hollow diamond
                    moveTo(cx, h * 0.30f)
                    lineTo(w * 0.70f, cy)
                    lineTo(cx, h * 0.70f)
                    lineTo(w * 0.30f, cy)
                    close()
                }
                drawPath(path, color = color)
            }
        }
    }
}

@Composable
private fun LethalCornerMarks(
    color: Color = EInkPalette.Ink,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clipToBounds()) {
        val w = size.width
        val corner = 26.dp.toPx()
        val stroke = 3.dp.toPx()
        val step = 8.dp.toPx()

        // Top-left & top-right 1-bit diagonal warning corner slashes
        var d = step
        while (d <= corner) {
            drawLine(
                color = color,
                start = Offset(0f, d),
                end = Offset(d, 0f),
                strokeWidth = stroke,
            )
            drawLine(
                color = color,
                start = Offset(w - d, 0f),
                end = Offset(w, d),
                strokeWidth = stroke,
            )
            d += step
        }
    }
}

/**
 * Rotates both layout measurement bounds and drawing for 90° / 270° seats so that
 * rotated player tiles measure cleanly against their effective width and height.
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
