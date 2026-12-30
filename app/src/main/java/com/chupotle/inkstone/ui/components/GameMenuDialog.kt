package com.chupotle.inkstone.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.BuildConfig
import com.chupotle.inkstone.model.GameConfig
import com.chupotle.inkstone.model.SeatRotation
import com.chupotle.inkstone.model.StartingLifePreset
import com.chupotle.inkstone.model.TableLayout
import com.chupotle.inkstone.model.TableLayouts
import com.chupotle.inkstone.ui.theme.InkstoneDimens

private const val GITHUB_RELEASES_URL = "https://github.com/chupotle/inkstone/releases/latest"

private sealed interface PendingResetAction {
    data object ResetGame : PendingResetAction
    data class ChangePlayerCount(val count: Int) : PendingResetAction
    data class ChangeStartingLife(val startingLife: Int) : PendingResetAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameMenuDialog(
    config: GameConfig,
    colorModeEnabled: Boolean,
    keepScreenAwake: Boolean,
    hasActiveGameProgress: Boolean,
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
    var pendingReset by remember { mutableStateOf<PendingResetAction?>(null) }
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val uriHandler = LocalUriHandler.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val segmentedColors = SegmentedButtonDefaults.colors(
        activeContainerColor = colorScheme.primary,
        activeContentColor = colorScheme.onPrimary,
        activeBorderColor = colorScheme.outline,
        inactiveContainerColor = colorScheme.surface,
        inactiveContentColor = colorScheme.onSurface,
        inactiveBorderColor = colorScheme.outline,
    )
    val zeroElevation = ButtonDefaults.buttonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
    )
    val zeroTonalElevation = ButtonDefaults.filledTonalButtonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
    )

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
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {},
                ),
            shape = MaterialTheme.shapes.extraLarge,
            color = colorScheme.surface,
            contentColor = colorScheme.onSurface,
            border = BorderStroke(InkstoneDimens.EmphasizedBorderWidth, colorScheme.outline),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Inkstone",
                        style = typography.headlineSmall,
                        color = colorScheme.onSurface,
                    )
                    OutlinedIconButton(
                        onClick = onDismiss,
                        shape = CircleShape,
                        border = BorderStroke(1.25.dp, colorScheme.outline),
                        colors = IconButtonDefaults.outlinedIconButtonColors(
                            containerColor = colorScheme.surface,
                            contentColor = colorScheme.onSurface,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close menu",
                        )
                    }
                }

                // Frequent mid-game actions sit at the top to avoid scrolling on e-ink.
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilledTonalButton(
                            onClick = {
                                pendingReset = null
                                onPickFirstPlayer()
                            },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                            border = BorderStroke(1.25.dp, colorScheme.outlineVariant),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colorScheme.secondaryContainer,
                                contentColor = colorScheme.onSecondaryContainer,
                            ),
                            elevation = zeroTonalElevation,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "First player",
                                style = typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                pendingReset = null
                                onRefreshScreen()
                            },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                            border = BorderStroke(1.25.dp, colorScheme.outlineVariant),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colorScheme.secondaryContainer,
                                contentColor = colorScheme.onSecondaryContainer,
                            ),
                            elevation = zeroTonalElevation,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Refresh e-ink",
                                style = typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Inline M3 confirmation banner for Reset Game and mid-game setup changes
                    val activeConfirm = pendingReset
                    if (activeConfirm == null) {
                        OutlinedButton(
                            onClick = { pendingReset = PendingResetAction.ResetGame },
                            modifier = Modifier.fillMaxWidth(),
                            shape = CircleShape,
                            border = BorderStroke(1.25.dp, colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colorScheme.surface,
                                contentColor = colorScheme.onSurface,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Reset game",
                                style = typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    } else {
                        val confirmPrompt = when (activeConfirm) {
                            PendingResetAction.ResetGame -> "Reset all life totals and commander damage?"
                            is PendingResetAction.ChangePlayerCount -> "Reset game to ${activeConfirm.count} players?"
                            is PendingResetAction.ChangeStartingLife -> "Reset game to ${activeConfirm.startingLife} starting life?"
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surfaceContainerHigh,
                            contentColor = colorScheme.onSurface,
                            border = BorderStroke(1.25.dp, colorScheme.outline),
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = confirmPrompt,
                                    style = typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { pendingReset = null },
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.25.dp, colorScheme.outline),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = colorScheme.surface,
                                            contentColor = colorScheme.onSurface,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "Cancel",
                                            style = typography.labelLarge,
                                            maxLines = 1,
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            pendingReset = null
                                            when (activeConfirm) {
                                                PendingResetAction.ResetGame -> onResetGame()
                                                is PendingResetAction.ChangePlayerCount -> onSelectPlayerCount(activeConfirm.count)
                                                is PendingResetAction.ChangeStartingLife -> onSelectStartingLife(activeConfirm.startingLife)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colorScheme.primary,
                                            contentColor = colorScheme.onPrimary,
                                        ),
                                        elevation = zeroElevation,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "Confirm",
                                            style = typography.labelLarge,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    thickness = InkstoneDimens.DividerThickness,
                    color = colorScheme.outlineVariant,
                )

                // Player Count Segmented Control
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Players")
                    val counts = TableLayouts.supportedPlayerCounts
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        counts.forEachIndexed { index, count ->
                            SegmentedButton(
                                selected = config.playerCount == count,
                                onClick = {
                                    if (count == config.playerCount) {
                                        pendingReset = null
                                    } else if (hasActiveGameProgress) {
                                        pendingReset = PendingResetAction.ChangePlayerCount(count)
                                    } else {
                                        pendingReset = null
                                        onSelectPlayerCount(count)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = counts.size),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = count.toString(),
                                    style = typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Seating Layout Selector Cards
                val availableLayouts = remember(config.playerCount) {
                    TableLayouts.forPlayerCount(config.playerCount)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Seating layout")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableLayouts.forEach { layout ->
                            LayoutPreviewOption(
                                layout = layout,
                                selected = config.layoutId == layout.id,
                                onClick = {
                                    pendingReset = null
                                    onSelectLayout(layout.id)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Starting Life Segmented Control
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Starting life")
                    val presets = StartingLifePreset.entries
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        presets.forEachIndexed { index, preset ->
                            SegmentedButton(
                                selected = config.startingLife == preset.value,
                                onClick = {
                                    if (preset.value == config.startingLife) {
                                        pendingReset = null
                                    } else if (hasActiveGameProgress) {
                                        pendingReset = PendingResetAction.ChangeStartingLife(preset.value)
                                    } else {
                                        pendingReset = null
                                        onSelectStartingLife(preset.value)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = presets.size),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = preset.label,
                                    style = typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Display & Screen Settings Rows (M3 label + 2-option segmented control)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel("Display", modifier = Modifier.weight(1f))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1.75f)) {
                            SegmentedButton(
                                selected = !colorModeEnabled,
                                onClick = {
                                    pendingReset = null
                                    onSetColorModeEnabled(false)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = "B&W",
                                    style = typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            SegmentedButton(
                                selected = colorModeEnabled,
                                onClick = {
                                    pendingReset = null
                                    onSetColorModeEnabled(true)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = "Tints",
                                    style = typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel("Screen", modifier = Modifier.weight(1f))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1.75f)) {
                            SegmentedButton(
                                selected = keepScreenAwake,
                                onClick = {
                                    pendingReset = null
                                    onSetKeepScreenAwake(true)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = "Stay on",
                                    style = typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            SegmentedButton(
                                selected = !keepScreenAwake,
                                onClick = {
                                    pendingReset = null
                                    onSetKeepScreenAwake(false)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                colors = segmentedColors,
                                border = SegmentedButtonDefaults.borderStroke(colorScheme.outline, 1.25.dp),
                                icon = {},
                            ) {
                                Text(
                                    text = "Sleep",
                                    style = typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    thickness = InkstoneDimens.DividerThickness,
                    color = colorScheme.outlineVariant,
                )

                // Footer: version + zero-permission browser link to GitHub Releases
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME}",
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            pendingReset = null
                            runCatching {
                                uriHandler.openUri(GITHUB_RELEASES_URL)
                            }
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.25.dp, colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colorScheme.surface,
                            contentColor = colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "GitHub updates",
                            style = typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun LayoutPreviewOption(
    layout: TableLayout,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bg = if (selected) colorScheme.primary else colorScheme.surfaceContainerLow
    val fg = if (selected) colorScheme.onPrimary else colorScheme.onSurface
    val borderColor = if (selected) colorScheme.primary else colorScheme.outlineVariant
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        ),
        shape = MaterialTheme.shapes.small,
        color = bg,
        contentColor = fg,
        border = BorderStroke(if (selected) 1.5.dp else 1.25.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Canvas(modifier = Modifier.size(width = 34.dp, height = 44.dp)) {
                val stroke = 1.5.dp.toPx()
                val tickThickness = 2.75.dp.toPx()
                val seatGap = 1.25.dp.toPx()
                val inset = 3.dp.toPx()
                val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())

                layout.seats.forEach { seat ->
                    val left = seat.leftFraction * size.width + seatGap
                    val top = seat.topFraction * size.height + seatGap
                    val w = (seat.widthFraction * size.width - seatGap * 2f).coerceAtLeast(4f)
                    val h = (seat.heightFraction * size.height - seatGap * 2f).coerceAtLeast(4f)

                    drawRoundRect(
                        color = fg,
                        topLeft = Offset(x = left, y = top),
                        size = Size(width = w, height = h),
                        cornerRadius = corner,
                        style = Stroke(width = stroke),
                    )

                    // Orientation bar along the seat's bottom edge (the edge closest to that player)
                    when (seat.rotation) {
                        SeatRotation.DEG_0 -> {
                            val barW = (w - inset * 2f).coerceAtLeast(2f)
                            drawRoundRect(
                                color = fg,
                                topLeft = Offset(left + inset, top + h - tickThickness - 1.5.dp.toPx()),
                                size = Size(barW, tickThickness),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                            )
                        }

                        SeatRotation.DEG_180 -> {
                            val barW = (w - inset * 2f).coerceAtLeast(2f)
                            drawRoundRect(
                                color = fg,
                                topLeft = Offset(left + inset, top + 1.5.dp.toPx()),
                                size = Size(barW, tickThickness),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                            )
                        }

                        SeatRotation.DEG_90 -> {
                            val barH = (h - inset * 2f).coerceAtLeast(2f)
                            drawRoundRect(
                                color = fg,
                                topLeft = Offset(left + 1.5.dp.toPx(), top + inset),
                                size = Size(tickThickness, barH),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                            )
                        }

                        SeatRotation.DEG_270 -> {
                            val barH = (h - inset * 2f).coerceAtLeast(2f)
                            drawRoundRect(
                                color = fg,
                                topLeft = Offset(left + w - tickThickness - 1.5.dp.toPx(), top + inset),
                                size = Size(tickThickness, barH),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = layout.name,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
