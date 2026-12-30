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
        val players = mapOf(
            1 to listOf(placement(1, null, 1)),
            2 to listOf(placement(1, 10, 2), placement(2, null, 2)),
        ).thumbnailPlayers()

        assertEquals(1, players.size)
    }

    @Test
    fun `thumbnail keeps who is a guest`() {
        val players = mapOf(
            1 to listOf(placement(1, 10, 1), placement(2, 20, 1).copy(isGuest = true)),
        ).thumbnailPlayers()

        assertEquals(listOf(false, true), players.map { it.isGuest })
    }

    @Test
    fun `thumbnail is empty when nothing is assigned`() {
        assertTrue(mapOf(1 to listOf(placement(1, null, 1))).thumbnailPlayers().isEmpty())
    }

    @Test
    fun `평균은 0쿼터 선수를 빼고 최소에는 넣는다`() {
        assertEquals(ParticipationStats(average = 3.0, min = 0, max = 4), participationStats(listOf(4, 3, 2, 0, 0)))
    }

    @Test
    fun `아무도 뛰지 않았으면 모두 0이다`() {
        assertEquals(ParticipationStats(average = 0.0, min = 0, max = 0), participationStats(listOf(0, 0)))
        assertEquals(ParticipationStats(average = 0.0, min = 0, max = 0), participationStats(emptyList()))
    }
}
