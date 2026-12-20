package com.wiseduck.squadbuilder.feature.screens

import com.slack.circuit.runtime.screen.Screen
import kotlinx.parcelize.Parcelize

@Parcelize
data object SplashScreen : Screen

@Parcelize
data object OnboardingScreen : Screen

@Parcelize
data object LoginScreen : Screen

@Parcelize
data object HomeScreen : Screen

@Parcelize
data object ProfileScreen : Screen

/** 홈 알림 아이콘에서 여는 공지 목록. */
@Parcelize
data object NoticeScreen : Screen

@Parcelize
data class WebViewScreen(
    val url: String,
) : Screen

@Parcelize
data class TeamDetailScreen(
    val teamId: Int,
    val teamName: String,
) : Screen

@Parcelize
data class FormationScreen(
    val teamId: Int,
    val teamName: String,
    /** 화면을 열면서 바로 불러올 저장된 포메이션. 홈의 "이어서 짜기"에서 넘긴다. */
    val initialFormationId: Int? = null,
    /** 처음 보여줄 쿼터. 홈의 "n쿼터 라인업 짜기"에서 비어 있는 쿼터로 바로 보낸다. */
    val initialQuarter: Int? = null,
    /** true면 경기 정보 입력 시트를 바로 연다(홈의 "경기 일정 만들기"). */
    val openMatchInfo: Boolean = false,
) : Screen

@Parcelize
data class PlayerScreen(
    val teamId: Int,
    val teamName: String,
) : Screen
