package com.wiseduck.squadbuilder.feature.edit.formation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.SoccerField
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.component.BenchRow
import com.wiseduck.squadbuilder.feature.edit.formation.component.FormationBoard
import com.wiseduck.squadbuilder.feature.edit.formation.component.FormationHeader
import com.wiseduck.squadbuilder.feature.edit.formation.component.FormationListModal
import com.wiseduck.squadbuilder.feature.edit.formation.component.FormationSaveSheet
import com.wiseduck.squadbuilder.feature.edit.formation.component.FormationToolbar
import com.wiseduck.squadbuilder.feature.edit.formation.component.MatchBar
import com.wiseduck.squadbuilder.feature.edit.formation.component.MatchInfoSheet
import com.wiseduck.squadbuilder.feature.edit.formation.component.NoRosterTile
import com.wiseduck.squadbuilder.feature.edit.formation.component.PlayerPlacementLayer
import com.wiseduck.squadbuilder.feature.edit.formation.component.QuarterScoreboard
import com.wiseduck.squadbuilder.feature.edit.formation.component.QuarterStatusSheet
import com.wiseduck.squadbuilder.feature.edit.formation.component.SlotSheet
import com.wiseduck.squadbuilder.feature.edit.formation.component.isLowScreen
import com.wiseduck.squadbuilder.feature.edit.formation.data.matchBarLabel
import com.wiseduck.squadbuilder.feature.edit.formation.data.matchTitle
import com.wiseduck.squadbuilder.feature.edit.formation.data.standingPosition
import com.wiseduck.squadbuilder.feature.edit.formation.data.withPlayerInSlot
import com.wiseduck.squadbuilder.feature.edit.formation.mock.fakeTeamPlayers
import com.wiseduck.squadbuilder.feature.edit.formation.mock.formationUiStateMock
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareSheet
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.toPersistentList

private const val MAX_PITCH_HEIGHT_RATIO = 1.5f

