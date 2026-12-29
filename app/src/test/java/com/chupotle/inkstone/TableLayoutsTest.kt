package com.chupotle.inkstone

import com.chupotle.inkstone.model.TableLayouts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TableLayoutsTest {

    @Test
    fun allSupportedPlayerCountsHaveAtLeastOneLayout() {
        for (count in TableLayouts.supportedPlayerCounts) {
            val layouts = TableLayouts.forPlayerCount(count)
            assertTrue("Expected layouts for $count players", layouts.isNotEmpty())
        }
    }

    @Test
    fun allLayoutsHaveValidUniqueSeatIndicesAndCoverFullBoard() {
        for (layout in TableLayouts.all) {
            assertEquals(
                "Seat count mismatch for ${layout.id}",
                layout.playerCount,
                layout.seats.size,
            )

            val seatIndices = layout.seats.map { it.seatIndex }.sorted()
            assertEquals(
                "Seat indices must be 0 until playerCount for ${layout.id}",
                (0 until layout.playerCount).toList(),
                seatIndices,
            )

            // Verify every seat is within [0, 1] bounds and total area sums to 1.0
            var totalArea = 0f
            for (seat in layout.seats) {
                assertTrue(seat.leftFraction >= 0f)
                assertTrue(seat.topFraction >= 0f)
                assertTrue(seat.widthFraction > 0f)
                assertTrue(seat.heightFraction > 0f)
                assertTrue(seat.leftFraction + seat.widthFraction <= 1.001f)
                assertTrue(seat.topFraction + seat.heightFraction <= 1.001f)
                totalArea += seat.widthFraction * seat.heightFraction
            }
            assertEquals(
                "Total seat area must equal 1.0 for ${layout.id}",
                1.0f,
                totalArea,
                0.002f,
            )

            // Verify pairwise non-overlap
            for (i in layout.seats.indices) {
                for (j in i + 1 until layout.seats.size) {
                    val a = layout.seats[i]
                    val b = layout.seats[j]
                    val overlapX = minOf(a.leftFraction + a.widthFraction, b.leftFraction + b.widthFraction) -
                        maxOf(a.leftFraction, b.leftFraction)
                    val overlapY = minOf(a.topFraction + a.heightFraction, b.topFraction + b.heightFraction) -
                        maxOf(a.topFraction, b.topFraction)
                    assertTrue(
                        "Seats $i and $j overlap in ${layout.id}",
                        overlapX <= 0.001f || overlapY <= 0.001f,
                    )
                }
            }
        }
    }

    @Test
    fun hubOverlapsSeatTopCenterIdentifiesEdgeAdjacentSeatsOnly() {
        fun overlappingSeats(layoutId: String): Set<Int> {
            val layout = TableLayouts.findById(layoutId)!!
            return layout.seats
                .filter { layout.hubOverlapsSeatTopCenter(it) }
                .map { it.seatIndex }
                .toSet()
        }

        // 2P Facing & Side-by-Side: hub sits at both seats' rotated top-center
        assertEquals(setOf(0, 1), overlappingSeats("2p_facing"))
        assertEquals(setOf(0, 1), overlappingSeats("2p_side"))

        // 3P layouts: hub sits at seat 2's top-center, and at corners of seats 0 & 1
        assertEquals(setOf(2), overlappingSeats("3p_sides_bottom"))
        assertEquals(setOf(2), overlappingSeats("3p_top_bottom"))

        // 4P corner-intersection layouts: hub is in seat corners, never top-center
        assertEquals(emptySet<Int>(), overlappingSeats("4p_sides"))
        assertEquals(emptySet<Int>(), overlappingSeats("4p_facing"))

        // 4P Around: hub sits at the top-center of side seats 1 & 2
        assertEquals(setOf(1, 2), overlappingSeats("4p_around"))

        // 6P layouts: hub sits at middle seats' top-center
        assertEquals(setOf(2, 3), overlappingSeats("6p_sides"))
        assertEquals(setOf(1, 4), overlappingSeats("6p_facing"))
    }
}
