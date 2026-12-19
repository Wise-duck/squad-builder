package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SlotAssignmentTest {
    private fun slot(slotId: Int, playerId: Int? = null) = Placement(
        slotId = slotId,
        playerId = playerId,
        playerName = playerId?.let { "P$it" } ?: EMPTY_SLOT_NAME,
        playerPosition = "CM",
        playerBackNumber = playerId?.toString() ?: EMPTY_SLOT_NUMBER,
        quarter = 1,
        coordX = 0.5f,
        coordY = 0.5f,
    )

    private val newPlayer = TeamPlayer(id = 99, teamId = 1, name = "신재원", backNumber = 14, position = "MF")

    @Test
    fun `replaces the player in a filled slot`() {
        val result = persistentListOf(slot(1, 10), slot(2, 20)).withPlayerInSlot(2, newPlayer)

        assertEquals(99, result[1].playerId)
        assertEquals("신재원", result[1].playerName)
        assertEquals("14", result[1].playerBackNumber)
        assertEquals(10, result[0].playerId)
    }

    @Test
    fun `fills an empty slot`() {
        val result = persistentListOf(slot(1)).withPlayerInSlot(1, newPlayer)

        assertEquals(99, result[0].playerId)
    }

    @Test
    fun `clears the previous slot when the player is already on the pitch`() {
        val result = persistentListOf(slot(1, 99), slot(2, 20)).withPlayerInSlot(2, newPlayer)

        assertNull(result[0].playerId)
        assertEquals(EMPTY_SLOT_NUMBER, result[0].playerBackNumber)
        assertEquals(99, result[1].playerId)
    }

    @Test
    fun `ignores unknown slot`() {
        val original = persistentListOf(slot(1, 10))

        assertEquals(original, original.withPlayerInSlot(7, newPlayer))
    }

    @Test
    fun `counts assigned slots per quarter`() {
        val counts = assignedCountByQuarter(
            mapOf(1 to listOf(slot(1, 10), slot(2)), 3 to listOf(slot(1, 10), slot(2, 20))),
        )

        assertEquals(mapOf(1 to 1, 2 to 0, 3 to 2, 4 to 0), counts)
    }
}
