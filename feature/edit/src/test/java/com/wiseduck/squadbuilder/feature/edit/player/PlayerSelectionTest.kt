package com.wiseduck.squadbuilder.feature.edit.player

import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlayerSelectionTest {
    private val roster = listOf(
        TeamPlayer(id = 1, teamId = 1, name = "박서준", backNumber = 1, position = "GK"),
        TeamPlayer(id = 2, teamId = 1, name = "김도윤", backNumber = 2, position = "DF"),
        TeamPlayer(id = 3, teamId = 1, name = "신재원", backNumber = null, position = "MF", isGuest = true),
    )

    @Test
    fun `tapping a player selects and deselects it`() {
        assertEquals(setOf(1, 2), persistentSetOf(1).toggled(2))
        assertEquals(emptySet<Int>(), persistentSetOf(1).toggled(1))
    }

    @Test
    fun `select all only touches the visible players`() {
        val guests = roster.filterRoster("", GUEST_GROUP)

        assertEquals(setOf(1, 3), persistentSetOf(1).toggledAll(guests))
        assertEquals(setOf(1), persistentSetOf(1, 3).toggledAll(guests))
        assertEquals(setOf(1, 2, 3), persistentSetOf(1).toggledAll(roster))
    }

    @Test
    fun `an empty search result is never fully selected`() {
        assertFalse(persistentSetOf(1).coversAll(emptyList()))
        assertEquals(setOf(1), persistentSetOf(1).toggledAll(emptyList()))
    }

    @Test
    fun `drops players that no longer exist`() {
        assertEquals(setOf(2), persistentSetOf(2, 9).keepExisting(roster))
    }
}
