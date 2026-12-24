package com.wiseduck.squadbuilder.feature.edit.formation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.stringResource
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.common.analytics.AnalyticsEvents
import com.wiseduck.squadbuilder.core.common.analytics.AnalyticsService
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.FormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RecentFormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RecentShareRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.FormationSaveModel
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.LineupSnapshot
import com.wiseduck.squadbuilder.feature.edit.formation.data.asEmptySlot
import com.wiseduck.squadbuilder.feature.edit.formation.data.assignedCountByQuarter
import com.wiseduck.squadbuilder.feature.edit.formation.data.benchFor
import com.wiseduck.squadbuilder.feature.edit.formation.data.createDefaultPlayers
import com.wiseduck.squadbuilder.feature.edit.formation.data.getPositionForCoordinates
import com.wiseduck.squadbuilder.feature.edit.formation.data.lineupSnapshot
import com.wiseduck.squadbuilder.feature.edit.formation.data.mergeWithDefaultSlots
import com.wiseduck.squadbuilder.feature.edit.formation.data.nextSlotToFill
import com.wiseduck.squadbuilder.feature.edit.formation.data.normalized
import com.wiseduck.squadbuilder.feature.edit.formation.data.playedQuartersByPlayer
import com.wiseduck.squadbuilder.feature.edit.formation.data.suggestBalanceSwap
import com.wiseduck.squadbuilder.feature.edit.formation.data.suggestLineupName
import com.wiseduck.squadbuilder.feature.edit.formation.data.thumbnailPoints
import com.wiseduck.squadbuilder.feature.edit.formation.data.toSaveModels
import com.wiseduck.squadbuilder.feature.edit.formation.data.withPlayerInSlot
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareSelection
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareTarget
import com.wiseduck.squadbuilder.feature.edit.formation.share.buildShareContent
import com.wiseduck.squadbuilder.feature.edit.formation.share.imageCount
import com.wiseduck.squadbuilder.feature.edit.formation.share.toggle
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import com.wiseduck.squadbuilder.feature.screens.PlayerScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FormationPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: FormationScreen,
    private val formationRepository: FormationRepository,
    private val recentFormationRepository: RecentFormationRepository,
    private val recentShareRepository: RecentShareRepository,
    private val playerRepository: PlayerRepository,
    private val analyticsService: AnalyticsService,
    private val remoteConfigRepository: RemoteConfigRepository,
) : Presenter<FormationUiState> {

    @CircuitInject(FormationScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            screen: FormationScreen,
            navigator: Navigator,
        ): FormationPresenter
    }

    @Composable
    override fun present(): FormationUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<FormationSideEffect?>(null) }

        var isLoading by remember { mutableStateOf(false) }
        var isSaveDialogVisible by rememberRetained { mutableStateOf(false) }
        var isListModalVisible by rememberRetained { mutableStateOf(false) }
        var isResetConfirmDialogVisible by rememberRetained { mutableStateOf(false) }
        var isPlayerQuarterStatusVisible by rememberRetained { mutableStateOf(false) }
        var isShareSheetVisible by rememberRetained { mutableStateOf(false) }
        var shareSelection by rememberRetained { mutableStateOf<ShareSelection>(ShareSelection.Quarters(persistentSetOf(1, 2, 3, 4))) }
        var shareExportTarget by remember { mutableStateOf<ShareTarget?>(null) }

        val teamId = screen.teamId
        val teamName = screen.teamName
        var allPlacements by rememberRetained {
            mutableStateOf(persistentMapOf<Int, PersistentList<Placement>>())
        }
        var allReferees by rememberRetained { mutableStateOf(persistentMapOf<Int, String>()) }
        var formationList by rememberRetained { mutableStateOf(persistentListOf<FormationListItem>()) }
        var players by rememberRetained { mutableStateOf(persistentListOf<Placement>()) }
        var availablePlayers by rememberRetained { mutableStateOf(persistentListOf<TeamPlayer>()) }
        var isRosterLoaded by rememberRetained { mutableStateOf(false) }
        var selectedSlotId by rememberRetained { mutableStateOf<Int?>(null) }
        var selectedBenchPlayerId by rememberRetained { mutableStateOf<Int?>(null) }

        var currentQuarter by rememberRetained { mutableIntStateOf(screen.initialQuarter?.coerceIn(1, 4) ?: 1) }
        val isMatchScheduleEnabled = remember { remoteConfigRepository.getFeatureFlags().matchSchedule }
        var matchInfo by rememberRetained { mutableStateOf<MatchInfo?>(null) }
        // 저장된 경기 정보를 사용자가 지웠으면 다음 저장 때 서버에서도 지운다
        // 이번 화면에서 경기 정보를 고쳤으면 저장할 때 통째로 바꾼다(clearMatch = 교체)
        var isMatchInfoEdited by rememberRetained { mutableStateOf(false) }
        var isMatchInfoSheetVisible by rememberRetained { mutableStateOf(screen.openMatchInfo && isMatchScheduleEnabled) }
        var currentFormationId by rememberRetained { mutableStateOf<Int?>(null) }
        var currentFormationName by rememberRetained { mutableStateOf("") }
        val formationDefaultName = stringResource(R.string.formation_default_name)
        var savedSnapshot by rememberRetained { mutableStateOf(LineupSnapshot()) }
        var isLeaveDialogVisible by rememberRetained { mutableStateOf(false) }
        var isLeavingAfterSave by rememberRetained { mutableStateOf(false) }

        var draggedPlayerInitialPosition by remember { mutableStateOf<Placement?>(null) }
        var deleteConfirmationState by rememberRetained { mutableStateOf(DeleteConfirmationState()) }

        LaunchedEffect(Unit) {
            playerRepository.getTeamPlayers(screen.teamId)
                .onSuccess {
                    availablePlayers = it.toPersistentList()
                    isRosterLoaded = true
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

        fun currentSnapshot(): LineupSnapshot = lineupSnapshot(
            placementsByQuarter = allPlacements.put(currentQuarter, players),
            referees = allReferees,
            name = currentFormationName,
            matchInfo = matchInfo.takeIf { isMatchScheduleEnabled },
        )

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
            matchInfo = null
            isMatchInfoEdited = false
            isResetConfirmDialogVisible = false
            savedSnapshot = currentSnapshot()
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
            val refereesMap = allReferees.mapKeys { (quarter, _) ->
                quarter.toString()
            }

            return FormationSaveModel(
                teamId = teamId,
                name = currentFormationName.trim().ifBlank { suggestLineupName(matchInfo) ?: formationDefaultName },
                placements = allPlacements.toSaveModels(),
                referees = refereesMap,
                matchInfo = matchInfo?.normalized().takeIf { isMatchScheduleEnabled },
                clearMatch = isMatchScheduleEnabled && isMatchInfoEdited,
            )
        }

        suspend fun createFormation(request: FormationSaveModel) {
            val saving = currentSnapshot().copy(name = request.name)
            formationRepository.createFormation(request)
                .onSuccess { createdId ->
                    savedSnapshot = saving
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.success_toast_message))
                    // 방금 만든 포메이션을 현재 포메이션으로 잡아서, 다시 저장하면 새로 만들지 않고 수정되게 한다
                    currentFormationId = createdId
                    currentFormationName = request.name
                    recentFormationRepository.record(teamId, teamName, createdId, request.name)
                    formationRepository.getFormationList(teamId)
                        .onSuccess { list -> formationList = list.toPersistentList() }
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = FormationSideEffect.ShowToast(it) })
                }
        }

        suspend fun updateFormation(request: FormationSaveModel) {
            val formationId = currentFormationId!!
            val saving = currentSnapshot().copy(name = request.name)
            formationRepository.updateFormation(formationId, request)
                .onSuccess {
                    savedSnapshot = saving
                    sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.success_toast_message))
                    currentFormationName = request.name
                    isMatchInfoEdited = false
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
                        savedSnapshot = LineupSnapshot()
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
                    matchInfo = formationDetail.matchInfo
                    isMatchInfoEdited = false
                    isListModalVisible = false
                    savedSnapshot = currentSnapshot()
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

        fun openSaveSheet() {
            val isCurrentQuarterFullyAssigned = players.size == 11 && players.all { it.playerId != null }
            if (isCurrentQuarterFullyAssigned) {
                isSaveDialogVisible = true
            } else {
                isLeavingAfterSave = false
                sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.formation_save_alert))
            }
        }

        fun handleEvent(event: FormationUiEvent) {
            when (event) {
                is FormationUiEvent.OnQuarterChange,
                is FormationUiEvent.OnFormationCardClick,
                FormationUiEvent.OnPitchClick,
                FormationUiEvent.OnApplyBalanceSwap,
                FormationUiEvent.OnFormationResetConfirm,
                -> {
                    selectedBenchPlayerId = null
                    selectedSlotId = null
                }

                else -> Unit
            }

            when (event) {
                is FormationUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                FormationUiEvent.OnBackClick -> {
                    if (currentSnapshot() == savedSnapshot) navigator.pop() else isLeaveDialogVisible = true
                }

                FormationUiEvent.OnLeaveWithoutSaving -> {
                    isLeaveDialogVisible = false
                    navigator.pop()
                }

                FormationUiEvent.OnSaveBeforeLeaving -> {
                    isLeaveDialogVisible = false
                    isLeavingAfterSave = true
                    openSaveSheet()
                }

                FormationUiEvent.OnDismissLeaveDialog -> {
                    isLeaveDialogVisible = false
                }

                FormationUiEvent.OnFormationResetClick -> {
                    isResetConfirmDialogVisible = true
                }

                is FormationUiEvent.OnFormationShareClick -> {
                    shareSelection = ShareSelection.Quarters(persistentSetOf(1, 2, 3, 4))
                    isShareSheetVisible = true
                }

                is FormationUiEvent.OnShareQuarterToggle -> {
                    shareSelection = shareSelection.toggle(event.quarter)
                }

                FormationUiEvent.OnShareAllQuartersSelect -> {
                    shareSelection = ShareSelection.AllQuarters
                }

                is FormationUiEvent.OnShareExportRequest -> {
                    if (shareSelection.imageCount > 0) shareExportTarget = event.target
                }

                is FormationUiEvent.OnShareExported -> {
                    shareExportTarget = null
                    if (event.filePaths.isEmpty()) {
                        sideEffect = FormationSideEffect.ShowToast(UiText.StringResource(R.string.multiple_share_capture_error))
                    } else {
                        analyticsService.logEvent(
                            AnalyticsEvents.FormationShareSuccess.NAME,
                            params = mapOf(AnalyticsEvents.FormationShareSuccess.TOTAL_IMAGES to event.filePaths.size),
                        )
                        // 저장된 라인업만 홈의 "최근 공유한 라인업"에 남긴다(다시 열 수 있어야 하므로)
                        val formationId = currentFormationId
                        if (formationId != null) {
                            val latest = allPlacements.put(currentQuarter, players)
                            scope.launch {
                                recentShareRepository.record(
                                    RecentSharedLineup(
                                        teamId = teamId,
                                        teamName = teamName,
                                        formationId = formationId,
                                        formationName = currentFormationName.ifBlank { formationDefaultName },
                                        quarterCount = latest.values.count { quarter -> quarter.any { it.playerId != null } },
                                        sharedAtMillis = System.currentTimeMillis(),
                                        points = latest.thumbnailPoints(),
                                    ),
                                )
                            }
                        }
                        sideEffect = FormationSideEffect.ExportShareImages(event.target, event.filePaths.toPersistentList())
                    }
                }

                is FormationUiEvent.OnMatchInfoChange -> {
                    // 입력 중에는 그대로 두고(띄어쓰기 유지) 저장할 때 정리한다
                    matchInfo = event.matchInfo?.takeUnless { it.isEmpty }
                    isMatchInfoEdited = true
                }

                FormationUiEvent.OnMatchInfoClick -> {
                    if (isMatchScheduleEnabled) isMatchInfoSheetVisible = true
                }

                FormationUiEvent.OnDismissMatchInfoSheet -> {
                    isMatchInfoSheetVisible = false
                }

                FormationUiEvent.OnDismissShareSheet -> {
                    if (shareExportTarget == null) isShareSheetVisible = false
                }

                FormationUiEvent.OnFormationSaveClick -> {
                    openSaveSheet()
                }

                FormationUiEvent.OnRegisterPlayersClick -> {
                    navigator.goTo(
                        PlayerScreen(
                            teamId = screen.teamId,
                            teamName = screen.teamName,
                            playerCount = 0,
                            openAddSheet = true,
                        ),
                    )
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

                FormationUiEvent.OnFormationResetConfirm -> {
                    resetFormation()
                }

                is FormationUiEvent.OnQuarterChange -> {
                    currentQuarter = event.quarter
                    players = allPlacements[currentQuarter] ?: createDefaultPlayers(currentQuarter).toPersistentList()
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
                    val selectedSlot = players.find { it.slotId == selectedSlotId }
                    val benchPlayer = availablePlayers.find { it.id == event.playerId }
                    if (selectedSlot != null && benchPlayer != null) {
                        players = players.withPlayerInSlot(selectedSlot.slotId, benchPlayer)
                        allPlacements = allPlacements.put(currentQuarter, players)
                        selectedSlotId = if (selectedSlot.playerId == null) {
                            players.nextSlotToFill(selectedSlot.slotId, availablePlayers)
                        } else {
                            null
                        }
                    } else {
                        selectedBenchPlayerId = if (selectedBenchPlayerId == event.playerId) null else event.playerId
                    }
                }

                FormationUiEvent.OnPitchClick -> Unit

                is FormationUiEvent.OnPlayerClick -> {
                    val clickedSlot = players.find { it.slotId == event.slotId }
                    val benchPlayer = selectedBenchPlayerId?.let { id -> availablePlayers.find { it.id == id } }
                    if (clickedSlot != null && benchPlayer != null) {
                        // 벤치 → 피치 탭 교체
                        players = players.withPlayerInSlot(clickedSlot.slotId, benchPlayer)
                        allPlacements = allPlacements.put(currentQuarter, players)
                        selectedBenchPlayerId = null
                    } else if (clickedSlot != null && availablePlayers.isNotEmpty()) {
                        selectedSlotId = if (selectedSlotId == event.slotId) null else event.slotId
                    }
                }

                is FormationUiEvent.OnPlayerDragStart -> {
                    selectedSlotId = null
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
                        val canLeave = isLeavingAfterSave && currentSnapshot() == savedSnapshot
                        isLeavingAfterSave = false
                        if (canLeave) {
                            snapshotFlow { sideEffect }.first { it == null }
                            navigator.pop()
                        }
                    }
                }

                FormationUiEvent.OnDismissFormationDeleteDialog -> {
                    deleteConfirmationState = DeleteConfirmationState()
                }

                FormationUiEvent.OnDismissFormationListModal -> {
                    isListModalVisible = false
                }

                FormationUiEvent.OnDismissFormationResetDialog -> {
                    isResetConfirmDialogVisible = false
                }

                FormationUiEvent.OnDismissFormationSaveDialog -> {
                    isSaveDialogVisible = false
                    isLeavingAfterSave = false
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

        val shareContent =
            remember(isShareSheetVisible, allPlacements, players, currentQuarter, availablePlayers, allReferees, currentFormationName, matchInfo) {
                if (!isShareSheetVisible) {
                    null
                } else {
                    buildShareContent(
                        teamName = teamName,
                        formationName = currentFormationName.ifBlank { suggestLineupName(matchInfo) ?: formationDefaultName },
                        placementsByQuarter = allPlacements.put(currentQuarter, players),
                        roster = availablePlayers,
                        referees = allReferees,
                    ).copy(matchInfo = matchInfo?.normalized().takeIf { isMatchScheduleEnabled })
                }
            }

        val assignedCountByQuarter = remember(allPlacements, players, currentQuarter) {
            assignedCountByQuarter(allPlacements.put(currentQuarter, players)).toImmutableMap()
        }

        val benchPlayers = remember(availablePlayers, players, selectedSlotId) {
            availablePlayers.benchFor(players, selectedSlotId).toPersistentList()
        }

        return FormationUiState(
            teamId = teamId,
            teamName = teamName,
            isLoading = isLoading,
            currentQuarter = currentQuarter,
            allReferees = allReferees,
            formationList = formationList,
            isListModalVisible = isListModalVisible,
            isPlayerQuarterStatusVisible = isPlayerQuarterStatusVisible,
            roster = availablePlayers,
            isRosterLoaded = isRosterLoaded,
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
            hasUnsavedChanges = currentSnapshot() != savedSnapshot,
            isLeaveDialogVisible = isLeaveDialogVisible,
            availablePlayers = benchPlayers,
            deleteConfirmationState = deleteConfirmationState,
            isMatchScheduleEnabled = isMatchScheduleEnabled,
            matchInfo = matchInfo,
            lineupNameSuggestion = suggestLineupName(matchInfo),
            isMatchInfoSheetVisible = isMatchInfoSheetVisible,
            shareSheet = shareContent?.let { ShareSheetUiState(it, shareSelection, shareExportTarget) },
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
