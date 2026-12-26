package com.chupotle.inkstone.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.model.GameConfig
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.model.StartingLifePreset
import com.chupotle.inkstone.model.TableLayout
import com.chupotle.inkstone.model.TableLayouts
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import com.chupotle.inkstone.updater.InAppUpdateRow

@Composable
fun GameMenuDialog(
    config: GameConfig,
    colorModeEnabled: Boolean,
    keepScreenAwake: Boolean,
    onSelectPlayerCount: (Int) -> Unit,
    onSelectLayout: (String) -> Unit,
    onSelectStartingLife: (Int) -> Unit,
    onSetColorModeEnabled: (Boolean) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onPickFirstPlayer: () -> Unit,
    onRefreshScreen: () -> Unit,
    onResetGame: () -> Unit,
    onDismiss: () -> Unit,
) {
    var awaitingResetConfirm by remember { mutableStateOf(false) }
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    BackHandler(onBack = onDismiss)

    // In-window scrim-free overlay avoids Android Dialog's translucent gray dim layer,
    // which otherwise dithers the entire board behind the menu and leaves ghosting on e-ink.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .background(EInkPalette.Paper, shape = RoundedCornerShape(4.dp))
                .border(3.dp, EInkPalette.Ink, shape = RoundedCornerShape(4.dp))
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "INKSTONE",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = EInkPalette.Ink,
                )
                EInkButton(
                    label = "CLOSE",
                    selected = false,
                    onClick = onDismiss,
                )
            }

            HorizontalDivider(thickness = 2.dp, color = EInkPalette.Ink)

            // Player Count Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PLAYERS",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = EInkPalette.Ink,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TableLayouts.supportedPlayerCounts.forEach { count ->
                        EInkButton(
                            label = count.toString(),
                            selected = config.playerCount == count,
                            onClick = {
                                awaitingResetConfirm = false
                                onSelectPlayerCount(count)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Seating Layout Selector
            val availableLayouts = remember(config.playerCount) {
                TableLayouts.forPlayerCount(config.playerCount)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SEATING LAYOUT",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = EInkPalette.Ink,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    availableLayouts.forEach { layout ->
                        LayoutPreviewOption(
                            layout = layout,
                            selected = config.layoutId == layout.id,
                            onClick = {
                                awaitingResetConfirm = false
                                onSelectLayout(layout.id)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Starting Life Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "STARTING LIFE",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = EInkPalette.Ink,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StartingLifePreset.entries.forEach { preset ->
                        EInkButton(
                            label = preset.label,
                            selected = config.startingLife == preset.value,
                            onClick = {
                                awaitingResetConfirm = false
                                onSelectStartingLife(preset.value)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Display Mode Toggle (defaults to B&W for e-ink)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DISPLAY",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = EInkPalette.Ink,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EInkButton(
                        label = "B&W (E-INK)",
                        selected = !colorModeEnabled,
                        onClick = {
                            awaitingResetConfirm = false
                            onSetColorModeEnabled(false)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    EInkButton(
                        label = "COLOR TINTS",
                        selected = colorModeEnabled,
                        onClick = {
                            awaitingResetConfirm = false
                            onSetColorModeEnabled(true)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Screen Sleep Toggle (defaults to disabled so the e-ink display stays awake during games)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SCREEN SLEEP",
                    fontFamily = InkstoneFonts.Heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = EInkPalette.Ink,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EInkButton(
                        label = "DISABLE SLEEP",
                        selected = keepScreenAwake,
                        onClick = {
                            awaitingResetConfirm = false
                            onSetKeepScreenAwake(true)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    EInkButton(
                        label = "ALLOW SLEEP",
                        selected = !keepScreenAwake,
                        onClick = {
                            awaitingResetConfirm = false
                            onSetKeepScreenAwake(false)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(thickness = 2.dp, color = EInkPalette.Ink)

            // Quick tabletop utilities: First Player picker + E-Ink Clear Ghosting refresh
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EInkButton(
                    label = "FIRST PLAYER",
                    selected = false,
                    onClick = {
                        awaitingResetConfirm = false
                        onPickFirstPlayer()
                    },
                    modifier = Modifier.weight(1f),
                )
                EInkButton(
                    label = "REFRESH E-INK",
                    selected = false,
                    onClick = {
                        awaitingResetConfirm = false
                        onRefreshScreen()
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            // Two-tap Reset Confirmation
            if (!awaitingResetConfirm) {
                EInkButton(
                    label = "RESET GAME",
                    selected = true,
                    onClick = { awaitingResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EInkButton(
                        label = "CANCEL",
                        selected = false,
                        onClick = { awaitingResetConfirm = false },
                        modifier = Modifier.weight(1f),
                    )
                    EInkButton(
                        label = "CONFIRM RESET",
                        selected = true,
                        onClick = {
                            awaitingResetConfirm = false
                            onResetGame()
                        },
                        modifier = Modifier.weight(1.6f),
                    )
                }
            }

            // Debug-only GitHub Releases updater (no-op in release / Play Store builds)
            InAppUpdateRow(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun EInkButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) EInkPalette.Ink else EInkPalette.Paper
    val fg = if (selected) EInkPalette.Paper else EInkPalette.Ink
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .background(bg, shape = RoundedCornerShape(2.dp))
            .border(2.dp, EInkPalette.Ink, shape = RoundedCornerShape(2.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun LayoutPreviewOption(
    layout: TableLayout,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) EInkPalette.Ink else EInkPalette.Paper
    val fg = if (selected) EInkPalette.Paper else EInkPalette.Ink
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .background(bg, shape = RoundedCornerShape(2.dp))
            .border(2.dp, EInkPalette.Ink, shape = RoundedCornerShape(2.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(modifier = Modifier.size(width = 36.dp, height = 48.dp)) {
            val stroke = 1.75.dp.toPx()
            val tickThickness = 3.dp.toPx()
            val inset = 2.5.dp.toPx()

            layout.seats.forEach { seat ->
                val left = seat.leftFraction * size.width
                val top = seat.topFraction * size.height
                val w = seat.widthFraction * size.width
                val h = seat.heightFraction * size.height

                drawRect(
                    color = fg,
                    topLeft = Offset(x = left, y = top),
                    size = Size(width = w, height = h),
                    style = Stroke(width = stroke),
                )

                // Bold orientation bar along the seat's bottom edge (the edge closest to that player)
                when (seat.rotation) {
                    SeatRotation.DEG_0 -> {
                        val barW = (w - inset * 2f).coerceAtLeast(2f)
                        drawRect(
                            color = fg,
                            topLeft = Offset(left + inset, top + h - tickThickness - 1.dp.toPx()),
                            size = Size(barW, tickThickness),
                        )
                    }

                    SeatRotation.DEG_180 -> {
                        val barW = (w - inset * 2f).coerceAtLeast(2f)
                        drawRect(
                            color = fg,
                            topLeft = Offset(left + inset, top + 1.dp.toPx()),
                            size = Size(barW, tickThickness),
                        )
                    }

                    SeatRotation.DEG_90 -> {
                        val barH = (h - inset * 2f).coerceAtLeast(2f)
                        drawRect(
                            color = fg,
                            topLeft = Offset(left + 1.dp.toPx(), top + inset),
                            size = Size(tickThickness, barH),
                        )
                    }

                    SeatRotation.DEG_270 -> {
                        val barH = (h - inset * 2f).coerceAtLeast(2f)
                        drawRect(
                            color = fg,
                            topLeft = Offset(left + w - tickThickness - 1.dp.toPx(), top + inset),
                            size = Size(tickThickness, barH),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = layout.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            maxLines = 1,
        )
    }
}
