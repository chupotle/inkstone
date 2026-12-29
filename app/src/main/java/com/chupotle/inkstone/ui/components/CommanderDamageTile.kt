package com.chupotle.inkstone.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.CommanderSource
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import com.chupotle.inkstone.ui.theme.PlayerStyles

/**
 * Inverted black control tile for the player currently receiving commander damage.
 */
@Composable
fun CommanderDamageTargetTile(
    target: PlayerState,
    rotation: SeatRotation,
    linkToLife: Boolean,
    onToggleLinkToLife: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    topClearance: Dp = 0.dp,
) {
    val linkInteraction = remember { MutableInteractionSource() }
    val doneInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .background(EInkPalette.Ink)
            .border(width = 2.dp, color = EInkPalette.Ink),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .rotateLayout(rotation)
                .padding(
                    top = maxOf(14.dp, topClearance),
                    start = 14.dp,
                    end = 14.dp,
                    bottom = 14.dp,
                ),
        ) {
            val minSide = minOf(maxWidth, maxHeight)
            val lifeFontSize = (minSide.value * 0.26f).coerceIn(26f, 60f).sp
            val titleFontSize = (minSide.value * 0.085f).coerceIn(12f, 16f).sp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "CMD DMG → ${target.name.uppercase()}",
                    style = TextStyle(
                        fontFamily = InkstoneFonts.Heading,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = titleFontSize,
                        letterSpacing = 1.2.sp,
                        color = EInkPalette.Paper,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "LIFE ${target.lifeTotal}",
                    style = TextStyle(
                        fontFamily = InkstoneFonts.Display,
                        fontWeight = FontWeight.Black,
                        fontSize = lifeFontSize,
                        fontFeatureSettings = "tnum",
                        color = EInkPalette.Paper,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                if (target.isLethal) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val lethalLabel = when {
                        target.isLethalLife && target.hasLethalCommanderDamage -> "LETHAL · LIFE & CMD"
                        target.hasLethalCommanderDamage -> "LETHAL · 21+ CMD"
                        else -> "LETHAL · 0 LIFE"
                    }
                    Box(
                        modifier = Modifier
                            .background(EInkPalette.Paper, shape = RoundedCornerShape(3.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = lethalLabel,
                            maxLines = 1,
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Heading,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                                color = EInkPalette.Ink,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Link-to-life toggle
                    Box(
                        modifier = Modifier
                            .background(EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                            .border(2.dp, EInkPalette.Paper, shape = RoundedCornerShape(3.dp))
                            .clickable(
                                interactionSource = linkInteraction,
                                indication = null,
                                onClick = onToggleLinkToLife,
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (linkToLife) "LINK LIFE: ON" else "LINK LIFE: OFF",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Heading,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = EInkPalette.Paper,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }

                    // Primary Done button
                    Box(
                        modifier = Modifier
                            .background(EInkPalette.Paper, shape = RoundedCornerShape(3.dp))
                            .border(2.dp, EInkPalette.Paper, shape = RoundedCornerShape(3.dp))
                            .clickable(
                                interactionSource = doneInteraction,
                                indication = null,
                                onClick = onDone,
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "DONE",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Heading,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                letterSpacing = 1.2.sp,
                                color = EInkPalette.Ink,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Opponent tile shown during Table-Wide Commander Damage mode.
 * Displays commander damage dealt by [attacker] to [target] with large left (-) / right (+) tap zones.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CommanderDamageAttackerTile(
    attacker: PlayerState,
    target: PlayerState,
    rotation: SeatRotation,
    onAdjustDamage: (isPartner: Boolean, delta: Int) -> Unit,
    onTogglePartner: () -> Unit,
    modifier: Modifier = Modifier,
    colorModeEnabled: Boolean = false,
    pendingCommanderDeltas: Map<CommanderSource, Int> = emptyMap(),
    topClearance: Dp = 0.dp,
) {
    val style = remember(attacker.id) { PlayerStyles.forSeat(attacker.id) }
    val tileBg = if (colorModeEnabled) style.tintBackground else EInkPalette.Paper
    val partnerInteraction = remember(attacker.id) { MutableInteractionSource() }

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
            val availableHeight = (maxHeight.value - topClearance.value).coerceAtLeast(96f)
            val minSide = minOf(maxWidth.value, availableHeight).dp
            val nameFontSize = (minSide.value * 0.078f).coerceIn(12f, 16f).sp

            // Double inner frame clearly distinguishes Commander Damage mode from normal life totals
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .border(width = 1.5.dp, color = EInkPalette.Ink),
            ) {
                if (!attacker.hasPartnerCommander) {
                    val dmg = target.commanderDamageFrom(attacker.id, isPartner = false)
                    val pendingDelta = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = false)] ?: 0
                    val isLethal = dmg >= PlayerState.LETHAL_COMMANDER_DAMAGE
                    val dmgFontSize = (minSide.value * 0.44f).coerceIn(38f, 108f).sp
                    val deltaFontSize = (minSide.value * 0.13f).coerceIn(12f, 22f).sp
                    val symFontSize = (minSide.value * 0.20f).coerceIn(24f, 44f).sp

                    DamageTapHalves(
                        attackerName = attacker.name,
                        symbolFontSize = symFontSize,
                        onAdjust = { delta -> onAdjustDamage(false, delta) },
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = topClearance, bottom = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "FROM ${attacker.name.uppercase()}",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Heading,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = nameFontSize,
                                letterSpacing = 1.sp,
                                color = EInkPalette.Ink,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = dmg.toString(),
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Display,
                                fontWeight = FontWeight.Black,
                                fontSize = dmgFontSize,
                                lineHeight = dmgFontSize * 0.92f,
                                fontFeatureSettings = "tnum",
                                color = EInkPalette.Ink,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Steady-height status slot: pending delta takes priority over LETHAL (21+)
                        when {
                            pendingDelta != 0 -> {
                                val deltaText = if (pendingDelta > 0) "+$pendingDelta" else "$pendingDelta"
                                Box(
                                    modifier = Modifier
                                        .background(EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = deltaText,
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Display,
                                            fontWeight = FontWeight.Black,
                                            fontSize = deltaFontSize,
                                            fontFeatureSettings = "tnum",
                                            color = EInkPalette.Paper,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            isLethal -> {
                                Box(
                                    modifier = Modifier
                                        .background(EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "LETHAL (21+)",
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Heading,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            letterSpacing = 1.sp,
                                            color = EInkPalette.Paper,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            else -> {
                                Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text(
                                        text = " ",
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Display,
                                            fontWeight = FontWeight.Black,
                                            fontSize = deltaFontSize,
                                            color = EInkPalette.Ink,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Partner mode: two stacked rows aligned with main-board P# / P#B badges
                    val seatNum = attacker.id + 1
                    val dmg1 = target.commanderDamageFrom(attacker.id, isPartner = false)
                    val dmg2 = target.commanderDamageFrom(attacker.id, isPartner = true)
                    val delta1 = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = false)] ?: 0
                    val delta2 = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = true)] ?: 0
                    val rowFontSize = (minSide.value * 0.24f).coerceIn(24f, 52f).sp
                    val rowSymSize = (minSide.value * 0.14f).coerceIn(20f, 32f).sp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topClearance, bottom = 26.dp),
                    ) {
                        PartnerDamageRow(
                            label = "P$seatNum · PRIMARY",
                            damage = dmg1,
                            pendingDelta = delta1,
                            numberFontSize = rowFontSize,
                            symbolFontSize = rowSymSize,
                            onAdjust = { delta -> onAdjustDamage(false, delta) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                        HorizontalDivider(thickness = 1.5.dp, color = EInkPalette.Ink)
                        PartnerDamageRow(
                            label = "P${seatNum}B · PARTNER",
                            damage = dmg2,
                            pendingDelta = delta2,
                            numberFontSize = rowFontSize,
                            symbolFontSize = rowSymSize,
                            onAdjust = { delta -> onAdjustDamage(true, delta) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }

                // Partner toggle pill anchored at bottom of inner frame
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .background(EInkPalette.Paper, shape = RoundedCornerShape(2.dp))
                        .border(1.5.dp, EInkPalette.Ink, shape = RoundedCornerShape(2.dp))
                        .clickable(
                            interactionSource = partnerInteraction,
                            indication = null,
                            onClick = onTogglePartner,
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (attacker.hasPartnerCommander) "− PARTNER" else "+ PARTNER",
                        style = TextStyle(
                            fontFamily = InkstoneFonts.Heading,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            color = EInkPalette.Ink,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DamageTapHalves(
    attackerName: String,
    symbolFontSize: androidx.compose.ui.unit.TextUnit,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxSize()) {
        val minusInteraction = remember { MutableInteractionSource() }
        val plusInteraction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics { contentDescription = "Decrease commander damage from $attackerName" }
                .combinedClickable(
                    interactionSource = minusInteraction,
                    indication = null,
                    onClick = { onAdjust(-1) },
                    onLongClick = { onAdjust(-5) },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "−",
                style = TextStyle(
                    fontFamily = InkstoneFonts.Display,
                    fontWeight = FontWeight.Black,
                    fontSize = symbolFontSize,
                    color = EInkPalette.Ink,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                modifier = Modifier.padding(start = 14.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics { contentDescription = "Increase commander damage from $attackerName" }
                .combinedClickable(
                    interactionSource = plusInteraction,
                    indication = null,
                    onClick = { onAdjust(+1) },
                    onLongClick = { onAdjust(+5) },
                ),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = "+",
                style = TextStyle(
                    fontFamily = InkstoneFonts.Display,
                    fontWeight = FontWeight.Black,
                    fontSize = symbolFontSize,
                    color = EInkPalette.Ink,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                modifier = Modifier.padding(end = 14.dp),
            )
        }
    }
}

@Composable
private fun PartnerDamageRow(
    label: String,
    damage: Int,
    pendingDelta: Int,
    numberFontSize: androidx.compose.ui.unit.TextUnit,
    symbolFontSize: androidx.compose.ui.unit.TextUnit,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLethal = damage >= PlayerState.LETHAL_COMMANDER_DAMAGE

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        DamageTapHalves(
            attackerName = label,
            symbolFontSize = symbolFontSize,
            onAdjust = onAdjust,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = InkstoneFonts.Heading,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = EInkPalette.Ink,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isLethal) "$damage!" else damage.toString(),
                    style = TextStyle(
                        fontFamily = InkstoneFonts.Display,
                        fontWeight = FontWeight.Black,
                        fontSize = numberFontSize,
                        fontFeatureSettings = "tnum",
                        color = EInkPalette.Ink,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
                if (pendingDelta != 0) {
                    val deltaText = if (pendingDelta > 0) "+$pendingDelta" else "$pendingDelta"
                    Box(
                        modifier = Modifier
                            .background(EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = deltaText,
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Display,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum",
                                color = EInkPalette.Paper,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                } else if (isLethal) {
                    Box(
                        modifier = Modifier
                            .background(EInkPalette.Ink, shape = RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "21+",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Heading,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp,
                                color = EInkPalette.Paper,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }
            }
        }
    }
}
