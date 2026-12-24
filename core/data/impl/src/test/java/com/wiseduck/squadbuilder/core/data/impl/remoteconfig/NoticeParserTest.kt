package com.wiseduck.squadbuilder.core.data.impl.remoteconfig

import com.wiseduck.squadbuilder.core.model.NoticeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoticeParserTest {
    @Test
    fun `parses notices newest first and ignores unknown fields`() {
        val notices = parseNotices(
            """[{"id":1,"title":"첫 공지","body":"a","date":"2026.12.01","extra":true},
                {"id":3,"title":"새 공유","body":"b","date":"2026.12.19","url":""}]""",
        )
        assertEquals(listOf(3, 1), notices.map { it.id })
        assertNull(notices.first().url)
    }

    @Test
    fun `maps type and falls back to notice`() {
        val notices = parseNotices(
            """[{"id":4,"title":"a","type":"update"},{"id":3,"title":"b","type":"notice"},
                {"id":2,"title":"c","type":"event"},{"id":1,"title":"d"}]""",
        )
        assertEquals(
            listOf(NoticeType.UPDATE, NoticeType.NOTICE, NoticeType.NOTICE, NoticeType.NOTICE),
            notices.map { it.type },
        )
    }

    @Test
    fun `returns empty on malformed json or blank titles`() {
        assertTrue(parseNotices("not json").isEmpty())
        assertTrue(parseNotices("""[{"id":1,"title":" "}]""").isEmpty())
        assertTrue(parseNotices("[]").isEmpty())
    }
}
