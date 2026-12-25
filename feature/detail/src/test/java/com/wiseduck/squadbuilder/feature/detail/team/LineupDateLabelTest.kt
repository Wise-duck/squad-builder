package com.wiseduck.squadbuilder.feature.detail.team

import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class LineupDateLabelTest {
    private val seoul = ZoneId.of("Asia/Seoul")
    private val matchAt = Instant.parse("2026-12-19T23:00:00Z").toEpochMilli()

    private fun card(matchAtMillis: Long?) =
        LineupCard(1, "새 포메이션", persistentListOf(), opponent = "강남", matchAtMillis = matchAtMillis)

    @Test
    fun `shows the match date in the device time zone`() {
        assertEquals("12.20", card(matchAt).dateLabel(LocalDate.of(2026, 12, 25), seoul))
    }

    @Test
    fun `adds the year when it is not this year`() {
        assertEquals("2026.12.20", card(matchAt).dateLabel(LocalDate.of(2027, 1, 2), seoul))
    }

    @Test
    fun `shows nothing without a match date`() {
        assertNull(card(null).dateLabel(LocalDate.of(2026, 12, 25), seoul))
    }
}