@CircuitInject(FormationScreen::class, ActivityRetainedComponent::class)
@Composable
fun FormationUi(
    state: FormationUiState,
    modifier: Modifier = Modifier,
) {
    val isLowScreen = isLowScreen()
    val hasNoPlayers = state.isRosterLoaded && state.roster.isEmpty()
    val selectedSlot = state.players.find { it.slotId == state.selectedSlotId }

    HandleFormationSideEffect(state = state)
    BackHandler(enabled = state.hasUnsavedChanges) { state.eventSink(FormationUiEvent.OnBackClick) }

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
        ) {
            FormationHeader(
                title = matchTitle(state.teamName, state.matchInfo.takeIf { state.isMatchScheduleEnabled }),
                subtitle = state.currentFormationName.ifBlank { stringResource(R.string.formation_default_name) },
                onBackClick = { state.eventSink(FormationUiEvent.OnBackClick) },
            )

            MatchBar(
                matchLabel = matchBarLabel(state.matchInfo),
                refereeName = state.allReferees[state.currentQuarter] ?: "",
                onRefereeNameChange = {
                    state.eventSink(FormationUiEvent.OnRefereeNameChange(state.currentQuarter, it))
                },
                onMatchClick = if (state.isMatchScheduleEnabled) {
                    { state.eventSink(FormationUiEvent.OnMatchInfoClick) }
                } else {
                    null
                },
            )

            QuarterScoreboard(
                modifier = Modifier.padding(horizontal = SquadBuilderTheme.spacing.screenX),
                currentQuarter = state.currentQuarter,
                assignedCounts = state.assignedCountByQuarter,
                onQuarterClick = { state.eventSink(FormationUiEvent.OnQuarterChange(it)) },
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = SquadBuilderTheme.spacing.screenX,
                        end = SquadBuilderTheme.spacing.screenX,
                        top = 10.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                FormationBoard(
                    onPitchClick = { state.eventSink(FormationUiEvent.OnPitchClick) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(minOf(maxHeight, maxWidth * MAX_PITCH_HEIGHT_RATIO)),
                ) { width, height, scaleFactor ->
                    SoccerField(
                        modifier = Modifier.fillMaxSize(),
                        aspectRatio = null,
                    ) {
                        if (state.isLoading) SquadBuilderLoadingIndicator()
                    }
                    PlayerPlacementLayer(
                        players = state.players,
                        playedQuarters = state.playedQuarters,
                        scaleFactor = scaleFactor,
                        selectedSlotId = state.selectedSlotId,
                        isDimmingEnabled = !isLowScreen,
                        onPlayerDragStart = { state.eventSink(FormationUiEvent.OnPlayerDragStart(it)) },
                        onPlayerDrag = { id, x, y -> state.eventSink(FormationUiEvent.OnPlayerDrag(id, x, y)) },
                        onPlayerDragEnd = { id, targetId -> state.eventSink(FormationUiEvent.OnPlayerDragEnd(id, targetId)) },
                        onPlayerClick = { state.eventSink(FormationUiEvent.OnPlayerClick(it)) },
                        soccerFieldWidth = width,
                        soccerFieldHeight = height,
                    )
                }
            }

            BoardHint(state = state, isLowScreen = isLowScreen)

            if (!isLowScreen) {
                BenchRow(
                    players = state.availablePlayers,
                    playedQuarters = state.playedQuarters,
                    selectedPlayerId = state.selectedBenchPlayerId,
                    selectedSlotId = state.selectedSlotId,
                    onUnassignClick = if (selectedSlot?.playerId != null) {
                        { state.eventSink(FormationUiEvent.OnUnassignPlayer) }
                    } else {
                        null
                    },
                    onPlayerClick = { state.eventSink(FormationUiEvent.OnBenchPlayerClick(it)) },
                    onStatusClick = { state.eventSink(FormationUiEvent.OnPlayerQuarterStatusClick) },
                    onRegisterClick = { state.eventSink(FormationUiEvent.OnRegisterPlayersClick) },
                    isRosterLoaded = state.isRosterLoaded,
                    isRosterEmpty = state.roster.isEmpty(),
                )
            } else if (hasNoPlayers) {
                NoRosterTile(
                    onRegisterClick = { state.eventSink(FormationUiEvent.OnRegisterPlayersClick) },
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            FormationToolbar(
                onResetClick = { state.eventSink(FormationUiEvent.OnFormationResetClick) },
                onShareClick = { state.eventSink(FormationUiEvent.OnFormationShareClick) },
                onSaveClick = { state.eventSink(FormationUiEvent.OnFormationSaveClick) },
                onStatusClick = if (isLowScreen && !hasNoPlayers) {
                    { state.eventSink(FormationUiEvent.OnPlayerQuarterStatusClick) }
                } else {
                    null
                },
            )
        }
    }

    if (isLowScreen && selectedSlot != null) {
        SlotSheet(
            slot = selectedSlot,
            players = state.availablePlayers,
            playedQuarters = state.playedQuarters,
            onPlayerClick = { state.eventSink(FormationUiEvent.OnBenchPlayerClick(it)) },
            onUnassignClick = { state.eventSink(FormationUiEvent.OnUnassignPlayer) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnPitchClick) },
        )
    }

    when (state.modal) {
        FormationModal.QuarterStatus -> {
            QuarterStatusSheet(
                roster = state.roster,
                playedQuarters = state.playedQuarters,
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
            )
        }

        FormationModal.Leave -> {
            LeaveDialog(
                onSaveClick = { state.eventSink(FormationUiEvent.OnSaveBeforeLeaving) },
                onLeaveClick = { state.eventSink(FormationUiEvent.OnLeaveWithoutSaving) },
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
            )
        }

        is FormationModal.Save -> {
            FormationSaveSheet(
                name = state.currentFormationName,
                isMatchScheduleEnabled = state.isMatchScheduleEnabled,
                matchInfo = state.matchInfo,
                onNameChange = { state.eventSink(FormationUiEvent.OnFormationNameChange(it)) },
                onMatchInfoChange = { state.eventSink(FormationUiEvent.OnMatchInfoChange(it)) },
                onSave = { state.eventSink(FormationUiEvent.OnFormationSaveConfirm) },
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
            )
        }

        FormationModal.MatchInfo -> {
            MatchInfoSheet(
                matchInfo = state.matchInfo,
                onMatchInfoChange = { state.eventSink(FormationUiEvent.OnMatchInfoChange(it)) },
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
            )
        }

        FormationModal.ResetConfirm -> {
            SquadBuilderDialog(
                onConfirmRequest = { state.eventSink(FormationUiEvent.OnFormationResetConfirm) },
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
                confirmButtonText = stringResource(R.string.dialog_confirm_text_button),
                dismissButtonText = stringResource(R.string.dialog_cancel_text_button),
                title = stringResource(R.string.formation_reset_confirm_dialog_title),
                description = stringResource(R.string.formation_reset_confirm_dialog_description),
            )
        }

        FormationModal.FormationList -> {
            FormationListModal(
                formationList = state.formationList,
                hasMore = state.hasMoreFormations,
                isLoadMoreFailed = state.isLoadMoreFailed,
                onLoadMore = { state.eventSink(FormationUiEvent.OnLoadMoreFormations) },
                onRetryLoadMoreClick = { state.eventSink(FormationUiEvent.OnRetryLoadMoreClick) },
                onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissModal) },
                onFormationCardClick = { state.eventSink(FormationUiEvent.OnFormationCardClick(it)) },
                onDeleteFormationClick = { state.eventSink(FormationUiEvent.OnFormationDeleteClick(it)) },
            )
        }

        FormationModal.Share -> state.shareSheet?.let { sheet ->
            ShareSheet(
                content = sheet.content,
                selection = sheet.selection,
                exportTarget = sheet.exportTarget,
                onToggleQuarter = { state.eventSink(FormationUiEvent.OnShareQuarterToggle(it)) },
                onToggleAllQuarters = { state.eventSink(FormationUiEvent.OnShareAllQuartersToggle) },
                onExport = { state.eventSink(FormationUiEvent.OnShareExportRequest(it)) },
                onExported = { target, paths -> state.eventSink(FormationUiEvent.OnShareExported(target, paths)) },
                onDismiss = { state.eventSink(FormationUiEvent.OnDismissModal) },
            )
        }

        null -> Unit
    }

    if (state.deleteConfirmationState.isDialogVisible) {
        SquadBuilderDialog(
            onConfirmRequest = { state.eventSink(FormationUiEvent.OnFormationDeleteConfirm) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissFormationDeleteDialog) },
            confirmButtonText = stringResource(R.string.dialog_delete_text_button),
            dismissButtonText = stringResource(R.string.dialog_cancel_text_button),
            title = stringResource(R.string.formation_delete_confirm_dialog_title),
            description = stringResource(R.string.formation_delete_confirm_dialog_description),
            isDestructive = true,
        )
    }
}

