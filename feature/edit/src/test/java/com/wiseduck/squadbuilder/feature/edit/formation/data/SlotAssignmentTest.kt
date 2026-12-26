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

    @Test
    fun `next slot to fill comes after the filled one`() {
        val slots = listOf(slot(1), slot(2, 99), slot(3, 30), slot(4))

        assertEquals(4, slots.nextSlotToFill(2, listOf(newPlayer, benchPlayer(5, "DF"))))
    }

    @Test
    fun `next slot to fill wraps to the start`() {
        val slots = listOf(slot(1), slot(2, 20), slot(3, 99))

        assertEquals(1, slots.nextSlotToFill(3, listOf(newPlayer, benchPlayer(5, "DF"))))
    }

    @Test
    fun `no next slot when the pitch is full or the bench is empty`() {
        assertNull(listOf(slot(1, 10), slot(2, 99)).nextSlotToFill(2, listOf(newPlayer, benchPlayer(5, "DF"))))
        assertNull(listOf(slot(1), slot(2, 99)).nextSlotToFill(2, listOf(newPlayer)))
    }

    @Test
    fun `bench lists matching positions first and keeps the rest in order`() {
        val roster = listOf("FW", "MF", "DF", "MF", "MF").mapIndexed { index, position -> benchPlayer(index + 1, position) }
        val slots = listOf(slot(1, 5), slot(2))

        assertEquals(listOf(1, 2, 3, 4), roster.benchFor(slots).map { it.id })
        assertEquals(listOf(2, 4, 1, 3), roster.benchFor(slots, selectedSlotId = 2).map { it.id })
    }

    private fun benchPlayer(id: Int, position: String) =
        TeamPlayer(id = id, teamId = 1, name = "P$id", backNumber = id, position = position)

    @Test
    fun `does not swap with a player in the neighboring position`() {
        val placements = listOf(
            slot(1, 10).copy(coordX = 0.32f),
            slot(2, 20).copy(coordX = 0.50f),
        )

        assertNull(placements.swapTargetFor(slotId = 1, rangeX = 24f / 304f, rangeY = 24f / 400f))
    }

    @Test
    fun `swaps with the closest player when dropped on top`() {
        val placements = listOf(
            slot(1, 10).copy(coordX = 0.50f),
            slot(2, 20).copy(coordX = 0.56f),
            slot(3, 30).copy(coordX = 0.48f),
        )

        assertEquals(3, placements.swapTargetFor(slotId = 1, rangeX = 24f / 304f, rangeY = 24f / 400f))
    }

    @Test
    fun `guest mark follows the player in and out of a slot`() {
        val guest = TeamPlayer(id = 50, teamId = 1, name = "김민수", backNumber = null, position = "FW", isGuest = true)
        val filled = persistentListOf(slot(1)).withPlayerInSlot(1, guest)

        assertEquals(true, filled[0].isGuest)
        assertEquals("", filled[0].playerBackNumber)
        assertEquals(false, filled[0].asEmptySlot().isGuest)
        assertEquals(false, filled.withPlayerInSlot(1, newPlayer)[0].isGuest)
    }
}
