package com.wiseduck.squadbuilder.feature.edit.formation

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.common.analytics.AnalyticsService
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.FormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RecentFormationRepository
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.FormationSaveModel
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.PlacementSaveModel
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.asEmptySlot
import com.wiseduck.squadbuilder.feature.edit.formation.data.assignedCountByQuarter
import com.wiseduck.squadbuilder.feature.edit.formation.data.createDefaultPlayers
import com.wiseduck.squadbuilder.feature.edit.formation.data.getPositionForCoordinates
import com.wiseduck.squadbuilder.feature.edit.formation.data.mergeWithDefaultSlots
import com.wiseduck.squadbuilder.feature.edit.formation.data.playedQuartersByPlayer
import com.wiseduck.squadbuilder.feature.edit.formation.data.suggestBalanceSwap
import com.wiseduck.squadbuilder.feature.edit.formation.data.withPlayerInSlot
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.launch

class FormationPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: FormationScreen,
    private val formationRepository: FormationRepository,
    private val recentFormationRepository: RecentFormationRepository,
    private val playerRepository: PlayerRepository,
    private val analyticsService: AnalyticsService,
) : Presenter<FormationUiState> {

    @CircuitInject(FormationScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            screen: FormationScreen,
            navigator: Navigator,
        ): FormationPresenter
    }

    private companion object {
        const val FORMATION_SHARE_SUCCESS = "formation_share_success"
        const val TOTAL_IMAGES = "total_images"
    }

    @Composable
    override fun present(): FormationUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<FormationSideEffect?>(null) }

        var isLoading by remember { mutableStateOf(false) }
        var isCapturing by remember { mutableStateOf(false) }
        var isSaveDialogVisible by rememberRetained { mutableStateOf(false) }
        var isListModalVisible by rememberRetained { mutableStateOf(false) }
        var isResetConfirmDialogVisible by rememberRetained { mutableStateOf(false) }
        var isPlayerQuarterStatusVisible by rememberRetained { mutableStateOf(false) }
        var isQuarterSelectionDialogVisible by rememberRetained { mutableStateOf(false) }

        val teamId = screen.teamId
        val teamName = screen.teamName
        var allPlacements by rememberRetained {
            mutableStateOf(persistentMapOf<Int, PersistentList<Placement>>())
        }
        var allReferees by rememberRetained { mutableStateOf(persistentMapOf<Int, String>()) }
        var formationList by rememberRetained { mutableStateOf(persistentListOf<FormationListItem>()) }
        var players by rememberRetained { mutableStateOf(persistentListOf<Placement>()) }
        var availablePlayers by rememberRetained { mutableStateOf(persistentListOf<TeamPlayer>()) }
        var selectedSlotId by rememberRetained { mutableStateOf<Int?>(null) }
        var selectedBenchPlayerId by rememberRetained { mutableStateOf<Int?>(null) }

        var currentQuarter by rememberRetained { mutableIntStateOf(1) }
        var currentFormationId by rememberRetained { mutableStateOf<Int?>(null) }
        var currentFormationName by rememberRetained { mutableStateOf("") }
        val formationDefaultName = stringResource(R.string.formation_default_name)
        var sharingQuarters by remember { mutableStateOf(emptyList<Int>()) }
        var capturedUris by remember { mutableStateOf(mapOf<Int, Uri>()) }
        var totalQuartersToCapture by remember { mutableIntStateOf(0) }
        var currentCaptureQuarter by remember { mutableStateOf<Int?>(null) }

        var draggedPlayerInitialPosition by remember { mutableStateOf<Placement?>(null) }
        var playerAssignmentState by rememberRetained { mutableStateOf(PlayerAssignmentState()) }
        var deleteConfirmationState by rememberRetained { mutableStateOf(DeleteConfirmationState()) }

        LaunchedEffect(Unit) {
            playerRepository.getTeamPlayers(screen.teamId)
                .onSuccess {
                    availablePlayers = it.toPersistentList()
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }

            if (allPlacements.isEmpty()) {
                allPlacements = persistentMapOf(
                    1 to createDefaultPlayers(1).toPersistentList(),
                    2 to createDefaultPlayers(2).toPersistentList(),
                    3 to createDefaultPlayers(3).toPersistentList(),
                    4 to createDefaultPlayers(4).toPersistentList(),
                )

                players = allPlacements[currentQuarter]!!
            }
        }

        fun onQuarterCaptureFinished(quarter: Int, uri: Uri?) {
            if (uri != null) {
                capturedUris = capturedUris + (quarter to uri)
            }

            currentCaptureQuarter = null

            val remainingQuarters = sharingQuarters.filter { it > quarter }.sorted()

            if (remainingQuarters.isNotEmpty()) {
                val nextQuarter = remainingQuarters.first()

                currentQuarter = nextQuarter
                players = allPlacements[nextQuarter]!!

                currentCaptureQuarter = nextQuarter
            } else {
                isCapturing = false
                val urisToSend = sharingQuarters.mapNotNull { capturedUris[it] }

                if (urisToSend.size == totalQuartersToCapture && urisToSend.isNotEmpty()) {
                    analyticsService.logEvent(
                        FORMATION_SHARE_SUCCESS,
                        params =
                        mapOf(
                            TOTAL_IMAGES to urisToSend.size,
                        ),
                    )
                    sideEffect = FormationSideEffect.ShareMultipleImages(urisToSend.toPersistentList())
                } else {
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.multiple_share_capture_error))
                }
            }
        }

        fun resetFormation() {
            allPlacements = persistentMapOf(
                1 to createDefaultPlayers(1).toPersistentList(),
                2 to createDefaultPlayers(2).toPersistentList(),
                3 to createDefaultPlayers(3).toPersistentList(),
                4 to createDefaultPlayers(4).toPersistentList(),
            )
            players = allPlacements[currentQuarter]!!

            currentFormationId = null
            currentFormationName = ""
            isResetConfirmDialogVisible = false
        }

        suspend fun getFormationList() {
            formationRepository.getFormationList(teamId)
                .onSuccess { list ->
                    formationList = list.toPersistentList()
                    isListModalVisible = true
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        fun buildFormationSaveRequest(formationDefaultName: String): FormationSaveModel {
            val placements =
                allPlacements.flatMap { (quarter, players) ->
                    players.mapNotNull { placement ->
                        placement.playerId?.let { playerId ->
                            PlacementSaveModel(playerId, quarter, (placement.coordX * 1000).toInt(), (placement.coordY * 1000).toInt())
                        }
                    }
                }

            val refereesMap = allReferees.mapKeys { (quarter, _) ->
                quarter.toString()
            }

            return FormationSaveModel(
                teamId = teamId,
                name = currentFormationName.ifBlank { formationDefaultName },
                placements = placements,
                referees = refereesMap,
            )
        }

        suspend fun createFormation(request: FormationSaveModel) {
            formationRepository.createFormation(request)
                .onSuccess {
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.success_toast_message))
                    formationRepository.getFormationList(teamId)
                        .onSuccess { list ->
                            formationList = list.toPersistentList()
                            // 생성 API가 id를 돌려주지 않아서, 목록에서 가장 최근(가장 큰 id) 항목을 방금 만든 것으로 본다
                            list.maxByOrNull { it.formationId }?.let { created ->
                                recentFormationRepository.record(teamId, teamName, created.formationId, created.name)
                            }
                        }
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        suspend fun updateFormation(request: FormationSaveModel) {
            val formationId = currentFormationId!!
            formationRepository.updateFormation(formationId, request)
                .onSuccess {
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.success_toast_message))
                    recentFormationRepository.record(teamId, teamName, formationId, request.name)
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        suspend fun deleteFormation(formationId: Int) {
            formationRepository.deleteFormation(formationId)
                .onSuccess {
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.success_toast_message))
                    formationList = formationList.mutate { list ->
                        list.removeIf { it.formationId == formationId }
                    }
                    if (currentFormationId == formationId) {
                        currentFormationId = null
                        currentFormationName = ""
                    }
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        suspend fun changeFormation(formationId: Int) {
            formationRepository.getFormationDetail(formationId)
                .onSuccess { formationDetail ->
                    val loadedByQuarter = formationDetail.placements.groupBy { it.quarter }

                    allPlacements = (1..4).associateWith { quarter ->
                        mergeWithDefaultSlots(
                            quarter = quarter,
                            loaded = loadedByQuarter[quarter].orEmpty(),
                        ).toPersistentList()
                    }.toPersistentMap()

                    players = allPlacements.getValue(currentQuarter)
                    selectedSlotId = null

                    allReferees = formationDetail.referees
                        .mapKeys { (quarter, _) -> quarter.toIntOrNull() ?: 0 }
                        .filterKeys { it != 0 }
                        .toPersistentMap()

                    currentFormationId = formationDetail.formationId
                    currentFormationName = formationDetail.name
                    isListModalVisible = false
                    recentFormationRepository.record(teamId, teamName, formationDetail.formationId, formationDetail.name)
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        // 홈의 "이어서 짜기"로 들어오면 저장된 포메이션을 바로 불러온다. 이미 불러왔으면(화면 복귀 등) 다시 부르지 않는다.
        LaunchedEffect(screen.initialFormationId) {
            val initialFormationId = screen.initialFormationId
            if (initialFormationId != null && currentFormationId == null) {
                changeFormation(initialFormationId)
            }
        }

        fun handleEvent(event: FormationUiEvent) {
            // 쿼터·포메이션이 바뀌면 벤치 선택은 의미가 없어지므로 해제한다
            if (event is FormationUiEvent.OnQuarterChange ||
                event is FormationUiEvent.OnFormationCardClick ||
                event == FormationUiEvent.OnFormationResetConfirm
            ) {
                selectedBenchPlayerId = null
            }

            when (event) {
                is FormationUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                FormationUiEvent.OnBackClick -> {
                    navigator.pop()
                }

                FormationUiEvent.OnFormationResetClick -> {
                    isResetConfirmDialogVisible = true
                }

                is FormationUiEvent.OnFormationShareClick -> {
                    isQuarterSelectionDialogVisible = true
                }

                FormationUiEvent.OnFormationSaveClick -> {
                    val isCurrentQuarterFullyAssigned =
                        players.size == 11 &&
                            players.all { it.playerId != null }

                    if (isCurrentQuarterFullyAssigned) {
                        isSaveDialogVisible = true
                    } else {
                        sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.formation_save_alert))
                    }
                }

                FormationUiEvent.OnPlayerQuarterStatusClick -> {
                    isPlayerQuarterStatusVisible = !isPlayerQuarterStatusVisible
                }

                FormationUiEvent.OnApplyBalanceSwap -> {
                    val latest = allPlacements.put(currentQuarter, players)
                    val swap = suggestBalanceSwap(availablePlayers, latest)
                    val lineup = swap?.let { latest[it.quarter] }
                    val slotId = lineup?.firstOrNull { it.playerId == swap.outPlayer.id }?.slotId
                    if (swap != null && lineup != null && slotId != null) {
                        val updated = lineup.withPlayerInSlot(slotId, swap.inPlayer)
                        allPlacements = latest.put(swap.quarter, updated)
                        if (swap.quarter == currentQuarter) players = updated
                        sideEffect = FormationSideEffect.ShowToast(
                            UiText.StringResource(R.string.quarter_status_applied, swap.quarter, swap.inPlayer.name),
                        )
                    }
                }

                is FormationUiEvent.OnSelectQuartersToShare -> {
                    isQuarterSelectionDialogVisible = false
                    val quarterList = event.quarters.sorted().toList()

                    if (quarterList.isNotEmpty()) {
                        Log.d("SHARE_IMAGE", "handleEvent: $quarterList")
                        sharingQuarters = quarterList
                        totalQuartersToCapture = quarterList.size
                        capturedUris = emptyMap()
                        isCapturing = true
                        currentQuarter = quarterList.first()
                        players = allPlacements[currentQuarter]!!

                        currentCaptureQuarter = currentQuarter
                    } else {
                        sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.multiple_share_quarter_selection_alert))
                    }
                }

                is FormationUiEvent.OnCaptureComplete -> {
                    onQuarterCaptureFinished(event.quarter, event.uri)
                }

                FormationUiEvent.OnFormationResetConfirm -> {
                    resetFormation()
                }

                is FormationUiEvent.OnQuarterChange -> {
                    currentQuarter = event.quarter
                    players = allPlacements[currentQuarter] ?: createDefaultPlayers(currentQuarter).toPersistentList()
                    selectedSlotId = null
                }

                FormationUiEvent.OnFormationListClick -> {
                    scope.launch {
                        getFormationList()
                    }
                }

                is FormationUiEvent.OnFormationCardClick -> {
                    scope.launch {
                        changeFormation(event.formationId)
                    }
                }

                is FormationUiEvent.OnFormationNameChange -> {
                    currentFormationName = event.name
                }

                is FormationUiEvent.OnRefereeNameChange -> {
                    allReferees = allReferees.put(event.quarter, event.refereeName)
                }

                is FormationUiEvent.OnBenchPlayerClick -> {
                    selectedBenchPlayerId = if (selectedBenchPlayerId == event.playerId) null else event.playerId
                    selectedSlotId = null
                }

                is FormationUiEvent.OnPlayerClick -> {
                    val clickedSlot = players.find { it.slotId == event.slotId }
                    val benchPlayer = selectedBenchPlayerId?.let { id -> availablePlayers.find { it.id == id } }
                    if (clickedSlot != null && benchPlayer != null) {
                        // 벤치 → 피치 탭 교체
                        players = players.withPlayerInSlot(clickedSlot.slotId, benchPlayer)
                        allPlacements = allPlacements.put(currentQuarter, players)
                        selectedBenchPlayerId = null
                    } else if (clickedSlot != null) {
                        if (clickedSlot.playerId == null) {
                            playerAssignmentState = PlayerAssignmentState(
                                isDialogVisible = true,
                                slotId = clickedSlot.slotId,
                            )
                        } else {
                            selectedSlotId = if (selectedSlotId == event.slotId) null else event.slotId
                        }
                    }
                }

                is FormationUiEvent.OnPlayerDragStart -> {
                    draggedPlayerInitialPosition = players.find { it.slotId == event.slotId }
                }

                is FormationUiEvent.OnPlayerDrag -> {
                    players = players.mutate { list ->
                        val index = list.indexOfFirst { it.slotId == event.slotId }
                        if (index != -1) {
                            val player = list[index]
                            list[index] = player.copy(
                                coordX = (player.coordX + event.deltaCoordX).coerceIn(0f, 1f),
                                coordY = (player.coordY + event.deltaCoordY).coerceIn(0f, 1f),
                            )
                        }
                    }

                    allPlacements = allPlacements.put(currentQuarter, players)
                }

                is FormationUiEvent.OnPlayerDragEnd -> {
                    val draggedPlayer = players.find { it.slotId == event.slotId }
                    val initialPos = draggedPlayerInitialPosition

                    if (draggedPlayer != null && initialPos != null) {
                        val overlappedPlayer =
                            players.firstOrNull { otherPlayer ->
                                if (otherPlayer.slotId == draggedPlayer.slotId) {
                                    false
                                } else {
                                    val draggedLeft = draggedPlayer.coordX - event.relativeChipWidth / 2
                                    val draggedRight = draggedPlayer.coordX + event.relativeChipWidth / 2
                                    val draggedTop = draggedPlayer.coordY - event.relativeChipHeight / 2
                                    val draggedBottom = draggedPlayer.coordY + event.relativeChipHeight / 2

                                    val otherLeft = otherPlayer.coordX - event.relativeChipWidth / 2
                                    val otherRight = otherPlayer.coordX + event.relativeChipWidth / 2
                                    val otherTop = otherPlayer.coordY - event.relativeChipHeight / 2
                                    val otherBottom = otherPlayer.coordY + event.relativeChipHeight / 2

                                    draggedLeft < otherRight && draggedRight > otherLeft &&
                                        draggedTop < otherBottom && draggedBottom > otherTop
                                }
                            }

                        players = players.mutate { list ->
                            if (overlappedPlayer != null) {
                                val dIdx = list.indexOfFirst { it.slotId == draggedPlayer.slotId }
                                val oIdx = list.indexOfFirst { it.slotId == overlappedPlayer.slotId }
                                if (dIdx != -1 && oIdx != -1) {
                                    list[oIdx] = list[oIdx].copy(
                                        coordX = initialPos.coordX,
                                        coordY = initialPos.coordY,
                                        playerPosition = getPositionForCoordinates(initialPos.coordX, initialPos.coordY),
                                    )
                                    list[dIdx] = list[dIdx].copy(
                                        coordX = overlappedPlayer.coordX,
                                        coordY = overlappedPlayer.coordY,
                                        playerPosition = getPositionForCoordinates(overlappedPlayer.coordX, overlappedPlayer.coordY),
                                    )
                                }
                            } else {
                                val index = list.indexOfFirst { it.slotId == draggedPlayer.slotId }
                                if (index != -1) {
                                    list[index] = list[index].copy(
                                        playerPosition = getPositionForCoordinates(list[index].coordX, list[index].coordY),
                                    )
                                }
                            }
                        }
                    }
                    draggedPlayerInitialPosition = null
                    allPlacements = allPlacements.put(currentQuarter, players)
                }

                FormationUiEvent.OnModifyPlayerClick -> {
                    if (selectedSlotId != null) {
                        playerAssignmentState = PlayerAssignmentState(isDialogVisible = true, slotId = selectedSlotId)
                    }
                    selectedSlotId = null
                }

                is FormationUiEvent.OnAssignPlayer -> {
                    val targetSlotId = playerAssignmentState.slotId
                    val playerToAssign = availablePlayers.find { it.id == event.playerIdToAssign }

                    if (targetSlotId != null && playerToAssign != null) {
                        players = players.withPlayerInSlot(targetSlotId, playerToAssign)
                    }
                    playerAssignmentState = PlayerAssignmentState(isDialogVisible = false, slotId = null)

                    allPlacements = allPlacements.put(currentQuarter, players)
                }

                FormationUiEvent.OnUnassignPlayer -> {
                    val targetSlotId = selectedSlotId
                    if (targetSlotId != null) {
                        players = players.mutate { list ->
                            val index = list.indexOfFirst { it.slotId == targetSlotId }
                            if (index != -1) {
                                list[index] = list[index].asEmptySlot()
                            }
                        }
                    }
                    selectedSlotId = null
                    allPlacements = allPlacements.put(currentQuarter, players)
                }

                is FormationUiEvent.OnFormationDeleteClick -> {
                    deleteConfirmationState = DeleteConfirmationState(isDialogVisible = true, formationIdToDelete = event.formationId)
                }

                FormationUiEvent.OnFormationDeleteConfirm -> {
                    val formationId = deleteConfirmationState.formationIdToDelete

                    if (formationId != null) {
                        scope.launch {
                            deleteFormation(formationId)
                        }
                    }

                    deleteConfirmationState = DeleteConfirmationState()
                }

                FormationUiEvent.OnFormationSaveConfirm -> {
                    isSaveDialogVisible = false
                    scope.launch {
                        isLoading = true
                        try {
                            val request = buildFormationSaveRequest(formationDefaultName)

                            if (currentFormationId != null) {
                                updateFormation(request)
                            } else {
                                createFormation(request)
                            }
                        } finally {
                            isLoading = false
                        }
                    }
                }

                FormationUiEvent.OnDismissPlayerAssignmentDialog -> {
                    playerAssignmentState = PlayerAssignmentState(isDialogVisible = false, slotId = null)
                }

                FormationUiEvent.OnDismissFormationDeleteDialog -> {
                    deleteConfirmationState = DeleteConfirmationState()
                }

                FormationUiEvent.OnDismissPlayerInfoDialog -> {
                    selectedSlotId = null
                }

                FormationUiEvent.OnDismissFormationListModal -> {
                    isListModalVisible = false
                }

                FormationUiEvent.OnDismissFormationResetDialog -> {
                    isResetConfirmDialogVisible = false
                }

                FormationUiEvent.OnDismissFormationSaveDialog -> {
                    isSaveDialogVisible = false
                }

                FormationUiEvent.OnDismissQuarterSelectionDialog -> {
                    isQuarterSelectionDialogVisible = false
                }
            }
        }

        // 현재 쿼터는 편집 중인 players가 allPlacements보다 최신일 수 있어서 덮어쓴 뒤 계산한다
        val playedQuarters = remember(allPlacements, players, currentQuarter) {
            playedQuartersByPlayer(allPlacements.put(currentQuarter, players))
        }

        val balanceSwap = remember(allPlacements, players, currentQuarter, availablePlayers) {
            suggestBalanceSwap(availablePlayers, allPlacements.put(currentQuarter, players))
        }

        val assignedCountByQuarter = remember(allPlacements, players, currentQuarter) {
            assignedCountByQuarter(allPlacements.put(currentQuarter, players)).toImmutableMap()
        }

        val assignedPlayerIds = players.mapNotNull { it.playerId }.toSet()
        val filteredAvailablePlayers = availablePlayers.filter { it.id !in assignedPlayerIds }.toPersistentList()

        return FormationUiState(
            teamId = teamId,
            teamName = teamName,
            isLoading = isLoading,
            currentQuarter = currentQuarter,
            allReferees = allReferees,
            formationList = formationList,
            isListModalVisible = isListModalVisible,
            isQuarterSelectionDialogVisible = isQuarterSelectionDialogVisible,
            isPlayerQuarterStatusVisible = isPlayerQuarterStatusVisible,
            roster = availablePlayers,
            balanceSwap = balanceSwap,
            players = players,
            playedQuarters = playedQuarters,
            assignedCountByQuarter = assignedCountByQuarter,
            selectedBenchPlayerId = selectedBenchPlayerId,
            selectedSlotId = selectedSlotId,
            draggedPlayerInitialPosition = draggedPlayerInitialPosition,
            isResetConfirmDialogVisible = isResetConfirmDialogVisible,
            currentFormationId = currentFormationId,
            currentFormationName = currentFormationName,
            isSaveDialogVisible = isSaveDialogVisible,
            availablePlayers = filteredAvailablePlayers,
            playerAssignmentState = playerAssignmentState,
            deleteConfirmationState = deleteConfirmationState,
            isCapturing = isCapturing,
            totalQuartersToCapture = totalQuartersToCapture,
            currentCaptureQuarter = currentCaptureQuarter,
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
