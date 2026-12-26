package com.chupotle.inkstone.state

import android.content.Context
import com.chupotle.inkstone.model.CommanderSource
import com.chupotle.inkstone.model.GameConfig
import com.chupotle.inkstone.model.GameState
import com.chupotle.inkstone.model.PlayerState
import com.chupotle.inkstone.model.TableLayouts

interface GameStateStore {
    fun load(): GameState?
    fun save(state: GameState)
}

/**
 * Compact, dependency-free key/value codec for persisting [GameState].
 * Transient UI state (open menus, pending life deltas, active commander-damage overlay)
 * is intentionally omitted so the app always resumes cleanly on the main board.
 */
object GameStateCodec {
    private const val VERSION = "v1"

    fun encode(state: GameState): String {
        val sb = StringBuilder()
        sb.appendLine("version=$VERSION")
        sb.appendLine("playerCount=${state.config.playerCount}")
        sb.appendLine("startingLife=${state.config.startingLife}")
        sb.appendLine("layoutId=${state.config.layoutId}")
        sb.appendLine("linkCmdToLife=${state.linkCommanderDamageToLife}")
        sb.appendLine("firstPlayerId=${state.firstPlayerId ?: -1}")
        sb.appendLine("colorModeEnabled=${state.colorModeEnabled}")
        sb.appendLine("keepScreenAwake=${state.keepScreenAwake}")

        state.players.forEach { player ->
            val cmdEncoded = player.commanderDamageReceived.entries
                .filter { it.value > 0 }
                .joinToString(";") { (src, dmg) ->
                    "${src.attackerId}:${if (src.isPartner) 1 else 0}=$dmg"
                }
            sb.appendLine(
                "player.${player.id}=${player.lifeTotal}|${if (player.hasPartnerCommander) 1 else 0}|$cmdEncoded"
            )
        }
        return sb.toString()
    }

    fun decode(raw: String): GameState? {
        if (raw.isBlank()) return null
        val entries = raw.lineSequence()
            .mapNotNull { line ->
                val idx = line.indexOf('=')
                if (idx <= 0) null else line.substring(0, idx) to line.substring(idx + 1)
            }
            .toMap()

        if (entries["version"] != VERSION) return null

        val playerCount = entries["playerCount"]?.toIntOrNull()
            ?.takeIf { it in TableLayouts.supportedPlayerCounts } ?: return null
        val startingLife = entries["startingLife"]?.toIntOrNull()
            ?.takeIf { it > 0 } ?: return null
        val savedLayoutId = entries["layoutId"]
        val layout = savedLayoutId?.let { TableLayouts.findById(it) }
            ?.takeIf { it.playerCount == playerCount }
            ?: TableLayouts.defaultFor(playerCount)
        val linkCmd = entries["linkCmdToLife"]?.toBooleanStrictOrNull() ?: true
        val firstPlayerId = entries["firstPlayerId"]?.toIntOrNull()
            ?.takeIf { it in 0 until playerCount }
        val colorModeEnabled = entries["colorModeEnabled"]?.toBooleanStrictOrNull() ?: false
        val keepScreenAwake = entries["keepScreenAwake"]?.toBooleanStrictOrNull() ?: true

        val players = (0 until playerCount).map { id ->
            val encoded = entries["player.$id"]
            if (encoded == null) {
                PlayerState(id = id, name = "Player ${id + 1}", lifeTotal = startingLife)
            } else {
                val parts = encoded.split("|", limit = 3)
                val life = parts.getOrNull(0)?.toIntOrNull() ?: startingLife
                val hasPartner = parts.getOrNull(1) == "1"
                val cmdMap = parseCommanderDamage(parts.getOrNull(2).orEmpty(), playerCount)
                PlayerState(
                    id = id,
                    name = "Player ${id + 1}",
                    lifeTotal = life,
                    hasPartnerCommander = hasPartner,
                    commanderDamageReceived = cmdMap,
                )
            }
        }

        return GameState(
            config = GameConfig(
                playerCount = playerCount,
                startingLife = startingLife,
                layoutId = layout.id,
            ),
            players = players,
            linkCommanderDamageToLife = linkCmd,
            firstPlayerId = firstPlayerId,
            colorModeEnabled = colorModeEnabled,
            keepScreenAwake = keepScreenAwake,
        )
    }

    private fun parseCommanderDamage(raw: String, playerCount: Int): Map<CommanderSource, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = mutableMapOf<CommanderSource, Int>()
        raw.split(";").forEach { token ->
            val eqIdx = token.indexOf('=')
            val colonIdx = token.indexOf(':')
            if (eqIdx > colonIdx && colonIdx > 0) {
                val attackerId = token.substring(0, colonIdx).toIntOrNull()
                val isPartner = token.substring(colonIdx + 1, eqIdx) == "1"
                val dmg = token.substring(eqIdx + 1).toIntOrNull()
                if (attackerId != null && attackerId in 0 until playerCount && dmg != null && dmg > 0) {
                    result[CommanderSource(attackerId, isPartner)] = dmg
                }
            }
        }
        return result
    }
}

class SharedPreferencesGameStateStore(context: Context) : GameStateStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): GameState? {
        val raw = prefs.getString(KEY_STATE, null) ?: return null
        return GameStateCodec.decode(raw)
    }

    override fun save(state: GameState) {
        prefs.edit().putString(KEY_STATE, GameStateCodec.encode(state)).apply()
    }

    companion object {
        private const val PREFS_NAME = "inkstone_game_prefs"
        private const val KEY_STATE = "game_state_v1"
    }
}
