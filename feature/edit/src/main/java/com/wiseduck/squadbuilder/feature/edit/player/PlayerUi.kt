package com.wiseduck.squadbuilder.feature.edit.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerFilterChips
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerFormSheet
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerHeader
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerList
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerListSkeleton
import com.wiseduck.squadbuilder.feature.edit.player.component.PlayerSearchField
import com.wiseduck.squadbuilder.feature.edit.player.mock.fakePlayerUiStateMock
import com.wiseduck.squadbuilder.feature.screens.PlayerScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

@CircuitInject(PlayerScreen::class, ActivityRetainedComponent::class)
@Composable
fun PlayerUi(
    modifier: Modifier = Modifier,
    state: PlayerUiState,
) {
    HandlePlayerSideEffect(
        state = state,
        eventSink = state.eventSink,
    )
    BackHandler(enabled = state.isSelecting) { state.eventSink(PlayerUiEvent.OnBackClick) }

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        PlayerContent(
            innerPadding = innerPadding,
            state = state,
        )

        if (state.isLoading) {
            SquadBuilderLoadingIndicator()
        }
    }
}

@Composable
private fun PlayerContent(
    innerPadding: PaddingValues,
    state: PlayerUiState,
    modifier: Modifier = Modifier,
) {
    val isRosterEmpty = !state.isInitialLoading && !state.isLoading && state.players.isEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {
        PlayerHeader(
            onBackClick = { state.eventSink(PlayerUiEvent.OnBackClick) },
            onAddClick = { state.eventSink(PlayerUiEvent.OnPlayerCreationClick) },
            isSelecting = state.isSelecting,
            isAllSelected = state.selectedPlayerIds.coversAll(state.players.filterRoster(state.searchQuery, state.positionFilter)),
            onSelectClick = { state.eventSink(PlayerUiEvent.OnSelectPlayersClick) },
            onToggleAllClick = { state.eventSink(PlayerUiEvent.OnToggleAllPlayersClick) },
            onCancelSelectionClick = { state.eventSink(PlayerUiEvent.OnCancelSelectionClick) },
            showSelectButton = state.players.isNotEmpty(),
            showAddButton = !isRosterEmpty,
        )

        PlayerSearchField(
            searchQuery = state.searchQuery,
            onSearchQueryChange = { state.eventSink(PlayerUiEvent.OnSearchQueryChange(it)) },
        )
        if (state.isInitialLoading) {
            PlayerListSkeleton(modifier = Modifier.weight(1f))
        } else {
            PlayerFilterChips(
                players = state.players,
                positionFilter = state.positionFilter,
                onPositionFilterSelect = { state.eventSink(PlayerUiEvent.OnPositionFilterSelect(it)) },
            )
            if (isRosterEmpty) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    MascotEmptyState(
                        title = stringResource(R.string.players_empty_title),
                        description = stringResource(R.string.players_empty_description),
                        buttonText = stringResource(R.string.players_sheet_add_title),
                        onButtonClick = { state.eventSink(PlayerUiEvent.OnPlayerCreationClick) },
                    )
                }
            } else {
                PlayerList(
                    modifier = Modifier.weight(1f),
                    players = state.players,
                    searchQuery = state.searchQuery,
                    positionFilter = state.positionFilter,
                    onEditClick = { state.eventSink(PlayerUiEvent.OnPlayerEditClick(it)) },
                    onDeleteClick = { state.eventSink(PlayerUiEvent.OnPlayerDeleteRequest(it)) },
                    isSelecting = state.isSelecting,
                    selectedPlayerIds = state.selectedPlayerIds,
                    onToggle = { state.eventSink(PlayerUiEvent.OnPlayerToggle(it)) },
                )
            }
        }

        if (state.isSelecting) {
            DeletePlayersButton(
                count = state.selectedPlayerIds.size,
                onClick = { state.eventSink(PlayerUiEvent.OnDeleteSelectedClick) },
            )
        }

        AdBanner(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SquadBuilderTheme.spacing.spacing4),
            adUnitId = state.admobBannerId,
        )
    }

    val editingPlayer = state.players.firstOrNull { it.id == state.currentEditingPlayerId }
    if (state.isShowPlayerCreationSection || editingPlayer != null) {
        PlayerFormSheet(
            player = editingPlayer,
            roster = state.players,
            onSubmit = { name, position, backNumber, isGuest ->
                state.eventSink(
                    if (editingPlayer == null) {
                        PlayerUiEvent.OnPlayerCreationConfirmClick(
                            name = name,
                            position = position,
                            backNumber = backNumber,
                            isGuest = isGuest,
                        )
                    } else {
                        PlayerUiEvent.OnPlayerUpdateConfirm(
                            playerId = editingPlayer.id,
                            name = name,
                            position = position,
                            backNumber = backNumber,
                        )
                    },
                )
            },
            onDismissRequest = {
                state.eventSink(
                    if (editingPlayer == null) PlayerUiEvent.OnPlayerCreationCancelClick else PlayerUiEvent.OnPlayerUpdateCancel,
                )
            },
        )
    }

    if (state.playersToDelete.isNotEmpty()) {
        SquadBuilderDialog(
            onDismissRequest = { state.eventSink(PlayerUiEvent.OnDismissDeleteDialog) },
            onConfirmRequest = { state.eventSink(PlayerUiEvent.OnPlayersDeleteConfirm) },
            dismissButtonText = stringResource(R.string.players_delete_cancel),
            confirmButtonText = stringResource(R.string.players_delete_confirm),
            title = state.playersToDelete.singleOrNull()
                ?.let { stringResource(R.string.players_delete_one_title, it.name) }
                ?: stringResource(R.string.players_delete_many_title, state.playersToDelete.size),
            description = stringResource(R.string.players_delete_description),
            isDestructive = true,
        )
    }
}

@Composable
private fun DeletePlayersButton(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = count > 0,
        modifier = modifier
            .padding(horizontal = SquadBuilderTheme.spacing.screenX, vertical = 10.dp)
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
        colors = ButtonDefaults.buttonColors(
            containerColor = SquadColorTokens.Danger,
            contentColor = Color.White,
            disabledContainerColor = SquadColorTokens.Surface2,
            disabledContentColor = SquadColorTokens.TextTertiary,
        ),
    ) {
        Text(
            text = if (count > 0) stringResource(R.string.players_delete_count, count) else stringResource(R.string.players_delete),
            style = SquadBuilderTheme.typography.body1Bold,
        )
    }
}

@DevicePreview
@Composable
private fun PlayerUiPreview() {
    SquadBuilderTheme {
        PlayerUi(
            state = fakePlayerUiStateMock,
        )
    }
}

@DevicePreview
@Composable
private fun PlayerUiLoadingPreview() {
    SquadBuilderTheme {
        PlayerUi(
            state = fakePlayerUiStateMock.copy(isInitialLoading = true),
        )
    }
}

@DevicePreview
@Composable
private fun PlayerUiEmptyPreview() {
    SquadBuilderTheme {
        PlayerUi(
            state = fakePlayerUiStateMock.copy(players = persistentListOf()),
        )
    }
}

@DevicePreview
@Composable
private fun PlayerUiSelectingPreview() {
    SquadBuilderTheme {
        PlayerUi(
            state = fakePlayerUiStateMock.copy(isSelecting = true, selectedPlayerIds = persistentSetOf(3)),
        )
    }
}
