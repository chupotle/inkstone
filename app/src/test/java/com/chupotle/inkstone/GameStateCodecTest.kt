package com.chupotle.inkstone

import com.chupotle.inkstone.model.CommanderSource
import com.chupotle.inkstone.model.GameConfig
import com.chupotle.inkstone.model.GameState
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.state.GameStateCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateCodecTest {

    @Test
    fun roundTripPreservesConfigPlayersCommanderDamagePartnersAndFirstPlayer() {
        val original = GameState(
            config = GameConfig(
                playerCount = 5,
                startingLife = 40,
                layoutId = "5p_three_two",
            ),
            players = listOf(
                PlayerState(
                    id = 0,
                    name = "Player 1",
                    lifeTotal = 27,
                    pendingDelta = -4, // transient; should not be restored
                    commanderDamageReceived = mapOf(
                        CommanderSource(attackerId = 1, isPartner = false) to 9,
                        CommanderSource(attackerId = 2, isPartner = true) to 21,
                    ),
                ),
                PlayerState(id = 1, name = "Player 2", lifeTotal = 42),
                PlayerState(id = 2, name = "Player 3", lifeTotal = -3, hasPartnerCommander = true),
                PlayerState(id = 3, name = "Player 4", lifeTotal = 14),
                PlayerState(id = 4, name = "Player 5", lifeTotal = 40),
            ),
            isMenuOpen = true, // transient
            commanderDamageTargetId = 0, // transient
            linkCommanderDamageToLife = false,
            firstPlayerId = 3,
            colorModeEnabled = true,
            keepScreenAwake = false,
        )

        val encoded = GameStateCodec.encode(original)
        val decoded = GameStateCodec.decode(encoded)!!

        assertEquals(5, decoded.config.playerCount)
        assertEquals(40, decoded.config.startingLife)
        assertEquals("5p_three_two", decoded.config.layoutId)
        assertFalse(decoded.linkCommanderDamageToLife)
        assertEquals(3, decoded.firstPlayerId)
        assertTrue(decoded.colorModeEnabled)
        assertFalse(decoded.keepScreenAwake)

        // Transient fields reset cleanly
        assertFalse(decoded.isMenuOpen)
        assertNull(decoded.commanderDamageTargetId)
        assertEquals(0, decoded.players[0].pendingDelta)

        // Player details preserved
        assertEquals(27, decoded.players[0].lifeTotal)
        assertEquals(9, decoded.players[0].commanderDamageFrom(1, isPartner = false))
        assertEquals(21, decoded.players[0].commanderDamageFrom(2, isPartner = true))
        assertTrue(decoded.players[0].hasLethalCommanderDamage)
        assertEquals(-3, decoded.players[2].lifeTotal)
        assertTrue(decoded.players[2].isLethalLife)
        assertTrue(decoded.players[2].hasPartnerCommander)
    }

    @Test
    fun decodeRejectsBlankOrInvalidPayloadsAndFallsBackForUnknownLayout() {
        assertNull(GameStateCodec.decode(""))
        assertNull(GameStateCodec.decode("version=v999\nplayerCount=4\nstartingLife=40"))
        assertNull(GameStateCodec.decode("version=v1\nplayerCount=99\nstartingLife=40"))

        val fallback = GameStateCodec.decode(
            "version=v1\nplayerCount=4\nstartingLife=30\nlayoutId=removed_layout"
        )!!
        assertEquals(4, fallback.config.playerCount)
        assertEquals(30, fallback.config.startingLife)
        assertEquals("4p_sides", fallback.config.layoutId)
        assertTrue(fallback.keepScreenAwake)
    }
}
