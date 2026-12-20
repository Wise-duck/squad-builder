package com.wiseduck.squadbuilder.feature.home

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.Screen
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.FeatureFlags
import com.wiseduck.squadbuilder.core.model.RecentFormation
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import com.wiseduck.squadbuilder.core.model.Team
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoggedIn: Boolean = false,
    val adUnitId: String = "",
    val currentSortOption: TeamSortOption = TeamSortOption.LATEST,
    val teams: ImmutableList<Team> = persistentListOf(),
    val teamToDelete: Team? = null,
    /** 아직 있는 팀의 기록일 때만 채운다. */
    val recentFormation: RecentFormation? = null,
    val isTeamCreateSheetVisible: Boolean = false,
    val featureFlags: FeatureFlags = FeatureFlags(),
    /** 읽지 않은 공지가 있으면 알림 아이콘에 점을 띄운다. */
    val hasUnreadNotice: Boolean = false,
    /** 팀 id → 선수 수·라인업 수·최근 라인업 날짜. 불러오기 전에는 없다. */
    val teamSummaries: ImmutableMap<Int, TeamSummary> = persistentMapOf(),
    val recentShares: ImmutableList<RecentSharedLineup> = persistentListOf(),
    /** "경기 일정 만들기"에서 팀이 여러 개일 때 띄우는 팀 선택 시트. */
    val isTeamPickerVisible: Boolean = false,
    /** 경기 일정 기능이 켜져 있고 오늘 이후 경기가 있으면 채운다. */
    val upcomingMatch: UpcomingMatch? = null,
    val sideEffect: HomeSideEffect? = null,
    val eventSink: (HomeUiEvent) -> Unit,
) : CircuitUiState

/** 팀 행 부가 정보. [latestFormationAt]은 가장 최근 라인업 생성일(서버 문자열). */
@Immutable
data class TeamSummary(
    val playerCount: Int,
    val lineupCount: Int,
    val latestFormationAt: String?,
)

@Immutable
sealed interface HomeSideEffect {
    data class ShowToast(
        val message: UiText,
    ) : HomeSideEffect
}

enum class TeamSortOption {
    LATEST,
    NAME,
}

sealed interface HomeUiEvent : CircuitUiEvent {
    data object InitSideEffect : HomeUiEvent

    data object OnRefresh : HomeUiEvent

    data class OnTeamCreateButtonClick(
        val teamName: String,
    ) : HomeUiEvent

    data class OnSortOptionSelect(
        val sortOption: TeamSortOption,
    ) : HomeUiEvent

    data class OnTeamCardClick(
        val teamId: Int,
        val teamName: String,
    ) : HomeUiEvent

    data class OnTeamDeleteClick(
        val team: Team,
    ) : HomeUiEvent

    data class OnTeamDeleteConfirm(
        val teamId: Int,
    ) : HomeUiEvent

    data object OnDismissTeamDeleteDialog : HomeUiEvent

    data object OnAddTeamClick : HomeUiEvent

    data object OnDismissTeamCreateSheet : HomeUiEvent

    data object OnContinueRecentFormationClick : HomeUiEvent

    data object OnNoticeClick : HomeUiEvent

    data object OnCreateMatchClick : HomeUiEvent

    data object OnUpcomingMatchClick : HomeUiEvent

    data class OnTeamPicked(val team: Team) : HomeUiEvent

    data object OnDismissTeamPicker : HomeUiEvent

    data class OnRecentShareClick(val share: RecentSharedLineup) : HomeUiEvent

    data class OnTabSelect(
        val screen: Screen,
    ) : HomeUiEvent
}
