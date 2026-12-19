package com.wiseduck.squadbuilder.core.ui.component

import com.wiseduck.squadbuilder.core.model.PitchPoint
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniPitchTest {
    @Test
    fun `goalkeeper area is the bottom center box`() {
        assertTrue(PitchPoint(0.5f, 0.88f).isGoalkeeperArea())
        assertFalse(PitchPoint(0.16f, 0.88f).isGoalkeeperArea())
        assertFalse(PitchPoint(0.5f, 0.5f).isGoalkeeperArea())
    }
}
