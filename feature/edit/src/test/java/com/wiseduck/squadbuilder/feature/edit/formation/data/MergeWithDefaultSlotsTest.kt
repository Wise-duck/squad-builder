package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeWithDefaultSlotsTest {

    private fun loadedPlacement(playerId: Int, position: String) = Placement(
        slotId = playerId,
        playerId = playerId,
        playerName = "P$playerId",
        playerPosition = position,
        playerBackNumber = playerId.toString(),
        quarter = 2,
        coordX = 0.5f,
        coordY = 0.5f,
    )

    @Test
    fun `빈 쿼터는 기본 11슬롯으로 채워진다`() {
        val result = mergeWithDefaultSlots(quarter = 3, loaded = emptyList())

        assertEquals(11, result.size)
        assertEquals((1..11).toList(), result.map { it.slotId })
        assertTrue(result.all { it.playerId == null && it.quarter == 3 })
    }

    @Test
    fun `일부만 배정된 쿼터는 빈 슬롯이 보충되어 11개가 된다`() {
        val loaded = listOf(
            loadedPlacement(playerId = 42, position = "ST"),
            loadedPlacement(playerId = 77, position = "GK"),
        )

        val result = mergeWithDefaultSlots(quarter = 2, loaded = loaded)

        assertEquals(11, result.size)
        assertEquals(listOf(42, 77), result.take(2).map { it.playerId })
        assertEquals(9, result.count { it.playerId == null })
    }

    @Test
    fun `slotId는 쿼터 안에서 1부터 중복 없이 다시 매겨진다`() {
        val loaded = listOf(
            loadedPlacement(playerId = 5, position = "ST"),
            loadedPlacement(playerId = 3, position = "CB"),
        )

        val result = mergeWithDefaultSlots(quarter = 2, loaded = loaded)

        assertEquals((1..11).toList(), result.map { it.slotId })
    }

    @Test
    fun `이미 차지된 포지션의 기본 슬롯은 보충 대상에서 우선 제외된다`() {
        val loaded = listOf(
            loadedPlacement(playerId = 1, position = "ST"),
            loadedPlacement(playerId = 2, position = "GK"),
        )

        val fillers = mergeWithDefaultSlots(quarter = 2, loaded = loaded).drop(2)

        assertTrue(fillers.none { it.playerPosition == "ST" || it.playerPosition == "GK" })
    }

    @Test
    fun `11명이 모두 배정된 쿼터는 그대로 유지된다`() {
        val loaded = (1..11).map { loadedPlacement(playerId = it * 10, position = "CM") }

        val result = mergeWithDefaultSlots(quarter = 2, loaded = loaded)

        assertEquals(loaded.map { it.playerId }, result.map { it.playerId })
        assertTrue(result.all { it.quarter == 2 })
    }
}
