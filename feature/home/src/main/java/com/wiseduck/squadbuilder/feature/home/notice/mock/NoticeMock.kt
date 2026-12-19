package com.wiseduck.squadbuilder.feature.home.notice.mock

import com.wiseduck.squadbuilder.core.model.Notice
import com.wiseduck.squadbuilder.feature.home.notice.NoticeUiState
import kotlinx.collections.immutable.persistentListOf

internal val noticeUiStateMock = NoticeUiState(
    notices = persistentListOf(
        Notice(
            id = 2,
            title = "공유 이미지가 새로워졌어요",
            body = "중계 화면처럼 선발 명단과 교체 선수가 함께 나오는 카드로 공유할 수 있어요.",
            date = "2026.12.19",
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
