package com.wiseduck.squadbuilder.feature.detail.team

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.common.di.AdmobBannerId
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.FormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.data.api.repository.TeamRepository
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import com.wiseduck.squadbuilder.feature.screens.PlayerScreen
import com.wiseduck.squadbuilder.feature.screens.TeamDetailScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class TeamDetailPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: TeamDetailScreen,
    @AdmobBannerId private val admobBannerId: String,
    private val playerRepository: PlayerRepository,
    private val formationRepository: FormationRepository,
    private val teamRepository: TeamRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
) : Presenter<TeamDetailUiState> {

    @CircuitInject(TeamDetailScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            screen: TeamDetailScreen,
            navigator: Navigator,
        ): TeamDetailPresenter
    }

    @Composable
    override fun present(): TeamDetailUiState {
        var isLoading by rememberRetained { mutableStateOf(true) }
        var isDeleting by rememberRetained { mutableStateOf(false) }
        var hasError by rememberRetained { mutableStateOf(false) }
        var playerCount by rememberRetained { mutableStateOf(screen.playerCount) }
        var lineups by rememberRetained { mutableStateOf<ImmutableList<LineupCard>>(persistentListOf()) }
        var reloadKey by rememberRetained { mutableIntStateOf(0) }
        var isDeleteDialogVisible by rememberRetained { mutableStateOf(false) }
        var isDeleteFailed by rememberRetained { mutableStateOf(false) }
        var isSelecting by rememberRetained { mutableStateOf(false) }
        var selectedLineupIds by rememberRetained { mutableStateOf<ImmutableSet<Int>>(persistentSetOf()) }
        var isLineupDeleteDialogVisible by rememberRetained { mutableStateOf(false) }
        var lineupDeleteMessage by rememberRetained { mutableStateOf<UiText?>(null) }
        val scope = rememberCoroutineScope()

        fun endSelection() {
            isSelecting = false
            selectedLineupIds = persistentSetOf()
        }

        suspend fun load() = coroutineScope {
            hasError = false
            val players = async { playerRepository.getTeamPlayers(screen.teamId) }
            val formations = async { formationRepository.getFormationList(screen.teamId) }

            players.await()
                .onSuccess { playerCount = it.size }
                .onFailure { exception -> handleException(exception, onError = { hasError = true }) }

            formations.await()
                .onSuccess { list ->
                    val sorted = list.sortedForLineupGrid()
                    // 서버 썸네일이 없는 항목만, 최근 것부터 몇 개 상세를 동시에 불러 보충한다
                    val fetched = sorted.formationIdsNeedingDetail()
                        .map { id -> async { id to formationRepository.getFormationDetail(id).getOrNull() } }
                        .awaitAll()
                        .mapNotNull { (id, detail) -> detail?.let { id to it.placements.firstQuarterPoints() } }
                        .toMap()

                    val isMatchScheduleEnabled = remoteConfigRepository.getFeatureFlags().matchSchedule
                    lineups = sorted.map { item ->
                        val matchInfo = item.matchInfo.takeIf { isMatchScheduleEnabled }
                        LineupCard(
                            formationId = item.formationId,
                            name = item.name,
                            points = item.thumbnail.ifEmpty { fetched[item.formationId].orEmpty() }.toPersistentList(),
                            opponent = matchInfo?.opponent?.trim()?.takeIf { it.isNotEmpty() },
                            matchAtMillis = matchInfo?.matchAtMillis,
                        )
                    }.toPersistentList()
                    selectedLineupIds = selectedLineupIds.keepExisting(lineups)
                    if (lineups.isEmpty()) endSelection()
                }
                .onFailure { exception -> handleException(exception, onError = { hasError = true }) }

            isLoading = false
        }

        // 화면에 다시 들어올 때(라인업 저장 후 돌아오기 등)마다 새로 불러온다. 이전 값은 그대로 보여준다.
        LaunchedEffect(reloadKey) { load() }

        suspend fun deleteSelectedLineups() {
            val requestedCount = selectedLineupIds.size
            val failedIds = mutableSetOf<Int>()
            selectedLineupIds.chunked(FormationRepository.MAX_DELETE_COUNT).forEach { ids ->
                formationRepository.deleteFormations(ids)
                    .onSuccess { lineups = lineups.filterNot { it.formationId in ids }.toPersistentList() }
                    .onFailure { exception ->
                        handleException(exception, onError = {})
                        failedIds += ids
                    }
            }
            if (failedIds.isEmpty()) endSelection() else selectedLineupIds = failedIds.toPersistentSet()
            lineupDeleteMessage = if (failedIds.isEmpty()) {
                UiText.StringResource(R.string.team_detail_lineups_deleted, requestedCount)
            } else {
                UiText.StringResource(R.string.team_detail_delete_lineups_failed, failedIds.size)
            }
            isDeleting = false
            reloadKey++
        }

        fun handleEvent(event: TeamDetailEvent) {
            if (isDeleting) return
            when (event) {
                TeamDetailEvent.OnBackButtonClick -> if (isSelecting) endSelection() else navigator.pop()

                TeamDetailEvent.OnManagePlayersClick -> {
                    navigator.goTo(PlayerScreen(teamId = screen.teamId, teamName = screen.teamName, playerCount = playerCount))
                }

                TeamDetailEvent.OnRegisterPlayersClick -> {
                    navigator.goTo(
                        PlayerScreen(
                            teamId = screen.teamId,
                            teamName = screen.teamName,
                            playerCount = playerCount,
                            openAddSheet = true,
                        ),
                    )
                }

                TeamDetailEvent.OnNewLineupClick -> {
                    navigator.goTo(FormationScreen(teamId = screen.teamId, teamName = screen.teamName))
                }

                is TeamDetailEvent.OnLineupClick -> {
                    if (isSelecting) {
                        selectedLineupIds = selectedLineupIds.toggled(event.formationId)
                    } else {
                        navigator.goTo(
                            FormationScreen(
                                teamId = screen.teamId,
                                teamName = screen.teamName,
                                initialFormationId = event.formationId,
                            ),
                        )
                    }
                }

                TeamDetailEvent.OnRetryClick -> {
                    isLoading = true
                    reloadKey++
                }

                TeamDetailEvent.OnDeleteTeamClick -> isDeleteDialogVisible = true

                TeamDetailEvent.OnDismissDeleteDialog -> isDeleteDialogVisible = false

                TeamDetailEvent.OnDeleteTeamConfirm -> {
                    isDeleteDialogVisible = false
                    isDeleting = true
                    scope.launch {
                        // 삭제되면 홈으로 돌아간다. 홈은 다시 보일 때 팀 목록을 새로 불러온다.
                        teamRepository.deleteTeam(screen.teamId)
                            .onSuccess { navigator.pop() }
                            .onFailure { exception ->
                                handleException(exception, onError = { isDeleteFailed = true })
                                isDeleting = false
                            }
                    }
                }

                TeamDetailEvent.OnDeleteErrorShown -> isDeleteFailed = false

                TeamDetailEvent.OnSelectLineupsClick -> isSelecting = true

                TeamDetailEvent.OnToggleAllLineupsClick -> selectedLineupIds = selectedLineupIds.toggledAll(lineups)

                TeamDetailEvent.OnCancelSelectionClick -> endSelection()

                TeamDetailEvent.OnDeleteLineupsClick -> isLineupDeleteDialogVisible = selectedLineupIds.isNotEmpty()

                TeamDetailEvent.OnDismissLineupDeleteDialog -> isLineupDeleteDialogVisible = false

                TeamDetailEvent.OnDeleteLineupsConfirm -> {
                    isLineupDeleteDialogVisible = false
                    isDeleting = true
                    scope.launch { deleteSelectedLineups() }
                }

                TeamDetailEvent.OnLineupDeleteMessageShown -> lineupDeleteMessage = null
            }
        }

        return TeamDetailUiState(
            teamName = screen.teamName,
            isLoading = isLoading,
            isDeleting = isDeleting,
            hasError = hasError,
            playerCount = playerCount,
            lineups = lineups,
            isDeleteDialogVisible = isDeleteDialogVisible,
            isDeleteFailed = isDeleteFailed,
            isSelecting = isSelecting,
            selectedLineupIds = selectedLineupIds,
            isLineupDeleteDialogVisible = isLineupDeleteDialogVisible,
            lineupDeleteMessage = lineupDeleteMessage,
            admobBannerId = admobBannerId,
            eventSink = ::handleEvent,
        )
    }
}
