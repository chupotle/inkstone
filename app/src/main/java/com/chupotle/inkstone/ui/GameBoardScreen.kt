package com.chupotle.inkstone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.state.GameViewModel
import com.chupotle.inkstone.ui.components.CenterHubButton
import com.chupotle.inkstone.ui.components.CommanderDamageAttackerTile
import com.chupotle.inkstone.ui.components.CommanderDamageTargetTile
import com.chupotle.inkstone.ui.components.GameMenuDialog
import com.chupotle.inkstone.ui.components.PlayerTile
import com.chupotle.inkstone.ui.theme.EInkPalette
import kotlinx.coroutines.delay

@Composable
fun GameBoardScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val layout = state.activeLayout
    val hubSize = 60.dp
    val cmdTarget = state.commanderDamageTarget
    val view = LocalView.current

    var refreshRequestId by remember { mutableIntStateOf(0) }
    var refreshOverlayColor by remember { mutableStateOf<Color?>(null) }
    var wasMenuOpen by remember { mutableStateOf(false) }
    var skipNextMenuCloseAutoRefresh by remember { mutableStateOf(false) }

    // On Boox e-ink devices, automatically issue a crisp hardware GC16 refresh when closing the menu
    // so residual menu borders never linger over the board.
    LaunchedEffect(state.isMenuOpen) {
        if (wasMenuOpen && !state.isMenuOpen) {
            if (skipNextMenuCloseAutoRefresh) {
                skipNextMenuCloseAutoRefresh = false
            } else {
                delay(MENU_SETTLE_DELAY_MS)
                EInkRefreshHelper.tryHardwareFullRefresh(view)
            }
        }
        wasMenuOpen = state.isMenuOpen
    }

    // Explicit manual E-Ink refresh: try native Boox hardware GC16 full refresh first;
    // fall back to a full Black -> White -> Black -> White waveform flush on other devices.
    LaunchedEffect(refreshRequestId) {
        if (refreshRequestId > 0) {
            delay(MENU_SETTLE_DELAY_MS)
            val hardwareHandled = EInkRefreshHelper.tryHardwareFullRefresh(view)
            if (!hardwareHandled) {
                refreshOverlayColor = EInkPalette.Ink
                delay(EINK_FLUSH_PHASE_MS)
                refreshOverlayColor = EInkPalette.Paper
                delay(EINK_FLUSH_PHASE_MS)
                refreshOverlayColor = EInkPalette.Ink
                delay(EINK_FLUSH_PHASE_MS)
                refreshOverlayColor = EInkPalette.Paper
                delay(EINK_FLUSH_FINAL_WHITE_MS)
                refreshOverlayColor = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(EInkPalette.Paper)
                .border(width = 2.dp, color = EInkPalette.Ink),
        ) {
            val boardWidth = maxWidth
            val boardHeight = maxHeight

            layout.seats.forEach { seat ->
                val player = state.players.getOrNull(seat.seatIndex) ?: return@forEach
                val tileModifier = Modifier
                    .offset(
                        x = boardWidth * seat.leftFraction,
                        y = boardHeight * seat.topFraction,
                    )
                    .size(
                        width = boardWidth * seat.widthFraction,
                        height = boardHeight * seat.heightFraction,
                    )

                when {
                    cmdTarget == null -> {
                        PlayerTile(
                            player = player,
                            rotation = seat.rotation,
                            isFirstPlayer = state.firstPlayerId == player.id,
                            colorModeEnabled = state.colorModeEnabled,
                            onAdjustLife = { delta -> viewModel.adjustLife(player.id, delta) },
                            onOpenCommanderDamage = { viewModel.openCommanderDamage(player.id) },
                            onDismissFirstPlayer = viewModel::clearFirstPlayer,
                            modifier = tileModifier,
                        )
                    }

                    player.id == cmdTarget.id -> {
                        CommanderDamageTargetTile(
                            target = cmdTarget,
                            rotation = seat.rotation,
                            linkToLife = state.linkCommanderDamageToLife,
                            onToggleLinkToLife = viewModel::toggleLinkCommanderDamageToLife,
                            onDone = viewModel::closeCommanderDamage,
                            modifier = tileModifier,
                        )
                    }

                    else -> {
                        CommanderDamageAttackerTile(
                            attacker = player,
                            target = cmdTarget,
                            rotation = seat.rotation,
                            colorModeEnabled = state.colorModeEnabled,
                            onAdjustDamage = { isPartner, delta ->
                                viewModel.adjustCommanderDamage(
                                    targetPlayerId = cmdTarget.id,
                                    attackerId = player.id,
                                    isPartner = isPartner,
                                    delta = delta,
                                )
                            },
                            onTogglePartner = { viewModel.togglePartnerCommander(player.id) },
                            modifier = tileModifier,
                        )
                    }
                }
            }

            CenterHubButton(
                size = hubSize,
                isDismissMode = cmdTarget != null,
                onClick = {
                    if (cmdTarget != null) {
                        viewModel.closeCommanderDamage()
                    } else {
                        viewModel.setMenuOpen(true)
                    }
                },
                modifier = Modifier.offset(
                    x = (boardWidth * layout.hubCenterX) - (hubSize / 2),
                    y = (boardHeight * layout.hubCenterY) - (hubSize / 2),
                ),
            )
        }

        if (state.isMenuOpen) {
            GameMenuDialog(
                config = state.config,
                colorModeEnabled = state.colorModeEnabled,
                onSelectPlayerCount = viewModel::setPlayerCount,
                onSelectLayout = viewModel::setLayout,
                onSelectStartingLife = viewModel::setStartingLife,
                onSetColorModeEnabled = viewModel::setColorModeEnabled,
                onPickFirstPlayer = viewModel::pickFirstPlayer,
                onRefreshScreen = {
                    skipNextMenuCloseAutoRefresh = true
                    viewModel.setMenuOpen(false)
                    refreshRequestId++
                },
                onResetGame = viewModel::resetGame,
                onDismiss = { viewModel.setMenuOpen(false) },
            )
        }

        // Software e-ink flush overlay (fallback for non-Boox devices without hardware GC16 API)
        refreshOverlayColor?.let { overlayColor ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayColor),
            )
        }
    }
}

private const val MENU_SETTLE_DELAY_MS = 100L
private const val EINK_FLUSH_PHASE_MS = 280L
private const val EINK_FLUSH_FINAL_WHITE_MS = 200L
