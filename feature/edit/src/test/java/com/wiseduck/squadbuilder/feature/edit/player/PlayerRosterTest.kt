package com.wiseduck.squadbuilder.feature.edit.player

import com.wiseduck.squadbuilder.core.model.TeamPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerRosterTest {
    private fun p(id: Int, name: String, number: Int, position: String) =
        TeamPlayer(id = id, teamId = 1, name = name, backNumber = number, position = position)

    private val roster = listOf(
        p(1, "박서준", 1, "GK"),
        p(2, "김도윤", 2, "DF"),
        p(3, "장건우", 10, "MF"),
        p(4, "한유찬", 9, "FW"),
        p(5, "이하준", 4, "DF"),
        p(6, "오태민", 11, "ST"),
    )

    @Test
    fun `filters by name part, exact number and position`() {
        assertEquals(listOf(3), roster.filterRoster("건우", null).map { it.id })
        assertEquals(listOf(1), roster.filterRoster("1", null).map { it.id })
        assertEquals(listOf(2, 5), roster.filterRoster("", "DF").map { it.id })
        assertEquals(emptyList<Int>(), roster.filterRoster("박", "DF").map { it.id })
    }

    @Test
    fun `groups in roster order with unknown positions last, sorted by number`() {
        val groups = roster.groupByRosterPosition()
        assertEquals(listOf("GK", "DF", "MF", "FW", "ST"), groups.map { it.first })
        assertEquals(listOf(2, 4), groups[1].second.map { it.backNumber })
    }

    @Test
    fun `finds a different player with the same number`() {
        assertEquals("장건우", roster.playerWithSameNumber(10, excludingPlayerId = null)?.name)
        assertNull(roster.playerWithSameNumber(10, excludingPlayerId = 3))
        assertNull(roster.playerWithSameNumber(77, excludingPlayerId = null))
    }

    @Test
    fun `keeps guests in their own group at the end`() {
        val guest = TeamPlayer(id = 7, teamId = 1, name = "신재원", backNumber = null, position = "MF", isGuest = true)
        val withGuest = listOf(guest) + roster

        assertEquals(listOf("GK", "DF", "MF", "FW", "ST", GUEST_GROUP), withGuest.groupByRosterPosition().map { it.first })
        assertEquals(listOf(3), withGuest.filterRoster("", "MF").map { it.id })
        assertEquals(listOf(7), withGuest.filterRoster("", GUEST_GROUP).map { it.id })
    }
}
