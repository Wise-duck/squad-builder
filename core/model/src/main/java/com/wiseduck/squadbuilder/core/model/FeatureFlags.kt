package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

/**
 * Remote Config로 켜고 끄는 기능. 앱을 다시 배포하지 않고 Firebase 콘솔에서 바꿀 수 있다.
 * 기본값은 설정을 받아오지 못했을 때(첫 실행·오프라인)의 동작이다.
 */
@Immutable
data class FeatureFlags(
    /** 경기 일정 기능(다가오는 경기 카드, 경기 정보 입력). 서버 배포 전에는 꺼 둔다. */
    val matchSchedule: Boolean = false,
    /** 홈의 "이어서 짜기" 카드. */
    val continueCard: Boolean = true,
)
