package com.wiseduck.squadbuilder.feature.edit.formation

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.formation.data.BalanceSwap
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareContent
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareSelection
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareTarget
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

data class PlayerAssignmentState(
    val isDialogVisible: Boolean = false,
    val slotId: Int? = null,
)

data class DeleteConfirmationState(
    val isDialogVisible: Boolean = false,
    val formationIdToDelete: Int? = null,
)

data class FormationUiState(
    val teamId: Int = 0,
    val teamName: String = "",
    val isLoading: Boolean = false,
    val currentQuarter: Int = 1,
    val allReferees: PersistentMap<Int, String> = persistentMapOf(),
    val formationList: ImmutableList<FormationListItem> = persistentListOf(),
    val isListModalVisible: Boolean = false,
    val players: ImmutableList<Placement> = persistentListOf(),
    /** 선수 id → 이번 경기 출전 쿼터. 피치 칩의 출전 막대에 쓴다. */
    val playedQuarters: ImmutableMap<Int, ImmutableSet<Int>> = persistentMapOf(),
    /** 쿼터별 배정 인원. 스코어보드 탭에 표시한다. */
    val assignedCountByQuarter: ImmutableMap<Int, Int> = persistentMapOf(),
    /** 벤치에서 고른 선수. 다음에 탭한 피치 자리에 들어간다. */
    val selectedBenchPlayerId: Int? = null,
    val selectedSlotId: Int? = null,
    val draggedPlayerInitialPosition: Placement? = null,
    val isResetConfirmDialogVisible: Boolean = false,
    /** 공유 화면. null이면 닫혀 있다. */
    val shareSheet: ShareSheetUiState? = null,
    /** Remote Config feature_match_schedule. 꺼져 있으면 경기 일정 화면을 모두 숨긴다. */
    val isMatchScheduleEnabled: Boolean = false,
    val matchInfo: MatchInfo? = null,
    /** 이름 칸 힌트이자, 비워 둔 채 저장할 때 쓸 이름. */
    val lineupNameSuggestion: String? = null,
    val isMatchInfoSheetVisible: Boolean = false,
    val isPlayerQuarterStatusVisible: Boolean = false,
    /** 팀 전체 선수. 출전 현황 표에 쓴다. */
    val roster: ImmutableList<TeamPlayer> = persistentListOf(),
    val isRosterLoaded: Boolean = true,
    /** 출전 차이를 줄이는 교체 제안. */
    val balanceSwap: BalanceSwap? = null,
    val currentFormationId: Int? = null,
    val currentFormationName: String = "",
    val isSaveDialogVisible: Boolean = false,
    val availablePlayers: ImmutableList<TeamPlayer> = persistentListOf(),
    val playerAssignmentState: PlayerAssignmentState = PlayerAssignmentState(),
    val deleteConfirmationState: DeleteConfirmationState = DeleteConfirmationState(),
    val sideEffect: FormationSideEffect? = null,
    val eventSink: (FormationUiEvent) -> Unit,
) : CircuitUiState

@Immutable
data class ShareSheetUiState(
    val content: ShareContent,
    val selection: ShareSelection,
    /** null이 아니면 카드 캡처 중이다. */
    val exportTarget: ShareTarget? = null,
)

@Immutable
sealed interface FormationSideEffect {
    /** 캐시에 저장된 공유 카드 파일을 갤러리에 저장하거나 카카오톡으로 공유한다. */
    data class ExportShareImages(
        val target: ShareTarget,
        val filePaths: ImmutableList<String>,
    ) : FormationSideEffect

    data class ShowToast(
        val message: UiText,
    ) : FormationSideEffect
}

sealed interface FormationUiEvent : CircuitUiEvent {
    data object InitSideEffect : FormationUiEvent

    data object OnBackClick : FormationUiEvent
    data object OnFormationListClick : FormationUiEvent
    data object OnFormationResetClick : FormationUiEvent
    data object OnFormationSaveClick : FormationUiEvent
    data object OnFormationShareClick : FormationUiEvent
    data object OnPlayerQuarterStatusClick : FormationUiEvent

    data object OnRegisterPlayersClick : FormationUiEvent
    data object OnApplyBalanceSwap : FormationUiEvent

    data class OnQuarterChange(
        val quarter: Int,
    ) : FormationUiEvent
    data class OnRefereeNameChange(
        val quarter: Int,
        val refereeName: String,
    ) : FormationUiEvent
    data class OnShareQuarterToggle(val quarter: Int) : FormationUiEvent
    data object OnShareAllQuartersSelect : FormationUiEvent
    data class OnShareExportRequest(val target: ShareTarget) : FormationUiEvent
    data class OnShareExported(val target: ShareTarget, val filePaths: List<String>) : FormationUiEvent
    data object OnDismissShareSheet : FormationUiEvent
    data class OnMatchInfoChange(val matchInfo: MatchInfo?) : FormationUiEvent
    data object OnMatchInfoClick : FormationUiEvent
    data object OnDismissMatchInfoSheet : FormationUiEvent

    data class OnPlayerClick(val slotId: Int) : FormationUiEvent
    data class OnBenchPlayerClick(val playerId: Int) : FormationUiEvent
    data class OnPlayerDragStart(val slotId: Int) : FormationUiEvent
    data class OnPlayerDrag(val slotId: Int, val deltaCoordX: Float, val deltaCoordY: Float) : FormationUiEvent
    data class OnPlayerDragEnd(val slotId: Int, val relativeChipWidth: Float, val relativeChipHeight: Float) : FormationUiEvent

    data class OnAssignPlayer(val playerIdToAssign: Int) : FormationUiEvent
    data object OnUnassignPlayer : FormationUiEvent
    data object OnModifyPlayerClick : FormationUiEvent

    data class OnFormationCardClick(val formationId: Int) : FormationUiEvent
    data class OnFormationNameChange(val name: String) : FormationUiEvent

    data object OnFormationSaveConfirm : FormationUiEvent
    data object OnFormationResetConfirm : FormationUiEvent
    data object OnFormationDeleteConfirm : FormationUiEvent
    data class OnFormationDeleteClick(val formationId: Int) : FormationUiEvent

    data object OnDismissFormationListModal : FormationUiEvent
    data object OnDismissFormationResetDialog : FormationUiEvent
    data object OnDismissPlayerInfoDialog : FormationUiEvent
    data object OnDismissPlayerAssignmentDialog : FormationUiEvent
    data object OnDismissFormationDeleteDialog : FormationUiEvent
    data object OnDismissFormationSaveDialog : FormationUiEvent
}
