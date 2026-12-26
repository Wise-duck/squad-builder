package com.wiseduck.squadbuilder.feature.detail.team

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.LoadMoreRow
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.core.ui.team.TeamKitIcon
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.detail.team.component.DeleteLineupsDialog
import com.wiseduck.squadbuilder.feature.detail.team.component.LineupGridCard
import com.wiseduck.squadbuilder.feature.detail.team.component.LineupGridSkeleton
import com.wiseduck.squadbuilder.feature.detail.team.component.LineupSectionHeader
import com.wiseduck.squadbuilder.feature.detail.team.component.TeamDetailHeader
import com.wiseduck.squadbuilder.feature.detail.team.mock.teamDetailUiStateMock
import com.wiseduck.squadbuilder.feature.screens.TeamDetailScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

@CircuitInject(TeamDetailScreen::class, ActivityRetainedComponent::class)
@Composable
fun TeamDetailUi(
    state: TeamDetailUiState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(state.isDeleteFailed) {
        if (state.isDeleteFailed) {
            Toast.makeText(context, R.string.team_detail_delete_failed, Toast.LENGTH_SHORT).show()
            state.eventSink(TeamDetailEvent.OnDeleteErrorShown)
        }
    }

    LaunchedEffect(state.lineupMessage) {
        state.lineupMessage?.let { message ->
            Toast.makeText(context, message.asString(context), Toast.LENGTH_SHORT).show()
            state.eventSink(TeamDetailEvent.OnLineupMessageShown)
        }
    }
    BackHandler(enabled = state.isSelecting) { state.eventSink(TeamDetailEvent.OnBackButtonClick) }

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TeamDetailHeader(
                onBackClick = { state.eventSink(TeamDetailEvent.OnBackButtonClick) },
                onDeleteTeamClick = { state.eventSink(TeamDetailEvent.OnDeleteTeamClick) },
            )
            Box(modifier = Modifier.weight(1f)) {
                TeamDetailContent(state = state, modifier = Modifier.fillMaxSize())
                // 새 라인업은 스크롤해도 늘 닿는 오른쪽 아래 버튼으로 둔다. 선수가 없으면 라인업을 짤 수 없어서 숨긴다
                if (state.playerCount != null && state.playerCount > 0) {
                    val fabModifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp)
                    if (state.isSelecting) {
                        DeleteLineupsFab(
                            count = state.selectedLineupIds.size,
                            onClick = { state.eventSink(TeamDetailEvent.OnDeleteLineupsClick) },
                            modifier = fabModifier,
                        )
                    } else {
                        NewLineupFab(
                            onClick = { state.eventSink(TeamDetailEvent.OnNewLineupClick) },
                            modifier = fabModifier,
                        )
                    }
                }
            }
            AdBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SquadBuilderTheme.spacing.spacing4),
                adUnitId = state.admobBannerId,
            )
        }

        if (state.isDeleting || state.isSelectingAll) {
            SquadBuilderLoadingIndicator()
        }
    }

    if (state.isDeleteDialogVisible) {
        SquadBuilderDialog(
            onDismissRequest = { state.eventSink(TeamDetailEvent.OnDismissDeleteDialog) },
            onConfirmRequest = { state.eventSink(TeamDetailEvent.OnDeleteTeamConfirm) },
            dismissButtonText = stringResource(R.string.team_detail_delete_cancel),
            confirmButtonText = stringResource(R.string.team_detail_delete_confirm),
            title = stringResource(R.string.team_detail_delete_title),
            description = stringResource(R.string.team_detail_delete_description, state.teamName),
            isDestructive = true,
        )
    }

    if (state.isLineupDeleteDialogVisible) {
        DeleteLineupsDialog(
            lineups = state.lineups.filter { it.formationId in state.selectedLineupIds }.toPersistentList(),
            onDismissRequest = { state.eventSink(TeamDetailEvent.OnDismissLineupDeleteDialog) },
            onConfirmRequest = { state.eventSink(TeamDetailEvent.OnDeleteLineupsConfirm) },
        )
    }
}

