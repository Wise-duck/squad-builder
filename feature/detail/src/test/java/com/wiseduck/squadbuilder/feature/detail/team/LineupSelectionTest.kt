package com.wiseduck.squadbuilder.feature.detail.team

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Test

class LineupSelectionTest {

    private val lineups = listOf(1, 2, 3).map { LineupCard(it, "라인업 $it", persistentListOf()) }

    @Test
    fun `누를 때마다 선택과 해제를 오간다`() {
        val selected = persistentSetOf<Int>().toggled(2)
        assertEquals(setOf(2), selected)
        assertEquals(emptySet<Int>(), selected.toggled(2))
    }

    @Test
    fun `일부만 골랐으면 전체를 고르고 모두 골랐으면 전체를 해제한다`() {
        val all = persistentSetOf(1).toggledAll(lineups)
        assertEquals(setOf(1, 2, 3), all)
        assertEquals(emptySet<Int>(), all.toggledAll(lineups))
    }

    @Test
    fun `목록에서 사라진 라인업은 선택에서도 빠진다`() {
        assertEquals(setOf(3), persistentSetOf(3, 9).keepExisting(lineups))
    }
}
