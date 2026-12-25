package com.wiseduck.squadbuilder.feature.edit.formation.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class MatchDateTimeTest {
    private val saturday = LocalDate.of(2026, 12, 19)

    @Test
    fun `quick days on a weekday are this weekend and next saturday`() {
        val expected = listOf(
            QuickMatchDay.ThisSaturday to saturday,
            QuickMatchDay.ThisSunday to saturday.plusDays(1),
            QuickMatchDay.NextSaturday to saturday.plusDays(7),
        )

        assertEquals(expected, quickMatchDays(saturday.minusDays(3)))
        assertEquals(expected, quickMatchDays(saturday))
    }

    @Test
    fun `quick days on a sunday do not call the coming saturday this saturday`() {
        val sunday = saturday.plusDays(1)

        assertEquals(
            listOf(
                QuickMatchDay.ThisSunday to sunday,
                QuickMatchDay.NextSaturday to sunday.plusDays(6),
                QuickMatchDay.NextSunday to sunday.plusDays(7),
            ),
            quickMatchDays(sunday),
        )
    }

    @Test
    fun `weeks start on sunday and always have seven cells`() {
        val weeks = YearMonth.of(2026, 12).sundayFirstWeeks()

        assertEquals(5, weeks.size)
        assertTrue(weeks.all { it.size == 7 })
        assertNull(weeks[0][1])
        assertEquals(LocalDate.of(2026, 12, 1), weeks[0][2])
        assertEquals(LocalDate.of(2026, 12, 20), weeks[3][0])
        assertEquals(LocalDate.of(2026, 11, 1), YearMonth.of(2026, 11).sundayFirstWeeks()[0][0])
    }

    @Test
    fun `twelve is midnight in the morning and noon in the afternoon`() {
        assertEquals(LocalTime.of(0, 30), LocalTime.of(8, 30).withHourOfPeriod(12))
        assertEquals(LocalTime.of(12, 30), LocalTime.of(20, 30).withHourOfPeriod(12))
        assertEquals(12, LocalTime.MIDNIGHT.hourOfPeriod)
        assertEquals(12, LocalTime.NOON.hourOfPeriod)
    }

    @Test
    fun `changing the period keeps the hour`() {
        assertEquals(LocalTime.of(20, 0), LocalTime.of(8, 0).withAfternoon(true))
        assertEquals(LocalTime.of(8, 0), LocalTime.of(20, 0).withAfternoon(false))
        assertEquals(LocalTime.of(8, 0), LocalTime.of(8, 0).withAfternoon(false))
    }

    @Test
    fun `minutes go by five and keep an already saved minute`() {
        assertEquals(12, minuteOptions(30).size)
        assertEquals(listOf(0, 5, 7, 10), minuteOptions(7).take(4))
    }
}
