package com.chupotle.inkstone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.state.GameViewModel
import com.chupotle.inkstone.ui.components.CenterHubButton
import com.chupotle.inkstone.ui.components.GameMenuDialog
import com.chupotle.inkstone.ui.components.PlayerTile
import com.chupotle.inkstone.ui.theme.EInkPalette

@Composable
fun GameBoardScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val layout = state.activeLayout
    val hubSize = 60.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(EInkPalette.Paper)
            .border(width = 2.dp, color = EInkPalette.Ink),
    ) {
        val boardWidth = maxWidth
        val boardHeight = maxHeight

        layout.seats.forEach { seat ->
            val player = state.players.getOrNull(seat.seatIndex) ?: return@forEach
            val tileWidth = boardWidth * seat.widthFraction
            val tileHeight = boardHeight * seat.heightFraction
            val offsetX = boardWidth * seat.leftFraction
            val offsetY = boardHeight * seat.topFraction

            PlayerTile(
                player = player,
                rotation = seat.rotation,
                onAdjustLife = { delta -> viewModel.adjustLife(player.id, delta) },
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(width = tileWidth, height = tileHeight),
            )
        }

        CenterHubButton(
            size = hubSize,
            onClick = { viewModel.setMenuOpen(true) },
            modifier = Modifier.offset(
                x = (boardWidth * layout.hubCenterX) - (hubSize / 2),
                y = (boardHeight * layout.hubCenterY) - (hubSize / 2),
            ),
        )
    }

    if (state.isMenuOpen) {
        GameMenuDialog(
            config = state.config,
            onSelectPlayerCount = viewModel::setPlayerCount,
            onSelectLayout = viewModel::setLayout,
            onSelectStartingLife = viewModel::setStartingLife,
            onResetGame = viewModel::resetGame,
            onDismiss = { viewModel.setMenuOpen(false) },
        )
    }
}
