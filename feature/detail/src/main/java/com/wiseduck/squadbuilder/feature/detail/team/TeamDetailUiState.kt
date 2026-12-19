package com.wiseduck.squadbuilder.feature.detail.team

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.model.PitchPoint
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class TeamDetailUiState(
    val teamId: Int,
    val teamName: String,
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    /** 아직 불러오지 않았으면 null. */
    val playerCount: Int? = null,
    val lineups: ImmutableList<LineupCard> = persistentListOf(),
    val admobBannerId: String,
    val eventSink: (TeamDetailEvent) -> Unit,
) : CircuitUiState

/** 라인업 그리드 한 칸. [points]가 비어 있으면 선수 없는 빈 피치로 그린다. */
@Immutable
data class LineupCard(
    val formationId: Int,
    val name: String,
    val createdAt: String,
    val points: ImmutableList<PitchPoint>,
)

sealed interface TeamDetailEvent : CircuitUiEvent {
    data object OnBackButtonClick : TeamDetailEvent

    data object OnManagePlayersClick : TeamDetailEvent

    data object OnNewLineupClick : TeamDetailEvent

    data class OnLineupClick(val formationId: Int) : TeamDetailEvent

    data object OnRetryClick : TeamDetailEvent
}
