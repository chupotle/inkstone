package com.chupotle.inkstone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.chupotle.inkstone.ui.theme.InkstoneDimens
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import com.chupotle.inkstone.ui.theme.PlayerStyles

/**
 * Inverted Material 3 control card for the player currently receiving commander damage.
 */
@OptIn(ExperimentalLayoutApi::class)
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
    val colorScheme = MaterialTheme.colorScheme
    val cardBg = colorScheme.inverseSurface
    val cardFg = colorScheme.inverseOnSurface

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = cardBg,
        contentColor = cardFg,
        border = BorderStroke(InkstoneDimens.CardBorderWidth, colorScheme.outline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .rotateLayout(rotation)
                .padding(
                    top = maxOf(12.dp, topClearance),
                    start = 14.dp,
                    end = 14.dp,
                    bottom = 12.dp,
                ),
        ) {
            val minSide = minOf(maxWidth, maxHeight)
            val lifeFontSize = (minSide.value * 0.25f).coerceIn(24f, 56f).sp
            val titleFontSize = (minSide.value * 0.085f).coerceIn(12f, 16f).sp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Cmd dmg → ${target.name}",
                    maxLines = 1,
                    style = TextStyle(
                        fontFamily = InkstoneFonts.Ui,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = titleFontSize,
                        letterSpacing = 0.2.sp,
                        color = cardFg,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Life ${target.lifeTotal}",
                    style = TextStyle(
                        fontFamily = InkstoneFonts.Numerals,
                        fontWeight = FontWeight.Black,
                        fontSize = lifeFontSize,
                        fontFeatureSettings = "tnum",
                        color = cardFg,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                if (target.isLethal) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val lethalLabel = when {
                        target.isLethalLife && target.hasLethalCommanderDamage -> "Lethal · Life & Cmd"
                        target.hasLethalCommanderDamage -> "Lethal · 21+ Cmd"
                        else -> "Lethal · 0 Life"
                    }
                    Surface(
                        shape = CircleShape,
                        color = cardFg,
                        contentColor = cardBg,
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = lethalLabel,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.2.sp,
                                color = cardBg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = onToggleLinkToLife,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, cardFg),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = cardBg,
                            contentColor = cardFg,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (linkToLife) "Link life: On" else "Link life: Off",
                            maxLines = 1,
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = cardFg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }

                    Button(
                        onClick = onDone,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cardFg,
                            contentColor = cardBg,
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Done",
                            maxLines = 1,
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = cardBg,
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
 * Opponent card shown during Table-Wide Commander Damage mode.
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
    val colorScheme = MaterialTheme.colorScheme
    val style = remember(attacker.id) { PlayerStyles.forSeat(attacker.id) }
    val tileBg = if (colorModeEnabled) style.tintBackground else colorScheme.surface
    val tileFg = colorScheme.onSurface
    val partnerInteraction = remember(attacker.id) { MutableInteractionSource() }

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
            val availableHeight = (maxHeight.value - topClearance.value).coerceAtLeast(96f)
            val minSide = minOf(maxWidth.value, availableHeight).dp
            val nameFontSize = (minSide.value * 0.082f).coerceIn(12f, 16f).sp

            // Concentric rounded inner frame (16dp - 4dp = 12dp) distinguishes Commander Damage mode
            // from normal life totals while preserving Material 3 corner geometry.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .border(
                        width = InkstoneDimens.CardBorderWidth,
                        color = colorScheme.outline,
                        shape = MaterialTheme.shapes.small,
                    ),
            ) {
                if (!attacker.hasPartnerCommander) {
                    val dmg = target.commanderDamageFrom(attacker.id, isPartner = false)
                    val pendingDelta = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = false)] ?: 0
                    val isLethal = dmg >= PlayerState.LETHAL_COMMANDER_DAMAGE
                    val dmgFontSize = (minSide.value * 0.44f).coerceIn(38f, 108f).sp
                    val deltaFontSize = (minSide.value * 0.13f).coerceIn(12f, 22f).sp
                    val symFontSize = (minSide.value * 0.19f).coerceIn(22f, 40f).sp

                    DamageTapHalves(
                        attackerName = attacker.name,
                        symbolFontSize = symFontSize,
                        onAdjust = { delta -> onAdjustDamage(false, delta) },
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = topClearance, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "From ${attacker.name}",
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = nameFontSize,
                                letterSpacing = 0.2.sp,
                                color = colorScheme.onSurfaceVariant,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = dmg.toString(),
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Numerals,
                                fontWeight = FontWeight.Black,
                                fontSize = dmgFontSize,
                                lineHeight = dmgFontSize * 0.92f,
                                fontFeatureSettings = "tnum",
                                color = tileFg,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Steady-height pill status slot: pending delta takes priority over Lethal (21+)
                        when {
                            pendingDelta != 0 -> {
                                val deltaText = if (pendingDelta > 0) "+$pendingDelta" else "$pendingDelta"
                                Surface(
                                    shape = CircleShape,
                                    color = colorScheme.inverseSurface,
                                    contentColor = colorScheme.inverseOnSurface,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = deltaText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Numerals,
                                            fontWeight = FontWeight.Black,
                                            fontSize = deltaFontSize,
                                            fontFeatureSettings = "tnum",
                                            color = colorScheme.inverseOnSurface,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            isLethal -> {
                                Surface(
                                    shape = CircleShape,
                                    color = colorScheme.inverseSurface,
                                    contentColor = colorScheme.inverseOnSurface,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = "Lethal (21+)",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        style = TextStyle(
                                            fontFamily = InkstoneFonts.Ui,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            letterSpacing = 0.2.sp,
                                            color = colorScheme.inverseOnSurface,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            else -> {
                                Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)) {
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
                } else {
                    // Partner mode: two stacked rows aligned with main-board P# / P#B badges
                    val seatNum = attacker.id + 1
                    val dmg1 = target.commanderDamageFrom(attacker.id, isPartner = false)
                    val dmg2 = target.commanderDamageFrom(attacker.id, isPartner = true)
                    val delta1 = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = false)] ?: 0
                    val delta2 = pendingCommanderDeltas[CommanderSource(attacker.id, isPartner = true)] ?: 0
                    val rowFontSize = (minSide.value * 0.24f).coerceIn(24f, 52f).sp
                    val rowSymSize = (minSide.value * 0.14f).coerceIn(18f, 30f).sp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topClearance, bottom = 28.dp),
                    ) {
                        PartnerDamageRow(
                            label = "P$seatNum · Primary",
                            damage = dmg1,
                            pendingDelta = delta1,
                            numberFontSize = rowFontSize,
                            symbolFontSize = rowSymSize,
                            onAdjust = { delta -> onAdjustDamage(false, delta) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                        HorizontalDivider(
                            thickness = InkstoneDimens.DividerThickness,
                            color = colorScheme.outlineVariant,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        PartnerDamageRow(
                            label = "P${seatNum}B · Partner",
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

                // Material 3 pill chip for toggling partner commander tracking
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 5.dp)
                        .clickable(
                            interactionSource = partnerInteraction,
                            indication = null,
                            onClick = onTogglePartner,
                        ),
                    shape = CircleShape,
                    color = if (attacker.hasPartnerCommander) {
                        colorScheme.secondaryContainer
                    } else {
                        colorScheme.surface
                    },
                    contentColor = colorScheme.onSurface,
                    border = BorderStroke(1.25.dp, colorScheme.outline),
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                ) {
                    Text(
                        text = if (attacker.hasPartnerCommander) "− Partner" else "+ Partner",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = TextStyle(
                            fontFamily = InkstoneFonts.Ui,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.2.sp,
                            color = colorScheme.onSurface,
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
    val fg = MaterialTheme.colorScheme.onSurface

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
                    fontFamily = InkstoneFonts.Ui,
                    fontWeight = FontWeight.Bold,
                    fontSize = symbolFontSize,
                    color = fg,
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
                    fontFamily = InkstoneFonts.Ui,
                    fontWeight = FontWeight.Bold,
                    fontSize = symbolFontSize,
                    color = fg,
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
    val colorScheme = MaterialTheme.colorScheme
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
                    fontFamily = InkstoneFonts.Ui,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.2.sp,
                    color = colorScheme.onSurfaceVariant,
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
                        fontFamily = InkstoneFonts.Numerals,
                        fontWeight = FontWeight.Black,
                        fontSize = numberFontSize,
                        fontFeatureSettings = "tnum",
                        color = colorScheme.onSurface,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
                if (pendingDelta != 0) {
                    val deltaText = if (pendingDelta > 0) "+$pendingDelta" else "$pendingDelta"
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.inverseSurface,
                        contentColor = colorScheme.inverseOnSurface,
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = deltaText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Numerals,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum",
                                color = colorScheme.inverseOnSurface,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                } else if (isLethal) {
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.inverseSurface,
                        contentColor = colorScheme.inverseOnSurface,
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = "21+",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = TextStyle(
                                fontFamily = InkstoneFonts.Ui,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.3.sp,
                                color = colorScheme.inverseOnSurface,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }
            }
        }
    }
}
