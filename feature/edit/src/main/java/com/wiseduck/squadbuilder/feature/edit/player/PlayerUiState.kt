package com.wiseduck.squadbuilder.feature.edit.player

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.Screen
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

data class PlayerUiState(
    val isLoading: Boolean = false,
    /** 선수 목록을 처음 받기 전. 이때는 스켈레톤을 보여준다. */
    val isInitialLoading: Boolean = false,
    val admobBannerId: String,
    val teamName: String,
    val currentEditingPlayerId: Int? = null,
    val isShowPlayerCreationSection: Boolean = false,
    val players: ImmutableList<TeamPlayer> = persistentListOf(),
    val searchQuery: String = "",
    /** null이면 전체. */
    val positionFilter: String? = null,
    /** 삭제 확인 다이얼로그 대상. */
    val playersToDelete: ImmutableList<TeamPlayer> = persistentListOf(),
    val isSelecting: Boolean = false,
    val selectedPlayerIds: ImmutableSet<Int> = persistentSetOf(),
    val sideEffect: PlayerSideEffect? = null,
    val eventSink: (PlayerUiEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface PlayerSideEffect {
    data class ShowToast(
        val message: UiText,
    ) : PlayerSideEffect
}

sealed interface PlayerUiEvent : CircuitUiEvent {
    data object InitSideEffect : PlayerUiEvent

    data object OnBackClick : PlayerUiEvent

    data object OnPlayerCreationClick : PlayerUiEvent

    data object OnPlayerCreationCancelClick : PlayerUiEvent

    data class OnPlayerCreationConfirmClick(
        val name: String,
        val position: String,
        val backNumber: Int?,
        val isGuest: Boolean,
    ) : PlayerUiEvent

    data class OnPlayerEditClick(
        val playerId: Int,
    ) : PlayerUiEvent

    data class OnPlayerUpdateConfirm(
        val playerId: Int,
        val name: String,
        val position: String,
        val backNumber: Int?,
    ) : PlayerUiEvent

    data object OnPlayerUpdateCancel : PlayerUiEvent

    data class OnSearchQueryChange(val query: String) : PlayerUiEvent

    data class OnPositionFilterSelect(val position: String?) : PlayerUiEvent

    /** ⋯ 메뉴의 삭제. 확인 다이얼로그를 띄운다. 실제 삭제는 [OnPlayersDeleteConfirm]. */
    data class OnPlayerDeleteRequest(val playerId: Int) : PlayerUiEvent

    data object OnDismissDeleteDialog : PlayerUiEvent

    data object OnPlayersDeleteConfirm : PlayerUiEvent

    data object OnSelectPlayersClick : PlayerUiEvent

    data object OnCancelSelectionClick : PlayerUiEvent

    data object OnToggleAllPlayersClick : PlayerUiEvent

    data class OnPlayerToggle(val playerId: Int) : PlayerUiEvent

    data object OnDeleteSelectedClick : PlayerUiEvent

    data class OnTabSelect(
        val screen: Screen,
    ) : PlayerUiEvent
}
