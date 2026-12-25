package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.MatchInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId

class MatchNamingTest {
    private val seoul = ZoneId.of("Asia/Seoul")

    // 2026-12-19T23:00Z = 서울 12/20 08:00
    private val matchAt = 1_797_721_200_000L

    @Test
    fun `title shows both teams, own team only without an opponent`() {
        assertEquals("FC 와이즈덕 vs 강남", matchTitle("FC 와이즈덕", MatchInfo(opponent = " 강남 ")))
        assertEquals("FC 와이즈덕", matchTitle("FC 와이즈덕", MatchInfo(matchAtMillis = matchAt, opponent = " ")))
        assertEquals("FC 와이즈덕", matchTitle("FC 와이즈덕", null))
    }

    @Test
    fun `normalizes blanks and empty info`() {
        assertNull(MatchInfo(place = " ", opponent = "").normalized())
        assertEquals(MatchInfo(place = "탄천"), MatchInfo(place = " 탄천 ", opponent = " ").normalized())
    }

    @Test
    fun `match bar shows date and place without the opponent`() {
        val ko = java.util.Locale.KOREAN
        assertEquals(
            "12.20 (일) 08:00 · 탄천",
            matchBarLabel(MatchInfo(matchAtMillis = matchAt, place = "탄천", opponent = "강남"), seoul, ko),
        )
        assertEquals("12.20 (일) 08:00", matchBarLabel(MatchInfo(matchAtMillis = matchAt, opponent = "강남"), seoul, ko))
        assertNull(matchBarLabel(MatchInfo(opponent = "강남"), seoul, ko))
        assertNull(matchBarLabel(null, seoul, ko))
    }
}
