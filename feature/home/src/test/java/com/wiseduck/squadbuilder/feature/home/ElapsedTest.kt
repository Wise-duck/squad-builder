package com.wiseduck.squadbuilder.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ElapsedTest {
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
