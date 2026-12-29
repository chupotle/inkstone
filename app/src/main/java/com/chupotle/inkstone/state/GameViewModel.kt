package com.chupotle.inkstone.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
import kotlin.random.Random

class GameViewModel(
    private val store: GameStateStore? = null,
    private val pendingDeltaClearDelayMs: Long = DEFAULT_PENDING_DELTA_CLEAR_MS,
) : ViewModel() {

    private val _state = MutableStateFlow(store?.load() ?: GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val pendingClearJobs = mutableMapOf<Int, Job>()
    private val pendingCmdClearJobs = mutableMapOf<CommanderSource, Job>()

    private inline fun updateAndPersist(transform: (GameState) -> GameState) {
        var updated: GameState? = null
        _state.update { current ->
            transform(current).also { updated = it }
        }
        updated?.let { store?.save(it) }
    }

    fun adjustLife(playerId: Int, delta: Int) {
        if (delta == 0) return

        updateAndPersist { current ->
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
                },
                firstPlayerId = null,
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

    fun clearPendingCommanderDelta(source: CommanderSource) {
        _state.update { current ->
            if (source !in current.pendingCommanderDeltas) {
                current
            } else {
                current.copy(pendingCommanderDeltas = current.pendingCommanderDeltas - source)
            }
        }
    }

    fun pickFirstPlayer(selectedId: Int? = null) {
        cancelAllPendingCommanderJobs()
        updateAndPersist { current ->
            val count = current.players.size
            if (count == 0) {
                current
            } else {
                val picked = selectedId?.coerceIn(0, count - 1) ?: Random.nextInt(count)
                current.copy(
                    firstPlayerId = picked,
                    isMenuOpen = false,
                    commanderDamageTargetId = null,
                    pendingCommanderDeltas = emptyMap(),
                )
            }
        }
    }

    fun clearFirstPlayer() {
        updateAndPersist { it.copy(firstPlayerId = null) }
    }

    fun openCommanderDamage(targetPlayerId: Int) {
        cancelAllPendingCommanderJobs()
        _state.update { current ->
            if (current.players.none { it.id == targetPlayerId }) {
                current
            } else {
                current.copy(
                    commanderDamageTargetId = targetPlayerId,
                    pendingCommanderDeltas = emptyMap(),
                    isMenuOpen = false,
                )
            }
        }
    }

    fun closeCommanderDamage() {
        cancelAllPendingCommanderJobs()
        _state.update {
            it.copy(
                commanderDamageTargetId = null,
                pendingCommanderDeltas = emptyMap(),
            )
        }
    }

    fun toggleLinkCommanderDamageToLife() {
        updateAndPersist { it.copy(linkCommanderDamageToLife = !it.linkCommanderDamageToLife) }
    }

    fun setColorModeEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(colorModeEnabled = enabled) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        updateAndPersist { it.copy(keepScreenAwake = enabled) }
    }

    fun togglePartnerCommander(playerId: Int) {
        updateAndPersist { current ->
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

        val source = CommanderSource(attackerId = attackerId, isPartner = isPartner)
        var appliedDelta = 0

        updateAndPersist { current ->
            val target = current.players.firstOrNull { it.id == targetPlayerId } ?: return@updateAndPersist current
            val previous = target.commanderDamageReceived[source] ?: 0
            val updated = (previous + delta).coerceAtLeast(0)
            appliedDelta = updated - previous
            if (appliedDelta == 0) return@updateAndPersist current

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

            val nextPendingDelta = (current.pendingCommanderDeltas[source] ?: 0) + appliedDelta
            val updatedPendingDeltas = current.pendingCommanderDeltas.toMutableMap().apply {
                if (nextPendingDelta == 0) {
                    remove(source)
                } else {
                    put(source, nextPendingDelta)
                }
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
                },
                pendingCommanderDeltas = updatedPendingDeltas,
                firstPlayerId = null,
            )
        }

        if (appliedDelta != 0) {
            pendingCmdClearJobs[source]?.cancel()
            if (pendingDeltaClearDelayMs > 0L) {
                pendingCmdClearJobs[source] = viewModelScope.launch {
                    delay(pendingDeltaClearDelayMs)
                    clearPendingCommanderDelta(source)
                }
            }
        }
    }

    fun setPlayerCount(playerCount: Int) {
        if (playerCount !in TableLayouts.supportedPlayerCounts) return
        cancelAllPendingJobs()

        updateAndPersist { current ->
            val newLayout = TableLayouts.defaultFor(playerCount)
            val newConfig = current.config.copy(
                playerCount = playerCount,
                layoutId = newLayout.id,
            )
            current.copy(
                config = newConfig,
                players = GameState.createInitialPlayers(playerCount, newConfig.startingLife),
                commanderDamageTargetId = null,
                pendingCommanderDeltas = emptyMap(),
                firstPlayerId = null,
            )
        }
    }

    fun setLayout(layoutId: String) {
        val layout = TableLayouts.findById(layoutId) ?: return
        updateAndPersist { current ->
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

        updateAndPersist { current ->
            val newConfig = current.config.copy(startingLife = startingLife)
            current.copy(
                config = newConfig,
                players = GameState.createInitialPlayers(newConfig.playerCount, startingLife),
                commanderDamageTargetId = null,
                pendingCommanderDeltas = emptyMap(),
                firstPlayerId = null,
            )
        }
    }

    fun resetGame() {
        cancelAllPendingJobs()
        updateAndPersist { current ->
            current.copy(
                players = GameState.createInitialPlayers(
                    count = current.config.playerCount,
                    startingLife = current.config.startingLife,
                ),
                isMenuOpen = false,
                commanderDamageTargetId = null,
                pendingCommanderDeltas = emptyMap(),
                firstPlayerId = null,
            )
        }
    }

    fun setMenuOpen(open: Boolean) {
        _state.update { it.copy(isMenuOpen = open) }
    }

    private fun cancelAllPendingCommanderJobs() {
        pendingCmdClearJobs.values.forEach { it.cancel() }
        pendingCmdClearJobs.clear()
    }

    private fun cancelAllPendingJobs() {
        pendingClearJobs.values.forEach { it.cancel() }
        pendingClearJobs.clear()
        cancelAllPendingCommanderJobs()
    }

    class Factory(private val store: GameStateStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(store = store) as T
        }
    }

    companion object {
        const val DEFAULT_PENDING_DELTA_CLEAR_MS = 2_500L
    }
}
