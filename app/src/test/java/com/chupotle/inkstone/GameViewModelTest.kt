package com.chupotle.inkstone

import com.chupotle.inkstone.state.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    @Test
    fun defaultStateIsFourPlayerCommander() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        val state = vm.state.value

        assertEquals(4, state.config.playerCount)
        assertEquals(40, state.config.startingLife)
        assertEquals(4, state.players.size)
        assertTrue(state.players.all { it.lifeTotal == 40 })
        assertFalse(state.isMenuOpen)
    }

    @Test
    fun adjustLifeUpdatesTotalAndAccumulatesPendingDelta() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)

        vm.adjustLife(playerId = 1, delta = -1)
        vm.adjustLife(playerId = 1, delta = -5)
        vm.adjustLife(playerId = 1, delta = 2)

        val player1 = vm.state.value.players[1]
        assertEquals(36, player1.lifeTotal)
        assertEquals(-4, player1.pendingDelta)

        vm.clearPendingDelta(playerId = 1)
        assertEquals(0, vm.state.value.players[1].pendingDelta)
    }

    @Test
    fun changingPlayerCountUpdatesLayoutAndResetsPlayers() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.adjustLife(playerId = 0, delta = -10)

        vm.setPlayerCount(6)
        val state = vm.state.value

        assertEquals(6, state.config.playerCount)
        assertEquals(6, state.players.size)
        assertEquals(6, state.activeLayout.playerCount)
        assertTrue(state.players.all { it.lifeTotal == 40 })
    }

    @Test
    fun resetGameRestoresStartingLifeAndClosesMenu() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.adjustLife(playerId = 0, delta = -12)
        vm.setMenuOpen(true)

        vm.resetGame()
        val state = vm.state.value

        assertEquals(40, state.players[0].lifeTotal)
        assertEquals(0, state.players[0].pendingDelta)
        assertFalse(state.isMenuOpen)
    }

    @Test
    fun commanderDamageAutoDeductsLifeAndClampsAtZero() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.openCommanderDamage(targetPlayerId = 0)
        assertEquals(0, vm.state.value.commanderDamageTargetId)

        // Deal 7 commander damage from player 1 -> life drops from 40 to 33
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, delta = 7)
        var target = vm.state.value.players[0]
        assertEquals(7, target.commanderDamageFrom(1))
        assertEquals(33, target.lifeTotal)

        // Subtracting 10 clamps commander damage at 0 and only restores the 7 actually removed
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, delta = -10)
        target = vm.state.value.players[0]
        assertEquals(0, target.commanderDamageFrom(1))
        assertEquals(40, target.lifeTotal)
        assertTrue(target.commanderDamageReceived.isEmpty())
    }

    @Test
    fun unlinkedCommanderDamageDoesNotChangeLifeAndTracksPartnersIndependently() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.toggleLinkCommanderDamageToLife()
        vm.togglePartnerCommander(playerId = 2)

        assertTrue(vm.state.value.players[2].hasPartnerCommander)

        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 2, isPartner = false, delta = 15)
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 2, isPartner = true, delta = 21)

        val target = vm.state.value.players[0]
        assertEquals(40, target.lifeTotal)
        assertEquals(15, target.commanderDamageFrom(2, isPartner = false))
        assertEquals(21, target.commanderDamageFrom(2, isPartner = true))
        assertTrue(target.hasLethalCommanderDamage)

        vm.closeCommanderDamage()
        assertEquals(null, vm.state.value.commanderDamageTargetId)
    }

    @Test
    fun pickFirstPlayerSetsAndClearsOnFirstLifeAdjustment() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.setMenuOpen(true)

        vm.pickFirstPlayer(selectedId = 2)
        assertEquals(2, vm.state.value.firstPlayerId)
        assertFalse(vm.state.value.isMenuOpen)

        vm.adjustLife(playerId = 0, delta = -1)
        assertEquals(null, vm.state.value.firstPlayerId)
    }

    @Test
    fun lethalFlagsTriggerAtZeroLifeOrTwentyOneCommanderDamageWithoutBlockingEdits() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        vm.adjustLife(playerId = 0, delta = -40)

        assertTrue(vm.state.value.players[0].isLethalLife)
        assertTrue(vm.state.value.players[0].isLethal)

        // Still editable for Platinum Angel / undo
        vm.adjustLife(playerId = 0, delta = 5)
        assertEquals(5, vm.state.value.players[0].lifeTotal)
        assertFalse(vm.state.value.players[0].isLethal)
    }

    @Test
    fun viewModelPersistsAndRestoresAcrossRestarts() {
        val fakeStore = object : com.chupotle.inkstone.state.GameStateStore {
            var saved: com.chupotle.inkstone.model.GameState? = null
            override fun load(): com.chupotle.inkstone.model.GameState? = saved
            override fun save(state: com.chupotle.inkstone.model.GameState) {
                saved = state
            }
        }

        val vm1 = GameViewModel(store = fakeStore, pendingDeltaClearDelayMs = 0L)
        assertFalse(vm1.state.value.colorModeEnabled)
        assertTrue(vm1.state.value.keepScreenAwake)
        vm1.setColorModeEnabled(true)
        vm1.setKeepScreenAwake(false)
        vm1.setPlayerCount(3)
        vm1.adjustLife(playerId = 1, delta = -12)
        vm1.adjustCommanderDamage(targetPlayerId = 2, attackerId = 0, delta = 8)

        // Simulate app restart with a fresh ViewModel backed by the same store
        val vm2 = GameViewModel(store = fakeStore, pendingDeltaClearDelayMs = 0L)
        val restored = vm2.state.value
        assertTrue(restored.colorModeEnabled)
        assertFalse(restored.keepScreenAwake)
        assertEquals(3, restored.config.playerCount)
        assertEquals(28, restored.players[1].lifeTotal)
        assertEquals(8, restored.players[2].commanderDamageFrom(0))
        assertEquals(32, restored.players[2].lifeTotal)

        // Resetting the game keeps the display and sleep preferences
        vm2.resetGame()
        assertTrue(vm2.state.value.colorModeEnabled)
        assertFalse(vm2.state.value.keepScreenAwake)
    }

    @Test
    fun hasActiveGameProgressTracksLifeCommanderDamageAndPartners() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        assertFalse(vm.state.value.hasActiveGameProgress)

        // Life change marks progress
        vm.adjustLife(playerId = 0, delta = -1)
        assertTrue(vm.state.value.hasActiveGameProgress)

        // Returning to starting life clears progress
        vm.adjustLife(playerId = 0, delta = 1)
        assertFalse(vm.state.value.hasActiveGameProgress)

        // Unlinked commander damage marks progress even if life stays at starting life
        vm.toggleLinkCommanderDamageToLife()
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, delta = 3)
        assertTrue(vm.state.value.hasActiveGameProgress)

        vm.resetGame()
        assertFalse(vm.state.value.hasActiveGameProgress)

        // Enabling a partner commander marks progress
        vm.togglePartnerCommander(playerId = 2)
        assertTrue(vm.state.value.hasActiveGameProgress)
    }

    @Test
    fun pendingCommanderDeltasAccumulateCancelAtZeroAndClearOnClose() {
        val vm = GameViewModel(pendingDeltaClearDelayMs = 0L)
        val primary = com.chupotle.inkstone.model.CommanderSource(attackerId = 1, isPartner = false)
        val partner = com.chupotle.inkstone.model.CommanderSource(attackerId = 1, isPartner = true)

        vm.openCommanderDamage(targetPlayerId = 0)
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, isPartner = false, delta = 5)
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, isPartner = false, delta = 2)
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, isPartner = true, delta = 3)

        assertEquals(7, vm.state.value.pendingCommanderDeltas[primary])
        assertEquals(3, vm.state.value.pendingCommanderDeltas[partner])

        // Undoing back to net 0 removes that source's pending delta pill
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, isPartner = true, delta = -3)
        assertFalse(partner in vm.state.value.pendingCommanderDeltas)
        assertEquals(7, vm.state.value.pendingCommanderDeltas[primary])

        // Explicit clear removes the single source
        vm.clearPendingCommanderDelta(primary)
        assertTrue(vm.state.value.pendingCommanderDeltas.isEmpty())

        // Closing commander damage mode clears any remaining pending deltas
        vm.adjustCommanderDamage(targetPlayerId = 0, attackerId = 1, isPartner = false, delta = 4)
        assertEquals(4, vm.state.value.pendingCommanderDeltas[primary])
        vm.closeCommanderDamage()
        assertTrue(vm.state.value.pendingCommanderDeltas.isEmpty())
    }
}
