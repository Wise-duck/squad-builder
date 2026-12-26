package com.wiseduck.squadbuilder.feature.detail.team

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.Page
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import com.wiseduck.squadbuilder.feature.screens.PlayerScreen
import com.wiseduck.squadbuilder.feature.screens.TeamDetailScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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
        var lineupPage by rememberRetained { mutableStateOf(Page<FormationListItem>()) }
        var isLoadMoreFailed by rememberRetained { mutableStateOf(false) }
        var isSelectingAll by remember { mutableStateOf(false) }
        val lineupMutex = remember { Mutex() }
        val isMatchScheduleEnabled = remember { remoteConfigRepository.getFeatureFlags().matchSchedule }
        val lineups = remember(lineupPage) {
            lineupPage.items.map { it.toLineupCard(isMatchScheduleEnabled) }.toPersistentList()
        }
        var reloadKey by rememberRetained { mutableIntStateOf(0) }
        var isDeleteDialogVisible by rememberRetained { mutableStateOf(false) }
        var isDeleteFailed by rememberRetained { mutableStateOf(false) }
        var isSelecting by rememberRetained { mutableStateOf(false) }
        var selectedLineupIds by rememberRetained { mutableStateOf<ImmutableSet<Int>>(persistentSetOf()) }
        var isLineupDeleteDialogVisible by rememberRetained { mutableStateOf(false) }
        var lineupMessage by rememberRetained { mutableStateOf<UiText?>(null) }
        val scope = rememberCoroutineScope()

        fun endSelection() {
            isSelecting = false
            selectedLineupIds = persistentSetOf()
        }

        suspend fun fetchLineups(minCount: Int): Result<Page<FormationListItem>> {
            val size = if (minCount > FormationRepository.PAGE_SIZE) FormationRepository.MAX_PAGE_SIZE else FormationRepository.PAGE_SIZE
            var loaded = Page<FormationListItem>()
            var page = 0
            do {
                val next = formationRepository.getFormationPage(screen.teamId, page++, size).getOrElse { return Result.failure(it) }
                loaded = loaded.append(next) { it.formationId }
            } while (loaded.hasNext && loaded.items.size < minCount)
            return Result.success(loaded)
        }

        suspend fun load() {
            hasError = false
            coroutineScope {
                launch {
                    playerRepository.getTeamPlayers(screen.teamId)
                        .onSuccess { playerCount = it.size }
                        .onFailure { exception -> handleException(exception, onError = { hasError = true }) }
                }
                launch {
                    lineupMutex.withLock {
                        fetchLineups(minCount = lineupPage.items.size)
                            .onSuccess { loaded ->
                                lineupPage = loaded
                                isLoadMoreFailed = false
                                selectedLineupIds = selectedLineupIds.keepExisting(loaded.items.map { it.formationId })
                                if (loaded.items.isEmpty()) endSelection()
                            }
                            .onFailure { exception -> handleException(exception, onError = { hasError = true }) }
                    }
                }
            }
            isLoading = false
        }

        suspend fun loadMoreLineups() = lineupMutex.withLock {
            if (!lineupPage.hasNext) return@withLock
            formationRepository.getFormationPage(screen.teamId, lineupPage.nextPage(FormationRepository.PAGE_SIZE))
                .onSuccess { next -> lineupPage = lineupPage.append(next) { it.formationId } }
                .onFailure { exception ->
                    isLoadMoreFailed = true
                    handleException(exception, onError = {})
                }
        }

        suspend fun selectAllLineups() {
            isSelectingAll = true
            try {
                lineupMutex.withLock {
                    fetchLineups(minCount = Int.MAX_VALUE)
                        .onSuccess { loaded ->
                            lineupPage = loaded
                            isLoadMoreFailed = false
                            selectedLineupIds = loaded.items.map { it.formationId }.toPersistentSet()
                        }
                        .onFailure { exception -> handleException(exception, onError = { lineupMessage = it }) }
                }
            } finally {
                isSelectingAll = false
            }
        }

        // 화면에 다시 들어올 때(라인업 저장 후 돌아오기 등)마다 새로 불러온다. 이전 값은 그대로 보여준다.
        LaunchedEffect(reloadKey) { load() }

        suspend fun deleteSelectedLineups() {
            val requestedCount = selectedLineupIds.size
            val failedIds = mutableSetOf<Int>()
            selectedLineupIds.chunked(FormationRepository.MAX_DELETE_COUNT).forEach { ids ->
                formationRepository.deleteFormations(ids)
                    .onSuccess { lineupPage = lineupPage.without(ids) { it.formationId } }
                    .onFailure { exception ->
                        handleException(exception, onError = {})
                        failedIds += ids
                    }
            }
            if (failedIds.isEmpty()) endSelection() else selectedLineupIds = failedIds.toPersistentSet()
            lineupMessage = if (failedIds.isEmpty()) {
                UiText.StringResource(R.string.team_detail_lineups_deleted, requestedCount)
            } else {
                UiText.StringResource(R.string.team_detail_delete_lineups_failed, failedIds.size)
            }
            isDeleting = false
            reloadKey++
        }

        fun handleEvent(event: TeamDetailEvent) {
            if ((isDeleting || isSelectingAll) && event !is TeamDetailEvent.OnLoadMoreLineups) return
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

                TeamDetailEvent.OnLoadMoreLineups -> scope.launch { loadMoreLineups() }

                TeamDetailEvent.OnRetryLoadMoreClick -> isLoadMoreFailed = false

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

                TeamDetailEvent.OnToggleAllLineupsClick -> {
                    if (lineupPage.hasNext) {
                        scope.launch { selectAllLineups() }
                    } else {
                        selectedLineupIds = selectedLineupIds.toggledAll(lineupPage.items.map { it.formationId })
                    }
                }

                TeamDetailEvent.OnCancelSelectionClick -> endSelection()

                TeamDetailEvent.OnDeleteLineupsClick -> isLineupDeleteDialogVisible = selectedLineupIds.isNotEmpty()

                TeamDetailEvent.OnDismissLineupDeleteDialog -> isLineupDeleteDialogVisible = false

                TeamDetailEvent.OnDeleteLineupsConfirm -> {
                    isLineupDeleteDialogVisible = false
                    isDeleting = true
                    scope.launch { deleteSelectedLineups() }
                }

                TeamDetailEvent.OnLineupMessageShown -> lineupMessage = null
            }
        }

        return TeamDetailUiState(
            teamName = screen.teamName,
            isLoading = isLoading,
            isDeleting = isDeleting,
            hasError = hasError,
            playerCount = playerCount,
            lineups = lineups,
            lineupCount = lineupPage.totalCount,
            hasMoreLineups = lineupPage.hasNext,
            isLoadMoreFailed = isLoadMoreFailed,
            isDeleteDialogVisible = isDeleteDialogVisible,
            isDeleteFailed = isDeleteFailed,
            isSelecting = isSelecting,
            isSelectingAll = isSelectingAll,
            selectedLineupIds = selectedLineupIds,
            isLineupDeleteDialogVisible = isLineupDeleteDialogVisible,
            lineupMessage = lineupMessage,
            admobBannerId = admobBannerId,
            eventSink = ::handleEvent,
        )
    }
}
