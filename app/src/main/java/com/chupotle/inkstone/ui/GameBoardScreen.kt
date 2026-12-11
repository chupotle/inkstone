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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    var isRefreshingScreen by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshingScreen) {
        if (isRefreshingScreen) {
            delay(EINK_REFRESH_FLASH_MS)
            isRefreshingScreen = false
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

        // Full-panel solid black flash overlay to flush residual e-ink ghosting on demand
        if (isRefreshingScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EInkPalette.Ink),
            )
        }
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
                viewModel.setMenuOpen(false)
                isRefreshingScreen = true
            },
            onResetGame = viewModel::resetGame,
            onDismiss = { viewModel.setMenuOpen(false) },
        )
    }
}

private const val EINK_REFRESH_FLASH_MS = 200L
