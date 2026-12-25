package com.wiseduck.squadbuilder.feature.edit.formation.share

import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareContentTest {
    private fun player(id: Int, name: String, number: Int, position: String = "MF") =
        TeamPlayer(id = id, teamId = 1, name = name, backNumber = number, position = position)

    private fun placement(slot: Int, player: TeamPlayer?, quarter: Int, x: Float, y: Float) = Placement(
        slotId = slot,
        playerId = player?.id,
        playerName = player?.name ?: "Player",
        playerPosition = player?.position ?: "",
        playerBackNumber = player?.backNumber?.toString() ?: "+",
        quarter = quarter,
        coordX = x,
        coordY = y,
    )

    @Test
    fun `selection toggles quarters and leaves all-quarters mode`() {
        val one = ShareSelection.Quarters(persistentSetOf(1))
        assertEquals(setOf(1, 3), (one.toggle(3) as ShareSelection.Quarters).quarters)
        assertEquals(emptySet<Int>(), (one.toggle(1) as ShareSelection.Quarters).quarters)
        assertEquals(setOf(2), (ShareSelection.AllQuarters.toggle(2) as ShareSelection.Quarters).quarters)
        assertEquals(1, ShareSelection.AllQuarters.imageCount)
        assertEquals(0, ShareSelection.Quarters(persistentSetOf()).imageCount)
    }

    @Test
    fun `slot keys map to card position groups`() {
        assertEquals("GK", slotGroup("GK", "MF"))
        assertEquals("DF", slotGroup("LCB", "MF"))
        assertEquals("DF", slotGroup("RWB", "MF"))
        assertEquals("MF", slotGroup("CDM", "FW"))
        assertEquals("MF", slotGroup("LAM", "FW"))
        assertEquals("FW", slotGroup("ST", "MF"))
        assertEquals("FW", slotGroup("LW", "MF"))
        assertEquals("DF", slotGroup("", "DF"))
    }

    @Test
    fun `builds roster order, bench and referee per quarter`() {
        val gk = player(1, "박서준", 1, "GK")
        val df = player(2, "김도윤", 2, "DF")
        val fw = player(3, "한유찬", 9, "FW")
        val sub = player(4, "서준혁", 13, "DF")
        val content = buildShareContent(
            teamName = "FC 와이즈덕",
            formationName = "12/20 vs 강남",
            placementsByQuarter = mapOf(
                1 to listOf(
                    placement(1, fw, 1, 0.5f, 0.12f),
                    placement(2, gk, 1, 0.5f, 0.86f),
                    placement(3, df, 1, 0.16f, 0.79f),
                    placement(4, null, 1, 0.84f, 0.79f),
                ),
            ),
            roster = listOf(sub, fw, gk, df),
            referees = mapOf(1 to "장건우"),
        )

        val q1 = content.quarters.first()
        assertEquals(4, content.quarters.size)
        assertEquals(listOf("박서준", "김도윤", "한유찬"), q1.players.map { it.name })
        assertEquals(listOf("GK", "DF", "FW"), q1.players.map { it.position })
        assertEquals(listOf("서준혁"), q1.bench)
        assertEquals("장건우", q1.referee)
        assertEquals(listOf("박서준", "김도윤", "한유찬", "서준혁"), content.quarters[1].bench)
    }

    @Test
    fun `share date label is english upper case in local time`() {
        // 2026-12-19T23:00Z = 서울 12/20(일) 08:00
        assertEquals("SUN 12.20 · 08:00", shareDateLabel(1_797_721_200_000L, java.time.ZoneId.of("Asia/Seoul")))
    }
}
