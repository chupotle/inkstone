package com.chupotle.inkstone.model

enum class StartingLifePreset(val value: Int, val label: String) {
    STANDARD_20(20, "20"),
    BRAWL_25(25, "25"),
    TWO_HEADED_30(30, "30"),
    COMMANDER_40(40, "40"),
}

data class CommanderSource(
    val attackerId: Int,
    val isPartner: Boolean = false,
)

data class PlayerState(
    val id: Int,
    val name: String,
    val lifeTotal: Int,
    val pendingDelta: Int = 0,
    val commanderDamageReceived: Map<CommanderSource, Int> = emptyMap(),
    val hasPartnerCommander: Boolean = false,
    val poisonCounters: Int = 0,
    val commanderTax: Int = 0,
    val energyCounters: Int = 0,
    val isMonarch: Boolean = false,
) {
    fun commanderDamageFrom(attackerId: Int, isPartner: Boolean = false): Int =
        commanderDamageReceived[CommanderSource(attackerId, isPartner)] ?: 0

    val totalCommanderDamageMax: Int
        get() = commanderDamageReceived.values.maxOrNull() ?: 0

    val hasLethalCommanderDamage: Boolean
        get() = totalCommanderDamageMax >= LETHAL_COMMANDER_DAMAGE

    val isLethalLife: Boolean
        get() = lifeTotal <= 0

    val isLethal: Boolean
        get() = isLethalLife || hasLethalCommanderDamage

    companion object {
        const val LETHAL_COMMANDER_DAMAGE = 21
    }
}

data class GameConfig(
    val playerCount: Int = 4,
    val startingLife: Int = StartingLifePreset.COMMANDER_40.value,
    val layoutId: String = TableLayouts.defaultFor(4).id,
)

data class GameState(
    val config: GameConfig = GameConfig(),
    val players: List<PlayerState> = createInitialPlayers(
        count = GameConfig().playerCount,
        startingLife = GameConfig().startingLife,
    ),
    val isMenuOpen: Boolean = false,
    val commanderDamageTargetId: Int? = null,
    val pendingCommanderDeltas: Map<CommanderSource, Int> = emptyMap(),
    val linkCommanderDamageToLife: Boolean = true,
    val firstPlayerId: Int? = null,
    val colorModeEnabled: Boolean = false,
    val keepScreenAwake: Boolean = true,
) {
    val activeLayout: TableLayout
        get() = TableLayouts.findById(config.layoutId) ?: TableLayouts.defaultFor(config.playerCount)

    val commanderDamageTarget: PlayerState?
        get() = commanderDamageTargetId?.let { id -> players.firstOrNull { it.id == id } }

    /**
     * True once any player has moved off starting life, received commander damage,
     * or enabled partner tracking—used to guard destructive menu changes.
     */
    val hasActiveGameProgress: Boolean
        get() = players.any {
            it.lifeTotal != config.startingLife ||
                it.commanderDamageReceived.isNotEmpty() ||
                it.hasPartnerCommander
        }

    companion object {
        fun createInitialPlayers(count: Int, startingLife: Int): List<PlayerState> {
            return (0 until count).map { index ->
                PlayerState(
                    id = index,
                    name = "Player ${index + 1}",
                    lifeTotal = startingLife,
                )
            }
        }
    }
}
