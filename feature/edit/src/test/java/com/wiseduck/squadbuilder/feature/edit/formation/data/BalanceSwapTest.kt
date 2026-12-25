package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BalanceSwapTest {
    private fun player(id: Int, position: String = "MF") =
        TeamPlayer(id = id, teamId = 1, name = "P$id", backNumber = id, position = position)

    private fun lineup(quarter: Int, vararg playerIds: Int) = playerIds.mapIndexed { index, id ->
        Placement(index + 1, id, "P$id", "CM", id.toString(), quarter, 0.5f, 0.5f)
    }

    @Test
    fun `suggests swapping the most played into a quarter the least played sat out`() {
        val roster = listOf(player(1), player(2), player(3))
        // 1번은 4쿼터 전부, 3번은 0쿼터 → 1번이 뛴 첫 쿼터(1Q)에 3번을 넣는다
        val placements = mapOf(
            1 to lineup(1, 1, 2),
            2 to lineup(2, 1, 2),
            3 to lineup(3, 1),
            4 to lineup(4, 1),
        )

        assertEquals(BalanceSwap(quarter = 1, outPlayer = player(1), inPlayer = player(3)), suggestBalanceSwap(roster, placements))
    }

    @Test
    fun `returns null when the gap is at most one quarter`() {
        val roster = listOf(player(1), player(2))
        val placements = mapOf(1 to lineup(1, 1, 2), 2 to lineup(2, 1), 3 to lineup(3, 2))

        assertNull(suggestBalanceSwap(roster, placements))
    }

    @Test
    fun `ignores goalkeepers`() {
        val roster = listOf(player(1, "GK"), player(2), player(3))
        val placements = (1..4).associateWith { lineup(it, 1, 2, 3) }

        assertNull(suggestBalanceSwap(roster, placements))
    }

    @Test
    fun `counts players who never played as zero`() {
        val roster = listOf(player(1), player(2))
        val placements = mapOf(1 to lineup(1, 1), 2 to lineup(2, 1))

        assertEquals(BalanceSwap(1, player(1), player(2)), suggestBalanceSwap(roster, placements))
    }
}
