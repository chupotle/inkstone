package com.chupotle.inkstone.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chupotle.inkstone.model.CommanderSource
import com.chupotle.inkstone.model.GameState
import com.chupotle.inkstone.model.TableLayouts
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val pendingDeltaClearDelayMs: Long = DEFAULT_PENDING_DELTA_CLEAR_MS,
) : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val pendingClearJobs = mutableMapOf<Int, Job>()

    fun adjustLife(playerId: Int, delta: Int) {
        if (delta == 0) return

        _state.update { current ->
            current.copy(
                players = current.players.map { player ->
                    if (player.id == playerId) {
                        player.copy(
                            lifeTotal = player.lifeTotal + delta,
                            pendingDelta = player.pendingDelta + delta,
                        )
                    } else {
                        player
                    }
                }
            )
        }

        pendingClearJobs[playerId]?.cancel()
        if (pendingDeltaClearDelayMs > 0L) {
            pendingClearJobs[playerId] = viewModelScope.launch {
                delay(pendingDeltaClearDelayMs)
                clearPendingDelta(playerId)
            }
        }
    }

    fun clearPendingDelta(playerId: Int) {
        _state.update { current ->
            current.copy(
                players = current.players.map { player ->
                    if (player.id == playerId && player.pendingDelta != 0) {
                        player.copy(pendingDelta = 0)
                    } else {
                        player
                    }
                }
            )
        }
    }

    fun openCommanderDamage(targetPlayerId: Int) {
        _state.update { current ->
            if (current.players.none { it.id == targetPlayerId }) {
                current
            } else {
                current.copy(
                    commanderDamageTargetId = targetPlayerId,
                    isMenuOpen = false,
                )
            }
        }
    }

    fun closeCommanderDamage() {
        _state.update { it.copy(commanderDamageTargetId = null) }
    }

    fun toggleLinkCommanderDamageToLife() {
        _state.update { it.copy(linkCommanderDamageToLife = !it.linkCommanderDamageToLife) }
    }

    fun togglePartnerCommander(playerId: Int) {
        _state.update { current ->
            current.copy(
                players = current.players.map { player ->
                    if (player.id == playerId) {
                        player.copy(hasPartnerCommander = !player.hasPartnerCommander)
                    } else {
                        player
                    }
                }
            )
        }
    }

    fun adjustCommanderDamage(
        targetPlayerId: Int,
        attackerId: Int,
        isPartner: Boolean = false,
        delta: Int,
    ) {
        if (delta == 0) return

        _state.update { current ->
            val target = current.players.firstOrNull { it.id == targetPlayerId } ?: return@update current
            val source = CommanderSource(attackerId = attackerId, isPartner = isPartner)
            val previous = target.commanderDamageReceived[source] ?: 0
            val updated = (previous + delta).coerceAtLeast(0)
            val appliedDelta = updated - previous
            if (appliedDelta == 0) return@update current

            val updatedMap = target.commanderDamageReceived.toMutableMap().apply {
                if (updated == 0) {
                    remove(source)
                } else {
                    put(source, updated)
                }
            }

            val updatedLife = if (current.linkCommanderDamageToLife) {
                target.lifeTotal - appliedDelta
            } else {
                target.lifeTotal
            }

            current.copy(
                players = current.players.map { player ->
                    if (player.id == targetPlayerId) {
                        player.copy(
                            lifeTotal = updatedLife,
                            commanderDamageReceived = updatedMap,
                        )
                    } else {
                        player
                    }
                }
            )
        }
    }

    fun setPlayerCount(playerCount: Int) {
        if (playerCount !in TableLayouts.supportedPlayerCounts) return
        cancelAllPendingJobs()

        _state.update { current ->
            val newLayout = TableLayouts.defaultFor(playerCount)
            val newConfig = current.config.copy(
                playerCount = playerCount,
                layoutId = newLayout.id,
            )
            current.copy(
                config = newConfig,
                players = GameState.createInitialPlayers(playerCount, newConfig.startingLife),
                commanderDamageTargetId = null,
            )
        }
    }

    fun setLayout(layoutId: String) {
        val layout = TableLayouts.findById(layoutId) ?: return
        _state.update { current ->
            if (layout.playerCount != current.config.playerCount) {
                current
            } else {
                current.copy(config = current.config.copy(layoutId = layout.id))
            }
        }
    }

    fun setStartingLife(startingLife: Int) {
        if (startingLife <= 0) return
        cancelAllPendingJobs()

        _state.update { current ->
            val newConfig = current.config.copy(startingLife = startingLife)
            current.copy(
                config = newConfig,
                players = GameState.createInitialPlayers(newConfig.playerCount, startingLife),
                commanderDamageTargetId = null,
            )
        }
    }

    fun resetGame() {
        cancelAllPendingJobs()
        _state.update { current ->
            current.copy(
                players = GameState.createInitialPlayers(
                    count = current.config.playerCount,
                    startingLife = current.config.startingLife,
                ),
                isMenuOpen = false,
                commanderDamageTargetId = null,
            )
        }
    }

    fun setMenuOpen(open: Boolean) {
        _state.update { it.copy(isMenuOpen = open) }
    }

    private fun cancelAllPendingJobs() {
        pendingClearJobs.values.forEach { it.cancel() }
        pendingClearJobs.clear()
    }

    companion object {
        const val DEFAULT_PENDING_DELTA_CLEAR_MS = 2_500L
    }
}