@Composable
private fun TeamDetailContent(
    state: TeamDetailUiState,
    modifier: Modifier = Modifier,
) {
    val noPlayers = state.playerCount == 0
    val screenX = SquadBuilderTheme.spacing.screenX

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        // 아래 여백은 새 라인업 버튼에 마지막 줄이 가리지 않을 만큼
        contentPadding = PaddingValues(start = screenX, end = screenX, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "team", span = { GridItemSpan(2) }) { TeamSummary(state) }
        if (!noPlayers) {
            item(key = "actions", span = { GridItemSpan(2) }) {
                Actions(onManagePlayersClick = { state.eventSink(TeamDetailEvent.OnManagePlayersClick) })
            }
        }

        when {
            state.hasError && state.lineups.isEmpty() -> item(key = "error", span = { GridItemSpan(2) }) {
                ErrorRow(onRetry = { state.eventSink(TeamDetailEvent.OnRetryClick) })
            }

            noPlayers -> item(key = "no-players", span = { GridItemSpan(2) }) {
                MascotEmptyState(
                    title = stringResource(R.string.team_detail_no_players_title),
                    description = stringResource(R.string.team_detail_no_players_description),
                    buttonText = stringResource(R.string.team_detail_register_players),
                    onButtonClick = { state.eventSink(TeamDetailEvent.OnRegisterPlayersClick) },
                )
            }

            state.isLoading && state.lineups.isEmpty() -> item(key = "skeleton", span = { GridItemSpan(2) }) {
                LineupGridSkeleton()
            }

            state.lineupCount == 0 -> {
                item(key = "section", span = { GridItemSpan(2) }) { LineupSectionHeader(state) }
                item(key = "no-lineups", span = { GridItemSpan(2) }) {
                    MascotEmptyState(
                        title = stringResource(R.string.team_detail_no_lineups_title),
                        description = stringResource(R.string.team_detail_no_lineups_description),
                        buttonText = null,
                        onButtonClick = {},
                    )
                }
            }

            else -> {
                if (state.isSelecting) {
                    stickyHeader(key = "section") { LineupSectionHeader(state) }
                } else {
                    item(key = "section", span = { GridItemSpan(2) }) { LineupSectionHeader(state) }
                }
                items(items = state.lineups, key = { it.formationId }) { lineup ->
                    LineupGridCard(
                        lineup = lineup,
                        isSelecting = state.isSelecting,
                        isSelected = lineup.formationId in state.selectedLineupIds,
                        onClick = { state.eventSink(TeamDetailEvent.OnLineupClick(lineup.formationId)) },
                    )
                }
                if (state.hasMoreLineups) {
                    item(key = "load-more", span = { GridItemSpan(2) }) {
                        LoadMoreRow(
                            loadedCount = state.lineups.size,
                            isFailed = state.isLoadMoreFailed,
                            errorText = stringResource(R.string.team_detail_load_more_failed),
                            retryText = stringResource(R.string.team_detail_retry),
                            onLoadMore = { state.eventSink(TeamDetailEvent.OnLoadMoreLineups) },
                            onRetryClick = { state.eventSink(TeamDetailEvent.OnRetryLoadMoreClick) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LineupSectionHeader(state: TeamDetailUiState) {
    LineupSectionHeader(
        count = state.lineupCount,
        isSelecting = state.isSelecting,
        isAllSelected = state.selectedLineupIds.size == state.lineupCount,
        onSelectClick = { state.eventSink(TeamDetailEvent.OnSelectLineupsClick) },
        onToggleAllClick = { state.eventSink(TeamDetailEvent.OnToggleAllLineupsClick) },
        onCancelClick = { state.eventSink(TeamDetailEvent.OnCancelSelectionClick) },
    )
}

@Composable
private fun TeamSummary(state: TeamDetailUiState) {
    Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TeamKitIcon(teamName = state.teamName, size = 60.dp)
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = state.teamName,
                style = SquadBuilderTheme.typography.headline21Bold,
                color = SquadColorTokens.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state.isLoading && state.lineups.isEmpty() && state.playerCount != 0) {
                ShimmerLine(style = SquadBuilderTheme.typography.label2Regular, widthFraction = 0.6f)
            } else {
                state.playerCount?.let { count ->
                    Text(
                        text = stringResource(R.string.team_detail_summary, count, state.lineupCount),
                        style = SquadBuilderTheme.typography.label2Regular,
                        color = SquadColorTokens.TextTertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun Actions(onManagePlayersClick: () -> Unit) {
    Button(
        onClick = onManagePlayersClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
        colors = ButtonDefaults.buttonColors(containerColor = SquadColorTokens.Surface2, contentColor = SquadColorTokens.TextPrimary),
    ) {
        Text(stringResource(R.string.team_detail_manage_players), style = SquadBuilderTheme.typography.label14Bold)
    }
}

/** 흰색 알약 모양 "＋ 새 라인업" 버튼. */
@Composable
private fun NewLineupFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(46.dp)
            .shadow(elevation = 10.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 14.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_add),
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = Color.Black,
        )
        Text(
            text = stringResource(R.string.team_detail_new_lineup),
            style = SquadBuilderTheme.typography.label14Bold,
            color = Color.Black,
        )
    }
}

@Composable
private fun DeleteLineupsFab(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEnabled = count > 0
    Box(
        modifier = modifier
            .height(46.dp)
            .shadow(elevation = 10.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(if (isEnabled) SquadColorTokens.Danger else SquadColorTokens.Surface3)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isEnabled) stringResource(R.string.team_detail_delete_lineups, count) else stringResource(R.string.team_detail_delete_confirm),
            style = SquadBuilderTheme.typography.label14Bold,
            color = if (isEnabled) Color.White else SquadColorTokens.TextTertiary,
        )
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

@DevicePreview
@Composable
private fun TeamDetailUiLoadingPreview() {
    SquadBuilderTheme {
        TeamDetailUi(state = teamDetailUiStateMock.copy(isLoading = true, playerCount = null, lineups = persistentListOf(), lineupCount = 0))
    }
}

@DevicePreview
@Composable
private fun TeamDetailUiNoPlayersPreview() {
    SquadBuilderTheme {
        TeamDetailUi(state = teamDetailUiStateMock.copy(playerCount = 0, lineups = persistentListOf(), lineupCount = 0))
    }
}

@DevicePreview
@Composable
private fun TeamDetailUiNoLineupsPreview() {
    SquadBuilderTheme {
        TeamDetailUi(state = teamDetailUiStateMock.copy(lineups = persistentListOf(), lineupCount = 0))
    }
}

@DevicePreview
@Composable
private fun TeamDetailUiSelectingPreview() {
    SquadBuilderTheme {
        TeamDetailUi(state = teamDetailUiStateMock.copy(isSelecting = true, selectedLineupIds = persistentSetOf(1)))
    }
}
