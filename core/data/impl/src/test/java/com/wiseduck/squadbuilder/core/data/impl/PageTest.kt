package com.wiseduck.squadbuilder.core.data.impl

import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.Page
import org.junit.Assert.assertEquals
import org.junit.Test

class PageTest {

    private val server = (1..45).toList()

    private fun page(ids: List<Int>, index: Int, size: Int = 20) = Page(
        items = ids.drop(index * size).take(size).map { FormationListItem(it, "라인업 $it", "2026-12-26T00:00:00Z") },
        totalCount = ids.size,
        hasNext = ids.size > (index + 1) * size,
    )

    private fun Page<FormationListItem>.loadRest(ids: List<Int>): Page<FormationListItem> {
        var loaded = this
        while (loaded.hasNext) loaded = loaded.append(page(ids, loaded.nextPage(20))) { it.formationId }
        return loaded
    }

    @Test
    fun `이어 불러오면 전체가 순서대로 한 번씩 들어온다`() {
        val loaded = page(server, 0).loadRest(server)
        assertEquals(server, loaded.items.map { it.formationId })
        assertEquals(45, loaded.totalCount)
    }

    @Test
    fun `중간에 지워도 이어 불러올 때 빠지는 라인업이 없다`() {
        val deleted = listOf(3, 7)
        val remaining = server - deleted.toSet()
        val loaded = page(server, 0).without(deleted) { it.formationId }
        assertEquals(43, loaded.totalCount)
        assertEquals(remaining, loaded.loadRest(remaining).items.map { it.formationId })
    }

    @Test
    fun `큰 페이지로 다시 불러온 뒤에도 이어 불러온다`() {
        val ids = (1..90).toList()
        val reloaded = page(ids, 0, size = 50)
        assertEquals(ids, reloaded.loadRest(ids).items.map { it.formationId })
    }
}
