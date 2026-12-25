package com.wiseduck.squadbuilder.core.data.impl.remoteconfig

import com.wiseduck.squadbuilder.core.model.Notice
import com.wiseduck.squadbuilder.core.model.NoticeType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * home_notices 값(JSON 배열)을 공지 목록으로 바꾼다. 최신(id 큰) 순.
 * 형식이 틀리면 앱이 멈추지 않도록 빈 목록을 돌려준다.
 *
 * 예: [{"id":2,"title":"공유 이미지가 새로워졌어요","body":"…","date":"2026.12.19","url":null}]
 */
internal fun parseNotices(raw: String): List<Notice> =
    runCatching { json.decodeFromString<List<NoticeEntry>>(raw) }
        .getOrDefault(emptyList())
        .filter { it.title.isNotBlank() }
        .sortedByDescending { it.id }
        .map {
            Notice(
                id = it.id,
                title = it.title,
                body = it.body,
                date = it.date,
                url = it.url?.takeIf(String::isNotBlank),
                type = if (it.type == "update") NoticeType.UPDATE else NoticeType.NOTICE,
            )
        }

@Serializable
private data class NoticeEntry(
    val id: Int,
    val title: String,
    val body: String = "",
    val date: String = "",
    val url: String? = null,
    val type: String? = null,
)

private val json = Json { ignoreUnknownKeys = true }
