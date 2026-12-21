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
    fun `suggests date and opponent in the device time zone`() {
        assertEquals("12/20 vs 강남 유나이티드", suggestLineupName(MatchInfo(matchAt, null, " 강남 유나이티드 "), seoul))
    }

    @Test
    fun `suggests opponent only when there is no date`() {
        assertEquals("vs 분당 FC", suggestLineupName(MatchInfo(opponent = "분당 FC"), seoul))
    }

    @Test
    fun `no suggestion without an opponent`() {
        assertNull(suggestLineupName(MatchInfo(matchAtMillis = matchAt, place = "탄천"), seoul))
        assertNull(suggestLineupName(null, seoul))
    }

    @Test
    fun `normalizes blanks and empty info`() {
        assertNull(MatchInfo(place = " ", opponent = "").normalized())
        assertEquals(MatchInfo(place = "탄천"), MatchInfo(place = " 탄천 ", opponent = " ").normalized())
    }

    @Test
    fun `match bar shows date and place, opponent only as fallback`() {
        val ko = java.util.Locale.KOREAN
        assertEquals(
            "12.20 (일) 08:00 · 탄천",
            matchBarLabel(MatchInfo(matchAtMillis = matchAt, place = "탄천", opponent = "강남"), seoul, ko),
        )
        assertEquals("12.20 (일) 08:00", matchBarLabel(MatchInfo(matchAtMillis = matchAt, opponent = "강남"), seoul, ko))
        assertEquals("vs 강남", matchBarLabel(MatchInfo(opponent = "강남"), seoul, ko))
        assertNull(matchBarLabel(null, seoul, ko))
    }
}
