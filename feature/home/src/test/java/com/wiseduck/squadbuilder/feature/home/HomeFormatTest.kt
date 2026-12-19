package com.wiseduck.squadbuilder.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFormatTest {
    @Test
    fun `team kit index is stable and non-negative`() {
        assertEquals(1, teamKitIndex(5))
        assertEquals(teamKitIndex(5), teamKitIndex(5))
        assertEquals(1, teamKitIndex(-3))
    }

    @Test
    fun `initials drop club prefixes`() {
        assertEquals("서", teamInitials("FC 서울"))
        assertEquals("와", teamInitials("FC 와이즈덕"))
        assertEquals("BU", teamInitials("Bianco United"))
        assertEquals("BI", teamInitials("FC Bianco"))
    }

    @Test
    fun `initials fall back to the whole name`() {
        assertEquals("A1", teamInitials("a1"))
        assertEquals("FC", teamInitials("FC"))
        assertEquals("?", teamInitials("  "))
        assertEquals("조", teamInitials("조기축구회"))
    }

    @Test
    fun `elapsed time buckets`() {
        val now = 10L * 24 * 60 * 60_000
        assertEquals(Elapsed.JustNow, elapsedSince(now - 30_000, now))
        assertEquals(Elapsed.Minutes(5), elapsedSince(now - 5 * 60_000, now))
        assertEquals(Elapsed.Hours(3), elapsedSince(now - 3 * 60 * 60_000, now))
        assertEquals(Elapsed.Days(2), elapsedSince(now - 2L * 24 * 60 * 60_000, now))
        assertEquals(Elapsed.JustNow, elapsedSince(now + 60_000, now))
    }
}