@Composable
private fun LeaveDialog(
    onSaveClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    SquadBuilderDialog(
        onConfirmRequest = onSaveClick,
        onDismissRequest = onDismissRequest,
        onDismissButtonClick = onLeaveClick,
        confirmButtonText = stringResource(R.string.formation_leave_dialog_save),
        dismissButtonText = stringResource(R.string.formation_leave_dialog_leave),
        title = stringResource(R.string.formation_leave_dialog_title),
        description = stringResource(R.string.formation_leave_dialog_description),
    )
}

@Composable
private fun BoardHint(
    state: FormationUiState,
    isLowScreen: Boolean,
) {
    val isGuiding = state.selectedBenchPlayerId != null || (state.selectedSlotId != null && !isLowScreen)
    Text(
        text = boardHintText(state, isLowScreen),
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 9.dp),
        style = SquadBuilderTheme.typography.caption1Regular.copy(
            fontWeight = if (isGuiding) FontWeight.SemiBold else FontWeight.Normal,
        ),
        color = if (isGuiding) SquadColorTokens.AccentText else SquadColorTokens.TextTertiary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun boardHintText(
    state: FormationUiState,
    isLowScreen: Boolean,
): String {
    val benchPlayer = state.availablePlayers.find { it.id == state.selectedBenchPlayerId }
    val slot = state.players.find { it.slotId == state.selectedSlotId }
    val isBenchEmpty = state.availablePlayers.isEmpty()
    return when {
        benchPlayer != null -> stringResource(R.string.formation_board_hint_pick_slot, benchPlayer.name)
        isLowScreen -> stringResource(R.string.formation_board_hint_low_screen)
        slot == null -> stringResource(R.string.formation_board_hint)
        slot.playerId == null && isBenchEmpty -> stringResource(R.string.formation_board_hint_bench_empty)
        slot.playerId == null -> stringResource(R.string.formation_board_hint_fill, slot.standingPosition())
        isBenchEmpty -> stringResource(R.string.formation_board_hint_selected, slot.playerName)
        else -> stringResource(R.string.formation_board_hint_swap, slot.playerName)
    }
}

@DevicePreview
@Composable
private fun FormationUiPreView() {
    SquadBuilderTheme {
        FormationUi(
            state = formationUiStateMock,
        )
    }
}

@DevicePreview
@Composable
private fun FormationUiEmptySlotSelectedPreview() {
    SquadBuilderTheme {
        FormationUi(
            state = formationUiStateMock.copy(
                roster = fakeTeamPlayers.toPersistentList(),
                availablePlayers = fakeTeamPlayers.toPersistentList(),
                selectedSlotId = formationUiStateMock.players.last().slotId,
            ),
        )
    }
}

@DevicePreview
@Composable
private fun FormationUiFilledSlotSelectedPreview() {
    val slotId = formationUiStateMock.players.last().slotId
    SquadBuilderTheme {
        FormationUi(
            state = formationUiStateMock.copy(
                players = formationUiStateMock.players.toPersistentList().withPlayerInSlot(slotId, fakeTeamPlayers.first()),
                roster = fakeTeamPlayers.toPersistentList(),
                availablePlayers = fakeTeamPlayers.drop(1).toPersistentList(),
                selectedSlotId = slotId,
            ),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FormationUiLowScreenPreview() {
    SquadBuilderTheme {
        FormationUi(
            state = formationUiStateMock.copy(
                roster = fakeTeamPlayers.toPersistentList(),
                availablePlayers = fakeTeamPlayers.toPersistentList(),
            ),
        )
    }
}

@ComponentPreview
@Composable
private fun LeaveDialogPreview() {
    SquadBuilderTheme {
        LeaveDialog(onSaveClick = {}, onLeaveClick = {}, onDismissRequest = {})
    }
}
