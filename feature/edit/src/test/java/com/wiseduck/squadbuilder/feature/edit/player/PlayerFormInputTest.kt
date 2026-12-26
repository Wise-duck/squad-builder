package com.wiseduck.squadbuilder.feature.edit.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerFormInputTest {
    private val filled = PlayerFormInput(numberText = "7", name = "신재원", position = "MF")

    @Test
    fun `regular player needs a number and a guest does not`() {
        assertTrue(filled.isValid)
        assertFalse(filled.copy(numberText = "").isValid)
        assertFalse(filled.copy(numberText = "0").isValid)
        assertTrue(filled.copy(numberText = "", isGuest = true).isValid)
        assertFalse(filled.copy(name = " ", isGuest = true).isValid)
        assertFalse(filled.copy(position = null, isGuest = true).isValid)
    }

    @Test
    fun `typed number comes back after unchecking guest`() {
        val guest = filled.copy(isGuest = true)

        assertNull(guest.backNumber)
        assertEquals(7, guest.copy(isGuest = false).backNumber)
    }
}
