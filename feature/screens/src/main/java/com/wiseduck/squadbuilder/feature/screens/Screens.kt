package com.wiseduck.squadbuilder.feature.screens

import com.slack.circuit.runtime.screen.Screen
import kotlinx.parcelize.Parcelize

/** 앱의 모든 화면. sealed라서 새 화면을 추가하면 [analyticsName]에서 컴파일 에러로 알려준다. */
sealed interface SquadBuilderScreen : Screen

@Parcelize
data object SplashScreen : SquadBuilderScreen

@Parcelize
data object OnboardingScreen : SquadBuilderScreen

@Parcelize
data object LoginScreen : SquadBuilderScreen

@Parcelize
data object HomeScreen : SquadBuilderScreen

@Parcelize
data object ProfileScreen : SquadBuilderScreen

/** 홈 알림 아이콘에서 여는 공지 목록. */
@Parcelize
data object NoticeScreen : SquadBuilderScreen

@Parcelize
data class WebViewScreen(
    val url: String,
    /** 어디서 연 웹뷰인지. 같은 웹뷰 화면이라도 화면 기록 이름을 나누는 데 쓴다. */
    val type: WebViewType,
) : SquadBuilderScreen

enum class WebViewType(val analyticsName: String) {
    PRIVACY_POLICY(AnalyticsScreens.PRIVACY_POLICY),
    NOTICE_DETAIL(AnalyticsScreens.NOTICE_DETAIL),
}

@Parcelize
data class TeamDetailScreen(
    val teamId: Int,
    val teamName: String,
    val playerCount: Int? = null,
) : SquadBuilderScreen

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
) : SquadBuilderScreen

@Parcelize
data class PlayerScreen(
    val teamId: Int,
    val teamName: String,
    val playerCount: Int? = null,
    val openAddSheet: Boolean = false,
) : SquadBuilderScreen

/**
 * Firebase screen_view에 남길 화면 이름. 클래스 이름은 난독화되면 바뀌므로 직접 정한다.
 * 이미 쌓인 데이터와 이어지도록 한 번 정한 이름은 바꾸지 않는다.
 */
val SquadBuilderScreen.analyticsName: String
    get() = when (this) {
        SplashScreen -> AnalyticsScreens.SPLASH
        OnboardingScreen -> AnalyticsScreens.ONBOARDING
        LoginScreen -> AnalyticsScreens.LOGIN
        HomeScreen -> AnalyticsScreens.HOME
        ProfileScreen -> AnalyticsScreens.PROFILE
        NoticeScreen -> AnalyticsScreens.NOTICE
        is WebViewScreen -> type.analyticsName
        is TeamDetailScreen -> AnalyticsScreens.TEAM_DETAIL
        is FormationScreen -> AnalyticsScreens.FORMATION
        is PlayerScreen -> AnalyticsScreens.PLAYER
    }
