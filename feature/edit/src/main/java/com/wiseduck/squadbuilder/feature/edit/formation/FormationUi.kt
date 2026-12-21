package com.wiseduck.squadbuilder.feature.edit.formation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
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
import com.wiseduck.squadbuilder.feature.edit.formation.component.PlayerAssignmentModal
import com.wiseduck.squadbuilder.feature.edit.formation.component.PlayerInfoModal
import com.wiseduck.squadbuilder.feature.edit.formation.component.QuarterScoreboard
import com.wiseduck.squadbuilder.feature.edit.formation.component.QuarterStatusSheet
import com.wiseduck.squadbuilder.feature.edit.formation.data.matchBarLabel
import com.wiseduck.squadbuilder.feature.edit.formation.mock.formationUiStateMock
import com.wiseduck.squadbuilder.feature.edit.formation.share.ShareSheet
import com.wiseduck.squadbuilder.feature.screens.FormationScreen
import dagger.hilt.android.components.ActivityRetainedComponent

@CircuitInject(FormationScreen::class, ActivityRetainedComponent::class)
@Composable
fun FormationUi(
    state: FormationUiState,
    modifier: Modifier = Modifier,
) {
    HandleFormationSideEffect(state = state)

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
        ) {
            FormationHeader(
                title = state.currentFormationName.ifBlank { stringResource(R.string.formation_default_name) },
                subtitle = state.teamName,
                onBackClick = { state.eventSink(FormationUiEvent.OnBackClick) },
                hasStatusBadge = state.balanceSwap != null,
                onStatusClick = { state.eventSink(FormationUiEvent.OnPlayerQuarterStatusClick) },
                onListClick = { state.eventSink(FormationUiEvent.OnFormationListClick) },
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

            Box(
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
                    modifier = Modifier.fillMaxSize(),
                    players = state.players,
                    playedQuarters = state.playedQuarters,
                    isPicking = state.selectedBenchPlayerId != null,
                    onPlayerClick = { state.eventSink(FormationUiEvent.OnPlayerClick(it)) },
                    onPlayerDragStart = { state.eventSink(FormationUiEvent.OnPlayerDragStart(it)) },
                    onPlayerDrag = { id, x, y -> state.eventSink(FormationUiEvent.OnPlayerDrag(id, x, y)) },
                    onPlayerDragEnd = { id, rx, ry -> state.eventSink(FormationUiEvent.OnPlayerDragEnd(id, rx, ry)) },
                    background = { _, _ ->
                        SoccerField(
                            modifier = Modifier.fillMaxSize(),
                            content = {
                                if (state.isLoading) SquadBuilderLoadingIndicator()
                            },
                        )
                    },
                )
            }

            val selectedBenchPlayer = state.availablePlayers.find { it.id == state.selectedBenchPlayerId }
            Text(
                text = if (selectedBenchPlayer != null) {
                    stringResource(R.string.formation_board_hint_swap, selectedBenchPlayer.name)
                } else {
                    stringResource(R.string.formation_board_hint)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 9.dp),
                style = SquadBuilderTheme.typography.caption1Regular.copy(
                    fontWeight = if (selectedBenchPlayer != null) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (selectedBenchPlayer != null) SquadColorTokens.AccentText else SquadColorTokens.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            BenchRow(
                players = state.availablePlayers,
                playedQuarters = state.playedQuarters,
                selectedPlayerId = state.selectedBenchPlayerId,
                onPlayerClick = { state.eventSink(FormationUiEvent.OnBenchPlayerClick(it)) },
            )

            FormationToolbar(
                onResetClick = { state.eventSink(FormationUiEvent.OnFormationResetClick) },
                onShareClick = { state.eventSink(FormationUiEvent.OnFormationShareClick) },
                onSaveClick = { state.eventSink(FormationUiEvent.OnFormationSaveClick) },
            )
        }
    }

    if (state.isPlayerQuarterStatusVisible) {
        QuarterStatusSheet(
            roster = state.roster,
            playedQuarters = state.playedQuarters,
            suggestion = state.balanceSwap,
            onApplySuggestion = { state.eventSink(FormationUiEvent.OnApplyBalanceSwap) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnPlayerQuarterStatusClick) },
        )
    }

    if (state.deleteConfirmationState.isDialogVisible) {
        SquadBuilderDialog(
            onConfirmRequest = { state.eventSink(FormationUiEvent.OnFormationDeleteConfirm) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissFormationDeleteDialog) },
            confirmButtonText = stringResource(R.string.dialog_delete_text_button),
            dismissButtonText = stringResource(R.string.dialog_cancel_text_button),
            title = stringResource(R.string.formation_delete_confirm_dialog_title),
            content = {
                Text(
                    text = stringResource(R.string.formation_delete_confirm_dialog_description),
                    color = Color.White,
                )
            },
        )
    }

    if (state.playerAssignmentState.isDialogVisible) {
        PlayerAssignmentModal(
            availablePlayers = state.availablePlayers,
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissPlayerAssignmentDialog) },
            onAssignPlayer = { state.eventSink(FormationUiEvent.OnAssignPlayer(it)) },
        )
    }

    if (state.isSaveDialogVisible) {
        FormationSaveSheet(
            name = state.currentFormationName,
            nameSuggestion = state.lineupNameSuggestion,
            isMatchScheduleEnabled = state.isMatchScheduleEnabled,
            matchInfo = state.matchInfo,
            onNameChange = { state.eventSink(FormationUiEvent.OnFormationNameChange(it)) },
            onMatchInfoChange = { state.eventSink(FormationUiEvent.OnMatchInfoChange(it)) },
            onSave = { state.eventSink(FormationUiEvent.OnFormationSaveConfirm) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissFormationSaveDialog) },
        )
    }

    if (state.isMatchInfoSheetVisible) {
        MatchInfoSheet(
            matchInfo = state.matchInfo,
            onMatchInfoChange = { state.eventSink(FormationUiEvent.OnMatchInfoChange(it)) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissMatchInfoSheet) },
        )
    }

    if (state.isResetConfirmDialogVisible) {
        SquadBuilderDialog(
            onConfirmRequest = { state.eventSink(FormationUiEvent.OnFormationResetConfirm) },
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissFormationResetDialog) },
            confirmButtonText = stringResource(R.string.dialog_confirm_text_button),
            dismissButtonText = stringResource(R.string.dialog_cancel_text_button),
            title = stringResource(R.string.formation_reset_confirm_dialog_title),
            content = {
                Text(
                    text = stringResource(R.string.formation_reset_confirm_dialog_description),
                    color = Color.White,
                )
            },
        )
    }

    val selectedPlayer = state.players.find { it.slotId == state.selectedSlotId }
    if (selectedPlayer != null && selectedPlayer.playerId != null) {
        PlayerInfoModal(
            playerName = selectedPlayer.playerName,
            playerPosition = selectedPlayer.playerPosition,
            playerBackNumber = selectedPlayer.playerBackNumber,
            onModifyClick = { state.eventSink(FormationUiEvent.OnModifyPlayerClick) },
            onUnassignClick = { state.eventSink(FormationUiEvent.OnUnassignPlayer) },
            onCancelClick = { state.eventSink(FormationUiEvent.OnDismissPlayerInfoDialog) },
        )
    }

    if (state.isListModalVisible) {
        FormationListModal(
            formationList = state.formationList,
            onDismissRequest = { state.eventSink(FormationUiEvent.OnDismissFormationListModal) },
            onFormationCardClick = { state.eventSink(FormationUiEvent.OnFormationCardClick(it)) },
            onDeleteFormationClick = { state.eventSink(FormationUiEvent.OnFormationDeleteClick(it)) },
        )
    }

    state.shareSheet?.let { sheet ->
        ShareSheet(
            content = sheet.content,
            selection = sheet.selection,
            exportTarget = sheet.exportTarget,
            onToggleQuarter = { state.eventSink(FormationUiEvent.OnShareQuarterToggle(it)) },
            onSelectAllQuarters = { state.eventSink(FormationUiEvent.OnShareAllQuartersSelect) },
            onExport = { state.eventSink(FormationUiEvent.OnShareExportRequest(it)) },
            onExported = { target, paths -> state.eventSink(FormationUiEvent.OnShareExported(target, paths)) },
            onDismiss = { state.eventSink(FormationUiEvent.OnDismissShareSheet) },
        )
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
