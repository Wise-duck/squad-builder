package com.wiseduck.squadbuilder.feature.home

import com.wiseduck.squadbuilder.core.model.Placement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class UpcomingMatchTest {
    private val seoul = ZoneId.of("Asia/Seoul")
    private val today = LocalDate.of(2026, 12, 20)

    private fun millis(date: String, hour: Int) = LocalDate.parse(date).atTime(hour, 0).atZone(seoul).toInstant().toEpochMilli()

    @Test
    fun `days until uses local calendar days`() {
        assertEquals(0L, daysUntil(millis("2026-12-20", 23), today, seoul))
        assertEquals(1L, daysUntil(millis("2026-12-21", 0), today, seoul))
        assertEquals(7L, daysUntil(millis("2026-12-27", 8), today, seoul))
    }

    @Test
    fun `counts assigned players per quarter and finds the next incomplete quarter`() {
        val placements = (1..11).map { placement(quarter = 1, playerId = it) } +
            (1..11).map { placement(quarter = 2, playerId = it) } +
            listOf(placement(quarter = 3, playerId = 1), placement(quarter = 3, playerId = null))
        val counts = assignedCountsByQuarter(placements)
        assertEquals(listOf(11, 11, 1, 0), counts)
        assertEquals(3, nextIncompleteQuarter(counts))
        assertNull(nextIncompleteQuarter(listOf(11, 11, 11, 11)))
    }

    private fun placement(quarter: Int, playerId: Int?) =
        Placement(
            slotId = 0,
            playerId = playerId,
            playerName = "",
            playerPosition = "",
            playerBackNumber = "",
            quarter = quarter,
            coordX = 0f,
            coordY = 0f,
        )
}
