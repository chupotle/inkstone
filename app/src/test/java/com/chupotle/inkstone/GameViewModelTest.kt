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
}
