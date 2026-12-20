package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.FormationSaveModel
import com.wiseduck.squadbuilder.core.model.MatchInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchInfoMapperTest {
    @Test
    fun `parses server match fields and drops blanks`() {
        val info = toMatchInfo("2026-12-19T23:00:00Z", " ", "강남 유나이티드")
        assertEquals(1_797_721_200_000L, info?.matchAtMillis)
        assertNull(info?.place)
        assertEquals("강남 유나이티드", info?.opponent)
    }

    @Test
    fun `returns null when nothing is set or time is unreadable`() {
        assertNull(toMatchInfo(null, null, null))
        assertNull(toMatchInfo("not-a-time", "", null))
    }

    @Test
    fun `save request sends ISO time and only sends clearMatch when true`() {
        val base = FormationSaveModel(teamId = 1, name = "A", placements = emptyList(), referees = emptyMap())
        val withMatch = base.copy(matchInfo = MatchInfo(1_797_721_200_000L, "탄천", "강남")).toRequest()
        assertEquals("2026-12-19T23:00:00Z", withMatch.matchAt)
        assertNull(withMatch.clearMatch)
        assertEquals(true, base.copy(clearMatch = true).toRequest().clearMatch)
        assertNull(base.toRequest().matchAt)
    }
}
