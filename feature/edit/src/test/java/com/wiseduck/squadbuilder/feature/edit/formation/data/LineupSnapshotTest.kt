package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.toPersistentList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LineupSnapshotTest {
    private val blank = (1..4).associateWith { createDefaultPlayers(it).toPersistentList() }
    private val player = TeamPlayer(id = 7, teamId = 1, name = "손손", backNumber = 7, position = "FW")
    private val filled = blank + (1 to blank.getValue(1).withPlayerInSlot(10, player))

    private fun snapshot(
        placements: Map<Int, List<Placement>> = filled,
        referees: Map<Int, String> = mapOf(1 to "장건우"),
        name: String = "레전드",
        matchInfo: MatchInfo? = MatchInfo(matchAtMillis = 1L, place = "탄천"),
    ) = lineupSnapshot(placements, referees, name, matchInfo)

    @Test
    fun `a new lineup nobody touched equals the empty snapshot`() {
        assertEquals(LineupSnapshot(), lineupSnapshot(blank, emptyMap(), "", null))
        assertEquals(LineupSnapshot(), lineupSnapshot(emptyMap(), mapOf(1 to " "), " ", MatchInfo(place = "")))
    }

    @Test
    fun `each kind of edit is a change`() {
        val moved = filled + (1 to filled.getValue(1).map { it.copy(coordX = it.coordX + 0.1f) })

        assertNotEquals(snapshot(), snapshot(placements = blank))
        assertNotEquals(snapshot(), snapshot(placements = moved))
        assertNotEquals(snapshot(), snapshot(referees = emptyMap()))
        assertNotEquals(snapshot(), snapshot(name = "새 이름"))
        assertNotEquals(snapshot(), snapshot(matchInfo = MatchInfo(place = "탄천")))
    }

    @Test
    fun `undoing an edit and moving empty slots are not changes`() {
        val undone = filled.mapValues { (_, placements) -> placements.reversed() }
        val emptySlotMoved = filled + (2 to filled.getValue(2).map { it.copy(coordY = 0.5f) })

        assertEquals(snapshot(), snapshot(placements = undone))
        assertEquals(snapshot(), snapshot(placements = emptySlotMoved))
        assertEquals(snapshot(), snapshot(name = " 레전드 "))
    }
}
