package com.wiseduck.squadbuilder.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.collectAsRetainedState
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.common.di.AdmobBannerId
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.AuthRepository
import com.wiseduck.squadbuilder.core.data.api.repository.FormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RecentFormationRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RecentShareRepository
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.data.api.repository.TeamRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import com.wiseduck.squadbuilder.feature.screens.NoticeScreen
import com.wiseduck.squadbuilder.feature.screens.TeamDetailScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class HomePresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val authRepository: AuthRepository,
    private val teamRepository: TeamRepository,
    private val recentFormationRepository: RecentFormationRepository,
    private val recentShareRepository: RecentShareRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val userRepository: UserRepository,
    private val playerRepository: PlayerRepository,
    private val formationRepository: FormationRepository,
    @AdmobBannerId private val admobBannerId: String,
) : Presenter<HomeUiState> {

    @CircuitInject(HomeScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): HomePresenter
    }

    @Composable
    override fun present(): HomeUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<HomeSideEffect?>(null) }
        var isLoading by remember { mutableStateOf(false) }
        var isRefreshing by remember { mutableStateOf(false) }
        val loginState by authRepository.loginState.collectAsRetainedState(null)
        val isLoggedIn = loginState == LoginState.LOGGED_IN
        var teams by rememberRetained { mutableStateOf(persistentListOf<Team>()) }
        var teamsLoadedForLogin by rememberRetained { mutableStateOf<Boolean?>(null) }
        var isTeamCreateSheetVisible by rememberRetained { mutableStateOf(false) }
        val storedRecentFormation by recentFormationRepository.recentFormation.collectAsRetainedState(null)
        val recentShares by recentShareRepository.recentShares.collectAsRetainedState(emptyList())
        val lastSeenNoticeId by userRepository.lastSeenNoticeId.collectAsRetainedState(0)
        // 스플래시에서 받아 둔 설정 값을 읽기만 한다(네트워크 요청 없음)
        val featureFlags = remember { remoteConfigRepository.getFeatureFlags() }
        val latestNoticeId = remember { remoteConfigRepository.getNotices().maxOfOrNull { it.id } ?: 0 }
        var teamSummaries by rememberRetained { mutableStateOf(persistentMapOf<Int, TeamSummary>()) }
        var isTeamPickerVisible by rememberRetained { mutableStateOf(false) }
        var upcomingMatch by rememberRetained { mutableStateOf<UpcomingMatch?>(null) }

        suspend fun loadUpcomingMatch() {
            formationRepository.getUpcomingFormation()
                .onSuccess { formation ->
                    upcomingMatch = formation?.let {
                        val detail = formationRepository.getFormationDetail(it.formationId).getOrNull()
                        UpcomingMatch(
                            teamId = it.teamId,
                            teamName = it.teamName,
                            formationId = it.formationId,
                            formationName = it.name,
                            matchAtMillis = it.matchAtMillis,
                            place = it.place,
                            opponent = it.opponent,
                            assignedCounts = detail?.let { d -> assignedCountsByQuarter(d.placements).toPersistentList() },
                        )
                    }
                }
                .onFailure { exception -> handleException(exception, onError = {}) }
        }

        // 팀 행 부가 정보: 팀 수가 적어서 팀별 선수 목록과 최근 라인업을 동시에 불러와도 요청이 많지 않다
        suspend fun loadTeamSummaries(targets: List<Team>) = coroutineScope {
            val results = targets.map { team ->
                async {
                    val players = async { playerRepository.getTeamPlayers(team.teamId).getOrNull() }
                    val latestLineup = async {
                        formationRepository.getFormationPage(team.teamId, page = 0, size = 1).getOrNull()
                    }
                    val playerList = players.await()
                    val lineupPage = latestLineup.await()
                    if (playerList == null || lineupPage == null) {
                        null
                    } else {
                        team.teamId to TeamSummary(
                            playerCount = playerList.size,
                            lineupCount = lineupPage.totalCount,
                            latestFormationAt = lineupPage.items.firstOrNull()?.createdAt,
                        )
                    }
                }
            }.awaitAll()
            teamSummaries = results.filterNotNull().toMap().toPersistentMap()
        }

        fun openNewLineup(team: Team) {
            // 경기 일정 만들기에서 왔으니 보드에 들어가자마자 경기 정보 시트를 연다
            navigator.goTo(FormationScreen(teamId = team.teamId, teamName = team.name, openMatchInfo = featureFlags.matchSchedule))
        }

        fun loadTeams() {
            scope.launch {
                val forLogin = isLoggedIn
                if (!forLogin) {
                    teams = persistentListOf()
                    teamsLoadedForLogin = false
                    isRefreshing = false
                    return@launch
                }

                teamRepository.getTeams()
                    .onSuccess { teamModels ->
                        teams = teamModels.sortedByDescending { it.createdAt }.toPersistentList()
                        launch {
                            try {
                                coroutineScope {
                                    if (featureFlags.matchSchedule) launch { loadUpcomingMatch() }
                                    loadTeamSummaries(teamModels)
                                }
                            } finally {
                                teamsLoadedForLogin = forLogin
                            }
                        }
                    }
                    .onFailure { exception ->
                        teamsLoadedForLogin = forLogin
                        handleException(exception, onError = { sideEffect = HomeSideEffect.ShowToast(it) })
                    }
                isRefreshing = false
            }
        }

        suspend fun createTeam(teamName: String) {
            teamRepository.createTeam(teamName)
                .onSuccess { team ->
                    teams = (teams + team).sortedByDescending { it.createdAt }.toPersistentList()
                    teamSummaries = teamSummaries.put(
                        team.teamId,
                        TeamSummary(playerCount = 0, lineupCount = 0, latestFormationAt = null),
                    )
                    isTeamCreateSheetVisible = false
                    navigator.goTo(TeamDetailScreen(teamId = team.teamId, teamName = team.name, playerCount = 0))
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = HomeSideEffect.ShowToast(it) })
                }
        }

        LaunchedEffect(loginState) {
            if (loginState != null) loadTeams()
        }

        fun handleEvent(event: HomeUiEvent) {
            when (event) {
                HomeUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                HomeUiEvent.OnRefresh -> {
                    if (!isRefreshing) {
                        isRefreshing = true
                        loadTeams()
                    }
                }

                is HomeUiEvent.OnTeamCreateButtonClick -> {
                    if (!isLoggedIn) {
                        navigator.goTo(LoginScreen)
                        return
                    }

                    if (teams.size >= MAX_TEAMS) {
                        sideEffect = HomeSideEffect.ShowToast(UiText.StringResource(R.string.team_limit_reached, MAX_TEAMS))
                        return
                    }

                    if (isLoading) return
                    isLoading = true
                    scope.launch {
                        createTeam(event.teamName)
                        isLoading = false
                    }
                }

                is HomeUiEvent.OnTeamCardClick -> {
                    navigator.goTo(
                        TeamDetailScreen(
                            teamId = event.teamId,
                            teamName = event.teamName,
                            playerCount = teamSummaries[event.teamId]?.playerCount,
                        ),
                    )
                }

                is HomeUiEvent.OnTabSelect -> {
                    navigator.resetRoot(event.screen, Navigator.StateOptions.SaveAndRestore)
                }

                HomeUiEvent.OnAddTeamClick -> {
                    when {
                        !isLoggedIn -> navigator.goTo(LoginScreen)
                        teams.size >= MAX_TEAMS -> {
                            sideEffect = HomeSideEffect.ShowToast(UiText.StringResource(R.string.team_limit_reached, MAX_TEAMS))
                        }

                        else -> isTeamCreateSheetVisible = true
                    }
                }

                HomeUiEvent.OnDismissTeamCreateSheet -> {
                    isTeamCreateSheetVisible = false
                }

                HomeUiEvent.OnNoticeClick -> {
                    navigator.goTo(NoticeScreen)
                }

                HomeUiEvent.OnCreateMatchClick -> {
                    when (teams.size) {
                        0 -> isTeamCreateSheetVisible = true
                        1 -> openNewLineup(teams.first())
                        else -> isTeamPickerVisible = true
                    }
                }

                HomeUiEvent.OnUpcomingMatchClick -> {
                    upcomingMatch?.let { match ->
                        navigator.goTo(
                            FormationScreen(
                                teamId = match.teamId,
                                teamName = teams.firstOrNull { it.teamId == match.teamId }?.name ?: match.teamName,
                                initialFormationId = match.formationId,
                                initialQuarter = match.assignedCounts?.let(::nextIncompleteQuarter),
                            ),
                        )
                    }
                }

                is HomeUiEvent.OnTeamPicked -> {
                    isTeamPickerVisible = false
                    openNewLineup(event.team)
                }

                HomeUiEvent.OnDismissTeamPicker -> {
                    isTeamPickerVisible = false
                }

                is HomeUiEvent.OnRecentShareClick -> {
                    navigator.goTo(
                        FormationScreen(
                            teamId = event.share.teamId,
                            teamName = teams.firstOrNull { it.teamId == event.share.teamId }?.name ?: event.share.teamName,
                            initialFormationId = event.share.formationId,
                        ),
                    )
                }

                HomeUiEvent.OnContinueRecentFormationClick -> {
                    storedRecentFormation?.let { recent ->
                        navigator.goTo(
                            FormationScreen(
                                teamId = recent.teamId,
                                teamName = teams.firstOrNull { it.teamId == recent.teamId }?.name ?: recent.teamName,
                                initialFormationId = recent.formationId,
                            ),
                        )
                    }
                }
            }
        }

        // 기록이 가리키는 팀이 목록에 있을 때만 카드를 보여준다 (다른 기기에서 지운 팀 등)
        val recentFormation = storedRecentFormation
            ?.takeIf { isLoggedIn }
            ?.let { recent -> teams.firstOrNull { it.teamId == recent.teamId }?.let { recent.copy(teamName = it.name) } }

        return HomeUiState(
            isLoading = isLoading,
            isInitialLoading = loginState == null || (isLoggedIn && teamsLoadedForLogin != true),
            isRefreshing = isRefreshing,
            isLoggedIn = isLoggedIn,
            adUnitId = admobBannerId,
            teams = teams,
            recentFormation = recentFormation,
            isTeamCreateSheetVisible = isTeamCreateSheetVisible,
            featureFlags = featureFlags,
            hasUnreadNotice = latestNoticeId > lastSeenNoticeId,
            teamSummaries = teamSummaries,
            recentShares = recentShares
                .filter { share -> isLoggedIn && teams.any { it.teamId == share.teamId } }
                .toPersistentList(),
            isTeamPickerVisible = isTeamPickerVisible,
            upcomingMatch = upcomingMatch?.takeIf { isLoggedIn && featureFlags.matchSchedule && teams.any { t -> t.teamId == it.teamId } },
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
