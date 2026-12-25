package com.wiseduck.squadbuilder.feature.detail.team

import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement
import org.junit.Assert.assertEquals
import org.junit.Test

class LineupThumbnailsTest {
    private fun item(id: Int, createdAt: String, withThumbnail: Boolean = false) = FormationListItem(
        formationId = id,
        name = "F$id",
        createdAt = createdAt,
        thumbnail = if (withThumbnail) listOf(PitchPoint(0.5f, 0.5f)) else emptyList(),
    )

    @Test
    fun `sorts newest first`() {
        val sorted = listOf(item(1, "2026-12-01"), item(3, "2026-12-18"), item(2, "2026-12-10")).sortedForLineupGrid()
        assertEquals(listOf(3, 2, 1), sorted.map { it.formationId })
    }

    @Test
    fun `requests details only for items without server thumbnails, up to the limit`() {
        val items = listOf(item(9, "c", withThumbnail = true), item(8, "b"), item(7, "a"), item(6, "a"))
        assertEquals(listOf(8, 7), items.formationIdsNeedingDetail(limit = 2))
    }

    @Test
    fun `requests nothing when the server sends thumbnails`() {
        val items = (1..10).map { item(it, "d", withThumbnail = true) }
        assertEquals(emptyList<Int>(), items.formationIdsNeedingDetail())
    }

    @Test
    fun `first quarter points skip other quarters and empty slots`() {
        val placements = listOf(
            Placement(1, 10, "a", "GK", "1", quarter = 1, coordX = 0.5f, coordY = 0.9f),
            Placement(2, null, "Player", "ST", "+", quarter = 1, coordX = 0.5f, coordY = 0.1f),
            Placement(3, 11, "b", "ST", "9", quarter = 2, coordX = 0.4f, coordY = 0.2f),
        )
        assertEquals(listOf(PitchPoint(0.5f, 0.9f)), placements.firstQuarterPoints())
    }
}
