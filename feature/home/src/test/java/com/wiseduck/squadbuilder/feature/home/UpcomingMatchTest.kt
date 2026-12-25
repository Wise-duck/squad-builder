package com.wiseduck.squadbuilder.feature.home

import com.wiseduck.squadbuilder.core.model.MatchInfo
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

    private fun candidate(id: Int, at: Long?, opponent: String? = null) =
        UpcomingCandidate(1, "FC", id, "L$id", at?.let { MatchInfo(matchAtMillis = it, opponent = opponent) })

    @Test
    fun `picks the nearest match from today, keeping matches earlier today`() {
        val picked = pickUpcomingMatch(
            listOf(
                candidate(1, millis("2026-12-19", 8)), // 지난 경기
                candidate(2, millis("2026-12-27", 8)),
                candidate(3, millis("2026-12-20", 7), opponent = "강남"), // 오늘 이른 아침
                candidate(4, null),
            ),
            today,
            seoul,
        )
        assertEquals(3, picked?.formationId)
        assertEquals("강남", picked?.opponent)
    }

    @Test
    fun `returns null when there is no future match`() {
        assertNull(pickUpcomingMatch(listOf(candidate(1, millis("2026-12-19", 8)), candidate(2, null)), today, seoul))
    }

    @Test
    fun `ties go to the older lineup`() {
        val at = millis("2026-12-21", 8)
        assertEquals(5, pickUpcomingMatch(listOf(candidate(9, at), candidate(5, at)), today, seoul)?.formationId)
    }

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
