package com.wiseduck.squadbuilder.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DateLabelTest {
    private val today = LocalDate.of(2026, 12, 19)
    private val seoul = ZoneId.of("Asia/Seoul")

    @Test
    fun `labels today, yesterday and older dates in the device time zone`() {
        assertEquals(DateLabel.Today, shortDateLabel("2026-12-19T01:00:00Z", today, seoul))
        // UTC 18일 16시 = 서울 19일 01시 → 오늘
        assertEquals(DateLabel.Today, shortDateLabel("2026-12-18T16:00:00Z", today, seoul))
        assertEquals(DateLabel.Yesterday, shortDateLabel("2026-12-18T00:00:00Z", today, seoul))
        assertEquals(DateLabel.MonthDay(12, 12), shortDateLabel("2026-12-12", today, seoul))
    }

    @Test
    fun `returns null for unreadable dates`() {
        assertNull(shortDateLabel("", today, seoul))
        assertNull(shortDateLabel("yesterday", today, seoul))
    }
}
