package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

/** 알림 화면의 공지. Remote Config의 home_notices(JSON 배열)에서 온다. */
@Immutable
data class Notice(
    val id: Int,
    val title: String,
    val body: String,
    /** 표시용 날짜 (예: 2026.12.19). */
    val date: String,
    val url: String? = null,
    val type: NoticeType = NoticeType.NOTICE,
)

enum class NoticeType { UPDATE, NOTICE }
