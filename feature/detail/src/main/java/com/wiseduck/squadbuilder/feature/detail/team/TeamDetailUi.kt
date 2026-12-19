package com.wiseduck.squadbuilder.feature.detail.team

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.core.ui.team.TeamKitIcon
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.detail.team.component.LineupGridCard
import com.wiseduck.squadbuilder.feature.detail.team.component.TeamDetailHeader
import com.wiseduck.squadbuilder.feature.detail.team.mock.teamDetailUiStateMock
import com.wiseduck.squadbuilder.feature.screens.TeamDetailScreen
import dagger.hilt.android.components.ActivityRetainedComponent

@CircuitInject(TeamDetailScreen::class, ActivityRetainedComponent::class)
@Composable
fun TeamDetailUi(
    state: TeamDetailUiState,
    modifier: Modifier = Modifier,
) {
    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TeamDetailHeader(onBackClick = { state.eventSink(TeamDetailEvent.OnBackButtonClick) })
            TeamDetailContent(state = state, modifier = Modifier.weight(1f))
            AdBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SquadBuilderTheme.spacing.spacing4),
                adUnitId = state.admobBannerId,
            )
        }

        if (state.isLoading && state.lineups.isEmpty()) {
            SquadBuilderLoadingIndicator()
        }
    }
}

@Composable
private fun TeamDetailContent(
    state: TeamDetailUiState,
    modifier: Modifier = Modifier,
) {
    val noPlayers = state.playerCount == 0

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "team", span = { GridItemSpan(2) }) { TeamSummary(state) }
        item(key = "actions", span = { GridItemSpan(2) }) {
            Actions(
                onNewLineupClick = { state.eventSink(TeamDetailEvent.OnNewLineupClick) },
                onManagePlayersClick = { state.eventSink(TeamDetailEvent.OnManagePlayersClick) },
                newLineupEnabled = !noPlayers,
            )
        }

        when {
            state.hasError && state.lineups.isEmpty() -> item(key = "error", span = { GridItemSpan(2) }) {
                ErrorRow(onRetry = { state.eventSink(TeamDetailEvent.OnRetryClick) })
            }

            noPlayers -> item(key = "no-players", span = { GridItemSpan(2) }) {
                MascotEmptyState(
                    title = stringResource(R.string.team_detail_no_players_title),
                    description = stringResource(R.string.team_detail_no_players_description),
                    buttonText = stringResource(R.string.team_detail_manage_players),
                    onButtonClick = { state.eventSink(TeamDetailEvent.OnManagePlayersClick) },
                )
            }

            !state.isLoading && state.lineups.isEmpty() -> item(key = "no-lineups", span = { GridItemSpan(2) }) {
                MascotEmptyState(
                    title = stringResource(R.string.team_detail_no_lineups_title),
                    description = stringResource(R.string.team_detail_no_lineups_description),
                    buttonText = null,
                    onButtonClick = {},
                )
            }

            else -> {
                item(key = "section", span = { GridItemSpan(2) }) {
                    Text(
                        text = stringResource(R.string.team_detail_lineup_section, state.lineups.size),
                        style = SquadBuilderTheme.typography.body1SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(items = state.lineups, key = { it.formationId }) { lineup ->
                    LineupGridCard(
                        lineup = lineup,
                        onClick = { state.eventSink(TeamDetailEvent.OnLineupClick(lineup.formationId)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamSummary(state: TeamDetailUiState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TeamKitIcon(teamId = state.teamId, teamName = state.teamName, size = 56.dp)
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = state.teamName,
                style = SquadBuilderTheme.typography.heading1Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            state.playerCount?.let { count ->
                Text(
                    text = stringResource(R.string.team_detail_summary, count, state.lineups.size),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        }
    }
}

@Composable
private fun Actions(
    onNewLineupClick: () -> Unit,
    onManagePlayersClick: () -> Unit,
    newLineupEnabled: Boolean,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onNewLineupClick,
            enabled = newLineupEnabled,
            modifier = Modifier
                .weight(1f)
                .height(46.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(stringResource(R.string.team_detail_new_lineup), style = SquadBuilderTheme.typography.label1SemiBold)
        }
        Button(
            onClick = onManagePlayersClick,
            modifier = Modifier
                .weight(1f)
                .height(46.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = SquadColorTokens.Surface2, contentColor = Color.White),
        ) {
            Text(stringResource(R.string.team_detail_manage_players), style = SquadBuilderTheme.typography.label1SemiBold)
        }
    }
}

@Composable
private fun ErrorRow(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.team_detail_error),
            style = SquadBuilderTheme.typography.label1Medium,
            color = SquadColorTokens.TextSecondary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.team_detail_retry),
            style = SquadBuilderTheme.typography.label1SemiBold,
            color = SquadColorTokens.AccentText,
            modifier = Modifier.clickable(onClick = onRetry),
        )
    }
}

@DevicePreview
@Composable
private fun TeamDetailUiPreview() {
    SquadBuilderTheme {
        TeamDetailUi(state = teamDetailUiStateMock)
    }
}
