package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuarterParticipationTest {
    private fun placement(slotId: Int, playerId: Int?, quarter: Int) = Placement(
        slotId = slotId,
        playerId = playerId,
        playerName = "P$playerId",
        playerPosition = "CM",
        playerBackNumber = playerId?.toString() ?: "+",
        quarter = quarter,
        coordX = 0.5f,
        coordY = 0.5f,
    )

    @Test
    fun `collects quarters per player across all quarters`() {
        val result = playedQuartersByPlayer(
            mapOf(
                1 to listOf(placement(1, 10, 1), placement(2, 20, 1)),
                2 to listOf(placement(1, 10, 2)),
                4 to listOf(placement(3, 10, 4), placement(2, 20, 4)),
            ),
        )

        assertEquals(setOf(1, 2, 4), result[10])
        assertEquals(setOf(1, 4), result[20])
    }

    @Test
    fun `ignores empty slots`() {
        val result = playedQuartersByPlayer(
            mapOf(1 to listOf(placement(1, null, 1), placement(2, 30, 1))),
        )

        assertEquals(setOf(30), result.keys)
    }

    @Test
    fun `returns empty map when nothing is assigned`() {
        assertTrue(playedQuartersByPlayer(emptyMap()).isEmpty())
    }

    @Test
    fun `thumbnail uses the first quarter with players`() {
        val points = mapOf(
            1 to listOf(placement(1, null, 1)),
            2 to listOf(placement(1, 10, 2), placement(2, null, 2)),
        ).thumbnailPoints()

        assertEquals(1, points.size)
    }

    @Test
    fun `thumbnail is empty when nothing is assigned`() {
        assertTrue(mapOf(1 to listOf(placement(1, null, 1))).thumbnailPoints().isEmpty())
    }
}
