package com.wiseduck.squadbuilder.feature.home.notice

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class NoticeDateTest {
    private fun label(date: String) = noticeDateLabel(
        date = date,
        today = LocalDate.of(2026, 12, 24),
        sameYearPattern = "M월 d일",
        otherYearPattern = "yyyy년 M월 d일",
        locale = Locale.KOREAN,
    )

    @Test
    fun `omits the year only for this year`() {
        assertEquals("12월 1일", label("2026.12.01"))
        assertEquals("2025년 12월 31일", label("2025.12.31"))
    }

    @Test
    fun `keeps text that is not a date`() {
        assertEquals("곧", label("곧"))
        assertEquals("", label(""))
    }
}
