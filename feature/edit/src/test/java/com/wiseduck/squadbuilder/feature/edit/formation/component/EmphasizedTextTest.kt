package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class EmphasizedTextTest {

    @Test
    fun `표시한 값만 강조하고 나머지 문구는 그대로 남긴다`() {
        val text = "평균 ${EMPHASIS_START}2.4${EMPHASIS_END}쿼터".emphasized(Color.White)

        assertEquals("평균 2.4쿼터", text.text)
        assertEquals("2.4", text.spanStyles.single().let { text.text.substring(it.start, it.end) })
    }

    @Test
    fun `표시가 없으면 문구를 그대로 쓴다`() {
        val text = "평균 2.4쿼터".emphasized(Color.White)

        assertEquals("평균 2.4쿼터", text.text)
        assertEquals(0, text.spanStyles.size)
    }
}
