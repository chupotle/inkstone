package com.chupotle.inkstone.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.state.GameViewModel
import com.chupotle.inkstone.ui.components.CenterHubButton
import com.chupotle.inkstone.ui.components.CommanderDamageAttackerTile
import com.chupotle.inkstone.ui.components.CommanderDamageTargetTile
import com.chupotle.inkstone.ui.components.GameMenuDialog
import com.chupotle.inkstone.ui.components.PlayerTile
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.InkstoneDimens
import kotlinx.coroutines.delay

@Composable
fun GameBoardScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val layout = state.activeLayout
    val hubSize = 58.dp
    val cmdTarget = state.commanderDamageTarget
    val colorScheme = MaterialTheme.colorScheme

    var refreshRequestId by remember { mutableIntStateOf(0) }
    var refreshOverlayColor by remember { mutableStateOf<Color?>(null) }

    val triggerEInkRefresh: () -> Unit = {
        refreshOverlayColor = EInkPalette.Ink
        viewModel.setMenuOpen(false)
        refreshRequestId++
    }

    // Back gesture / button exits Commander Damage mode instead of leaving the app.
    BackHandler(enabled = cmdTarget != null && !state.isMenuOpen) {
        viewModel.closeCommanderDamage()
    }

    // Device-agnostic full-panel e-ink flush: cover the screen in solid black immediately
    // on the same frame the menu closes (avoiding an intermediate board redraw that causes
    // EPD controllers to coalesce/skip the black frame), then drive White before revealing the board.
    LaunchedEffect(refreshRequestId) {
        if (refreshRequestId > 0) {
            refreshOverlayColor = EInkPalette.Ink
            delay(EINK_FLUSH_BLACK_MS)
            refreshOverlayColor = EInkPalette.Paper
            delay(EINK_FLUSH_WHITE_MS)
            refreshOverlayColor = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(InkstoneDimens.BoardOuterPadding),
        ) {
            val boardWidth = maxWidth
            val boardHeight = maxHeight

            layout.seats.forEach { seat ->
                val player = state.players.getOrNull(seat.seatIndex) ?: return@forEach
                val topClearance = if (layout.hubOverlapsSeatTopCenter(seat)) (hubSize / 2) + 2.dp else 0.dp
                val tileModifier = Modifier
                    .offset(
                        x = boardWidth * seat.leftFraction,
                        y = boardHeight * seat.topFraction,
                    )
                    .size(
                        width = boardWidth * seat.widthFraction,
                        height = boardHeight * seat.heightFraction,
                    )
                    .padding(InkstoneDimens.TileInset)

                when {
                    cmdTarget == null -> {
                        PlayerTile(
                            player = player,
                            rotation = seat.rotation,
                            isFirstPlayer = state.firstPlayerId == player.id,
                            colorModeEnabled = state.colorModeEnabled,
                            topClearance = topClearance,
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
                            topClearance = topClearance,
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
                            pendingCommanderDeltas = state.pendingCommanderDeltas,
                            topClearance = topClearance,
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
                onLongClick = if (cmdTarget == null) triggerEInkRefresh else null,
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
                keepScreenAwake = state.keepScreenAwake,
                hasActiveGameProgress = state.hasActiveGameProgress,
                onSelectPlayerCount = viewModel::setPlayerCount,
                onSelectLayout = viewModel::setLayout,
                onSelectStartingLife = viewModel::setStartingLife,
                onSetColorModeEnabled = viewModel::setColorModeEnabled,
                onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
                onPickFirstPlayer = viewModel::pickFirstPlayer,
                onRefreshScreen = triggerEInkRefresh,
                onResetGame = viewModel::resetGame,
                onDismiss = { viewModel.setMenuOpen(false) },
            )
        }

        // Full-panel Black/White e-ink flush overlay
        refreshOverlayColor?.let { overlayColor ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayColor),
            )
        }
    }
}

private const val EINK_FLUSH_BLACK_MS = 260L
private const val EINK_FLUSH_WHITE_MS = 240L
