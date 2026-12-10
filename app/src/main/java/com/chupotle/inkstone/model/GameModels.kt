package com.chupotle.inkstone.model

enum class StartingLifePreset(val value: Int, val label: String) {
    STANDARD_20(20, "20"),
    BRAWL_25(25, "25"),
    TWO_HEADED_30(30, "30"),
    COMMANDER_40(40, "40"),
}

data class PlayerState(
    val id: Int,
    val name: String,
    val lifeTotal: Int,
    val pendingDelta: Int = 0,
    val commanderDamageReceived: Map<Int, Int> = emptyMap(),
    val poisonCounters: Int = 0,
    val commanderTax: Int = 0,
    val energyCounters: Int = 0,
    val isMonarch: Boolean = false,
) {
    val totalCommanderDamageMax: Int
        get() = commanderDamageReceived.values.maxOrNull() ?: 0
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
) {
    val activeLayout: TableLayout
        get() = TableLayouts.findById(config.layoutId) ?: TableLayouts.defaultFor(config.playerCount)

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
