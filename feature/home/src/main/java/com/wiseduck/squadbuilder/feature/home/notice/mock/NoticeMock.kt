package com.wiseduck.squadbuilder.feature.home.notice.mock

import com.wiseduck.squadbuilder.core.model.Notice
import com.wiseduck.squadbuilder.core.model.NoticeType
import com.wiseduck.squadbuilder.feature.home.notice.NoticeUiState
import kotlinx.collections.immutable.persistentListOf

internal val noticeUiStateMock = NoticeUiState(
    newNotices = persistentListOf(
        Notice(
            id = 4,
            title = "공유 카드를 넘겨보기 쉬워졌어요",
            body = "쿼터를 여러 개 고르면 다음 카드가 옆에 살짝 보여요.",
            date = "2026.12.24",
            type = NoticeType.UPDATE,
        ),
        Notice(
            id = 3,
            title = "12월 27일 새벽 서버 점검 안내",
            body = "오전 2시부터 4시까지 저장과 불러오기가 잠시 멈춰요.",
            date = "2026.12.23",
        ),
    ),
    pastNotices = persistentListOf(
        Notice(
            id = 2,
            title = "공유 이미지가 새로워졌어요",
            body = "중계 화면처럼 선발 명단과 교체 선수가 함께 나와요.",
            date = "2026.12.19",
            type = NoticeType.UPDATE,
        ),
        Notice(
            id = 1,
            title = "개인정보처리방침 개정 안내",
            body = "",
            date = "2026.12.01",
            url = "https://example.com/privacy",
        ),
    ),
    eventSink = {},
)
