package com.wiseduck.squadbuilder.core.ui.team

import org.junit.Assert.assertEquals
import org.junit.Test

class TeamKitTest {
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
}
