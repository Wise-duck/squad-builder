package com.wiseduck.squadbuilder.feature.edit.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.screens.PlayerScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.launch

class PlayerPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: PlayerScreen,
    private val playerRepository: PlayerRepository,
    @AdmobBannerId private val admobBannerId: String,
) : Presenter<PlayerUiState> {

    @CircuitInject(PlayerScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            navigator: Navigator,
            screen: PlayerScreen,
        ): PlayerPresenter
    }

    @Composable
    override fun present(): PlayerUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<PlayerSideEffect?>(null) }
        var isLoading by remember { mutableStateOf(false) }
        val teamName by remember { mutableStateOf(screen.teamName) }
        var isShowPlayerCreationSection by rememberRetained { mutableStateOf(screen.openAddSheet) }
        var currentEditingPlayerId by rememberRetained { mutableStateOf<Int?>(null) }
        var players by rememberRetained { mutableStateOf(persistentListOf<TeamPlayer>()) }
        var isInitialLoading by rememberRetained { mutableStateOf(screen.playerCount != 0) }
        var searchQuery by rememberRetained { mutableStateOf("") }
        var positionFilter by rememberRetained { mutableStateOf<String?>(null) }
        var playersToDelete by rememberRetained { mutableStateOf<ImmutableList<TeamPlayer>>(persistentListOf()) }
        var isSelecting by rememberRetained { mutableStateOf(false) }
        var selectedPlayerIds by rememberRetained { mutableStateOf<ImmutableSet<Int>>(persistentSetOf()) }

        fun endSelection() {
            isSelecting = false
            selectedPlayerIds = persistentSetOf()
        }

        LaunchedEffect(Unit) {
            playerRepository.getTeamPlayers(teamId = screen.teamId)
                .onSuccess {
                    players = it.toPersistentList()
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = PlayerSideEffect.ShowToast(it) })
                }
            isInitialLoading = false
        }

        suspend fun createPlayer(teamId: Int, name: String, position: String, backNumber: Int?, isGuest: Boolean) {
            playerRepository.createTeamPlayer(teamId, name, position, backNumber, isGuest)
                .onSuccess {
                    isShowPlayerCreationSection = false
                    players = players.add(it)
                }
                .onFailure { exception ->
                    handleException(exception, onError = { sideEffect = PlayerSideEffect.ShowToast(it) })
                }
        }

        suspend fun deletePlayers(teamId: Int, playerIds: List<Int>) {
            val singlePlayer = players.singleOrNull { it.id in playerIds }
            playerRepository.deleteTeamPlayers(teamId, playerIds)
                .onSuccess {
                    sideEffect = PlayerSideEffect.ShowToast(
                        if (singlePlayer != null) {
                            UiText.StringResource(R.string.players_deleted_one, singlePlayer.name)
                        } else {
                            UiText.StringResource(R.string.players_deleted_many, playerIds.size)
                        },
                    )
                    players = players.mutate { list -> list.removeIf { it.id in playerIds } }
                    if (positionFilter != null && players.none { it.rosterGroup == positionFilter }) positionFilter = null
                    currentEditingPlayerId = null
                    endSelection()
                }
                .onFailure { exception ->
                    handleException(
                        exception,
                        onError = { sideEffect = PlayerSideEffect.ShowToast(UiText.StringResource(R.string.players_delete_failed)) },
                    )
                    playerRepository.getTeamPlayers(teamId).onSuccess {
                        players = it.toPersistentList()
                        selectedPlayerIds = selectedPlayerIds.keepExisting(players)
                        if (players.isEmpty()) endSelection()
                    }
                }
        }

        suspend fun editPlayer(teamId: Int, name: String, position: String, backNumber: Int?) {
            playerRepository.updateTeamPlayer(
                teamId = teamId,
                playerId = currentEditingPlayerId!!,
                name = name,
                position = position,
                backNumber = backNumber,
            )
                .onSuccess { updatedPlayer ->
                    currentEditingPlayerId = null
                    players = players.mutate { list ->
                        val index = list.indexOfFirst { it.id == updatedPlayer.id }
                        if (index != -1) list[index] = updatedPlayer
                    }
                }
                .onFailure { exception ->
                    currentEditingPlayerId = null
                    handleException(exception, onError = { sideEffect = PlayerSideEffect.ShowToast(it) })
                }
        }

        fun handleEvent(event: PlayerUiEvent) {
            when (event) {
                PlayerUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                is PlayerUiEvent.OnBackClick -> {
                    if (isSelecting) endSelection() else navigator.pop()
                }

                is PlayerUiEvent.OnPlayerCreationClick -> {
                    currentEditingPlayerId = null
                    isShowPlayerCreationSection = true
                }

                is PlayerUiEvent.OnPlayerCreationCancelClick -> {
                    isShowPlayerCreationSection = false
                }

                is PlayerUiEvent.OnPlayerCreationConfirmClick -> {
                    scope.launch {
                        isLoading = true
                        createPlayer(screen.teamId, event.name, event.position, event.backNumber, event.isGuest)
                        isLoading = false
                    }
                }

                is PlayerUiEvent.OnPlayerDeleteRequest -> {
                    playersToDelete = players.filter { it.id == event.playerId }.toPersistentList()
                }

                PlayerUiEvent.OnDeleteSelectedClick -> {
                    playersToDelete = players.filter { it.id in selectedPlayerIds }.toPersistentList()
                }

                PlayerUiEvent.OnSelectPlayersClick -> {
                    isSelecting = true
                }

                PlayerUiEvent.OnCancelSelectionClick -> {
                    endSelection()
                }

                PlayerUiEvent.OnToggleAllPlayersClick -> {
                    selectedPlayerIds = selectedPlayerIds.toggledAll(players.filterRoster(searchQuery, positionFilter))
                }

                is PlayerUiEvent.OnPlayerToggle -> {
                    selectedPlayerIds = selectedPlayerIds.toggled(event.playerId)
                }

                PlayerUiEvent.OnDismissDeleteDialog -> {
                    playersToDelete = persistentListOf()
                }

                is PlayerUiEvent.OnSearchQueryChange -> {
                    searchQuery = event.query
                }

                is PlayerUiEvent.OnPositionFilterSelect -> {
                    positionFilter = event.position
                }

                PlayerUiEvent.OnPlayersDeleteConfirm -> {
                    val playerIds = playersToDelete.map { it.id }
                    playersToDelete = persistentListOf()
                    scope.launch {
                        isLoading = true
                        deletePlayers(screen.teamId, playerIds)
                        isLoading = false
                    }
                }

                is PlayerUiEvent.OnPlayerEditClick -> {
                    isShowPlayerCreationSection = false
                    currentEditingPlayerId = event.playerId
                }

                is PlayerUiEvent.OnPlayerUpdateConfirm -> {
                    scope.launch {
                        isLoading = true
                        editPlayer(screen.teamId, event.name, event.position, event.backNumber)
                        isLoading = false
                    }
                }

                is PlayerUiEvent.OnPlayerUpdateCancel -> {
                    currentEditingPlayerId = null
                }

                is PlayerUiEvent.OnTabSelect -> {
                    navigator.goTo(event.screen)
                }
            }
        }

        return PlayerUiState(
            isLoading = isLoading,
            isInitialLoading = isInitialLoading,
            players = players,
            searchQuery = searchQuery,
            positionFilter = positionFilter,
            playersToDelete = playersToDelete,
            isSelecting = isSelecting,
            selectedPlayerIds = selectedPlayerIds,
            teamName = teamName,
            isShowPlayerCreationSection = isShowPlayerCreationSection,
            currentEditingPlayerId = currentEditingPlayerId,
            admobBannerId = admobBannerId,
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
