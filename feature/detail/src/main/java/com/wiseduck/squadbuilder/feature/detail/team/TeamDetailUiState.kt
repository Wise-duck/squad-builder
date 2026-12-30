package com.wiseduck.squadbuilder.feature.detail.team

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

data class TeamDetailUiState(
    val teamName: String,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val hasError: Boolean = false,
    /** 아직 불러오지 않았으면 null. */
    val playerCount: Int? = null,
    val lineups: ImmutableList<LineupCard> = persistentListOf(),
    val lineupCount: Int = 0,
    val hasMoreLineups: Boolean = false,
    val isLoadMoreFailed: Boolean = false,
    /** 더보기 > 팀 삭제를 눌러 확인 창이 떠 있다. */
    val isDeleteDialogVisible: Boolean = false,
    /** 팀 삭제 요청이 실패했다. 화면이 토스트를 띄운 뒤 [TeamDetailEvent.OnDeleteErrorShown]을 보낸다. */
    val isDeleteFailed: Boolean = false,
    val isSelecting: Boolean = false,
    val isSelectingAll: Boolean = false,
    val selectedLineupIds: ImmutableSet<Int> = persistentSetOf(),
    val isLineupDeleteDialogVisible: Boolean = false,
    val lineupMessage: UiText? = null,
    val admobBannerId: String,
    val eventSink: (TeamDetailEvent) -> Unit,
) : CircuitUiState

/** 라인업 그리드 한 칸. [players]가 비어 있으면 선수 없는 빈 피치로 그린다. */
@Immutable
data class LineupCard(
    val formationId: Int,
    val name: String,
    val players: ImmutableList<ThumbnailPlayer>,
    val opponent: String? = null,
    val matchAtMillis: Long? = null,
)

sealed interface TeamDetailEvent : CircuitUiEvent {
    data object OnBackButtonClick : TeamDetailEvent

    data object OnManagePlayersClick : TeamDetailEvent

    data object OnRegisterPlayersClick : TeamDetailEvent

    data object OnNewLineupClick : TeamDetailEvent

    data class OnLineupClick(val formationId: Int) : TeamDetailEvent

    data object OnRetryClick : TeamDetailEvent

    data object OnLoadMoreLineups : TeamDetailEvent

    data object OnRetryLoadMoreClick : TeamDetailEvent

    data object OnDeleteTeamClick : TeamDetailEvent

    data object OnDismissDeleteDialog : TeamDetailEvent

    data object OnDeleteTeamConfirm : TeamDetailEvent

    data object OnDeleteErrorShown : TeamDetailEvent

    data object OnSelectLineupsClick : TeamDetailEvent

    data object OnToggleAllLineupsClick : TeamDetailEvent

    data object OnCancelSelectionClick : TeamDetailEvent

    data object OnDeleteLineupsClick : TeamDetailEvent

    data object OnDismissLineupDeleteDialog : TeamDetailEvent

    data object OnDeleteLineupsConfirm : TeamDetailEvent

    data object OnLineupMessageShown : TeamDetailEvent
}
