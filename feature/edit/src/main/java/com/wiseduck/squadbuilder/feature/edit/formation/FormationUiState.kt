package com.wiseduck.squadbuilder.feature.edit.formation

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.formation.data.BalanceSwap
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
    val isQuarterSelectionDialogVisible: Boolean = false,
    val isPlayerQuarterStatusVisible: Boolean = false,
    /** 팀 전체 선수. 출전 현황 표에 쓴다. */
    val roster: ImmutableList<TeamPlayer> = persistentListOf(),
    /** 출전 차이를 줄이는 교체 제안. 있으면 상단 출전 현황 버튼에 점을 띄운다. */
    val balanceSwap: BalanceSwap? = null,
    val currentFormationId: Int? = null,
    val currentFormationName: String = "",
    val isSaveDialogVisible: Boolean = false,
    val availablePlayers: ImmutableList<TeamPlayer> = persistentListOf(),
    val playerAssignmentState: PlayerAssignmentState = PlayerAssignmentState(),
    val deleteConfirmationState: DeleteConfirmationState = DeleteConfirmationState(),
    val isCapturing: Boolean = false,
    val totalQuartersToCapture: Int = 0,
    val currentCaptureQuarter: Int? = null,
    val sideEffect: FormationSideEffect? = null,
    val eventSink: (FormationUiEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface FormationSideEffect {
    data class CaptureFormation(
        val quarter: Int,
        val onCaptureUri: (Int, Uri?) -> Unit,
    ) : FormationSideEffect

    data class ShareMultipleImages(
        val imageUris: ImmutableList<Uri>,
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
    data object OnApplyBalanceSwap : FormationUiEvent

    data class OnSelectQuartersToShare(
        val quarters: Set<Int>,
    ) : FormationUiEvent
    data class OnQuarterChange(
        val quarter: Int,
    ) : FormationUiEvent
    data class OnRefereeNameChange(
        val quarter: Int,
        val refereeName: String,
    ) : FormationUiEvent
    data class OnCaptureComplete(
        val quarter: Int,
        val uri: Uri?,
    ) : FormationUiEvent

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

    data object OnDismissQuarterSelectionDialog : FormationUiEvent
    data object OnDismissFormationListModal : FormationUiEvent
    data object OnDismissFormationResetDialog : FormationUiEvent
    data object OnDismissPlayerInfoDialog : FormationUiEvent
    data object OnDismissPlayerAssignmentDialog : FormationUiEvent
    data object OnDismissFormationDeleteDialog : FormationUiEvent
    data object OnDismissFormationSaveDialog : FormationUiEvent
}
