package com.chupotle.inkstone.model

enum class SeatRotation(val degrees: Float) {
    DEG_0(0f),
    DEG_90(90f),
    DEG_180(180f),
    DEG_270(270f),
}

/**
 * Normalized bounding rectangle and orientation for a single player's zone on the table.
 * Coordinates are fractions in [0f, 1f] of the board's width and height.
 */
data class SeatPlacement(
    val seatIndex: Int,
    val leftFraction: Float,
    val topFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val rotation: SeatRotation,
)

data class TableLayout(
    val id: String,
    val name: String,
    val playerCount: Int,
    val seats: List<SeatPlacement>,
    val hubCenterX: Float = 0.5f,
    val hubCenterY: Float = 0.5f,
) {
    /**
     * Returns true when the center hub button sits along the middle of [seat]'s rotated top edge
     * (facing the center of the table) rather than at a corner or away from the seat.
     */
    fun hubOverlapsSeatTopCenter(seat: SeatPlacement): Boolean {
        if (seat.widthFraction <= 0f || seat.heightFraction <= 0f) return false
        val relX = (hubCenterX - seat.leftFraction) / seat.widthFraction
        val relY = (hubCenterY - seat.topFraction) / seat.heightFraction
        val (localU, localV) = when (seat.rotation) {
            SeatRotation.DEG_0 -> relX to relY
            SeatRotation.DEG_180 -> (1f - relX) to (1f - relY)
            SeatRotation.DEG_90 -> relY to (1f - relX)
            SeatRotation.DEG_270 -> (1f - relY) to relX
        }
        return kotlin.math.abs(localV) < 0.05f && localU in 0.20f..0.80f
    }
}

object TableLayouts {
    val supportedPlayerCounts: List<Int> = listOf(2, 3, 4, 5, 6)

    private const val THIRD = 1f / 3f

    val all: List<TableLayout> = listOf(
        // 2 Players
        TableLayout(
            id = "2p_facing",
            name = "Facing",
            playerCount = 2,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 1f, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(1, 0f, 0.5f, 1f, 0.5f, SeatRotation.DEG_0),
            ),
        ),
        TableLayout(
            id = "2p_side",
            name = "Side by Side",
            playerCount = 2,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 1f, SeatRotation.DEG_90),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 1f, SeatRotation.DEG_270),
            ),
        ),

        // 3 Players
        TableLayout(
            id = "3p_sides_bottom",
            name = "Sides + Head",
            playerCount = 3,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 0.62f, SeatRotation.DEG_90),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 0.62f, SeatRotation.DEG_270),
                SeatPlacement(2, 0f, 0.62f, 1f, 0.38f, SeatRotation.DEG_0),
            ),
            hubCenterX = 0.5f,
            hubCenterY = 0.62f,
        ),
        TableLayout(
            id = "3p_top_bottom",
            name = "Two Top + One Bottom",
            playerCount = 3,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(2, 0f, 0.5f, 1f, 0.5f, SeatRotation.DEG_0),
            ),
        ),

        // 4 Players
        TableLayout(
            id = "4p_sides",
            name = "Facing Sides",
            playerCount = 4,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 0.5f, SeatRotation.DEG_90),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 0.5f, SeatRotation.DEG_270),
                SeatPlacement(2, 0f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_90),
                SeatPlacement(3, 0.5f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_270),
            ),
        ),
        TableLayout(
            id = "4p_facing",
            name = "Top & Bottom",
            playerCount = 4,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(2, 0f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_0),
                SeatPlacement(3, 0.5f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_0),
            ),
        ),
        TableLayout(
            id = "4p_around",
            name = "Around the Table",
            playerCount = 4,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 1f, 0.28f, SeatRotation.DEG_180),
                SeatPlacement(1, 0f, 0.28f, 0.5f, 0.44f, SeatRotation.DEG_90),
                SeatPlacement(2, 0.5f, 0.28f, 0.5f, 0.44f, SeatRotation.DEG_270),
                SeatPlacement(3, 0f, 0.72f, 1f, 0.28f, SeatRotation.DEG_0),
            ),
        ),

        // 5 Players
        TableLayout(
            id = "5p_sides_bottom",
            name = "Sides + Head",
            playerCount = 5,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, 0.36f, SeatRotation.DEG_90),
                SeatPlacement(1, 0.5f, 0f, 0.5f, 0.36f, SeatRotation.DEG_270),
                SeatPlacement(2, 0f, 0.36f, 0.5f, 0.36f, SeatRotation.DEG_90),
                SeatPlacement(3, 0.5f, 0.36f, 0.5f, 0.36f, SeatRotation.DEG_270),
                SeatPlacement(4, 0f, 0.72f, 1f, 0.28f, SeatRotation.DEG_0),
            ),
            hubCenterX = 0.5f,
            hubCenterY = 0.36f,
        ),
        TableLayout(
            id = "5p_three_two",
            name = "Three Top + Two Bottom",
            playerCount = 5,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(1, THIRD, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(2, 2f * THIRD, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(3, 0f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_0),
                SeatPlacement(4, 0.5f, 0.5f, 0.5f, 0.5f, SeatRotation.DEG_0),
            ),
        ),

        // 6 Players
        TableLayout(
            id = "6p_sides",
            name = "Facing Sides",
            playerCount = 6,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, 0.5f, THIRD, SeatRotation.DEG_90),
                SeatPlacement(1, 0.5f, 0f, 0.5f, THIRD, SeatRotation.DEG_270),
                SeatPlacement(2, 0f, THIRD, 0.5f, THIRD, SeatRotation.DEG_90),
                SeatPlacement(3, 0.5f, THIRD, 0.5f, THIRD, SeatRotation.DEG_270),
                SeatPlacement(4, 0f, 2f * THIRD, 0.5f, THIRD, SeatRotation.DEG_90),
                SeatPlacement(5, 0.5f, 2f * THIRD, 0.5f, THIRD, SeatRotation.DEG_270),
            ),
        ),
        TableLayout(
            id = "6p_facing",
            name = "Three Top + Three Bottom",
            playerCount = 6,
            seats = listOf(
                SeatPlacement(0, 0f, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(1, THIRD, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(2, 2f * THIRD, 0f, THIRD, 0.5f, SeatRotation.DEG_180),
                SeatPlacement(3, 0f, 0.5f, THIRD, 0.5f, SeatRotation.DEG_0),
                SeatPlacement(4, THIRD, 0.5f, THIRD, 0.5f, SeatRotation.DEG_0),
                SeatPlacement(5, 2f * THIRD, 0.5f, THIRD, 0.5f, SeatRotation.DEG_0),
            ),
        ),
    )

    fun forPlayerCount(playerCount: Int): List<TableLayout> =
        all.filter { it.playerCount == playerCount }

    fun defaultFor(playerCount: Int): TableLayout =
        forPlayerCount(playerCount).firstOrNull()
            ?: error("Unsupported player count: $playerCount")

    fun findById(id: String): TableLayout? = all.firstOrNull { it.id == id }
}
