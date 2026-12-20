package com.wiseduck.squadbuilder.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.model.FeatureFlags
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.feature.home.component.GuestModeHomeUiContent
import com.wiseduck.squadbuilder.feature.home.component.HomeHeader
import com.wiseduck.squadbuilder.feature.home.component.TeamCreateSheet
import com.wiseduck.squadbuilder.feature.home.component.TeamList
import com.wiseduck.squadbuilder.feature.home.component.TeamPickerSheet
import com.wiseduck.squadbuilder.feature.home.mock.fakeTeam
import com.wiseduck.squadbuilder.feature.home.mock.homeUiStateMock
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomBar
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomTab
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

@CircuitInject(HomeScreen::class, ActivityRetainedComponent::class)
@Composable
fun HomeUi(
    modifier: Modifier = Modifier,
    state: HomeUiState,
) {
    HandleHomeSideEffect(
        sideEffect = state.sideEffect,
        eventSink = state.eventSink,
    )

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            SquadBuilderBottomBar(
                tabs = SquadBuilderBottomTab.entries.toImmutableList(),
                currentTab = SquadBuilderBottomTab.HOME,
                onTabSelected = {
                    state.eventSink(HomeUiEvent.OnTabSelect(it.screen))
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            HomeHeader(
                showAddButton = state.isLoggedIn,
                hasUnreadNotice = state.hasUnreadNotice,
                onAddClick = { state.eventSink(HomeUiEvent.OnAddTeamClick) },
                onNoticeClick = { state.eventSink(HomeUiEvent.OnNoticeClick) },
            )
            HomeContent(
                state = state,
            )
        }

        state.teamToDelete?.let {
            SquadBuilderDialog(
                onDismissRequest = { state.eventSink(HomeUiEvent.OnDismissTeamDeleteDialog) },
                onConfirmRequest = {
                    state.eventSink(HomeUiEvent.OnTeamDeleteConfirm(state.teamToDelete.teamId))
                },
                dismissButtonText = stringResource(R.string.cancel_button_label),
                confirmButtonText = stringResource(R.string.confirm_button_label),
                title = stringResource(R.string.delete_confirm_dialog_title),
                content = {
                    Text(
                        text = stringResource(
                            R.string.delete_confirm_dialog_description,
                            state.teamToDelete.name,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
            )
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    // 이어서 짜기 카드의 "n분 전" 기준 시각. 기록이 바뀔 때만 다시 잡는다.
    val nowMillis = remember(state.recentFormation) { System.currentTimeMillis() }

    Box(modifier = modifier.fillMaxSize()) {
        if (!state.isLoggedIn) {
            GuestModeHomeUiContent(
                adUnitId = state.adUnitId,
                onLoginClick = { state.eventSink(HomeUiEvent.OnAddTeamClick) },
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TeamList(
                    modifier = Modifier.weight(1f),
                    teams = state.teams,
                    teamSummaries = state.teamSummaries,
                    featureFlags = state.featureFlags,
                    recentFormation = state.recentFormation,
                    recentShares = state.recentShares,
                    upcomingMatch = state.upcomingMatch,
                    nowMillis = nowMillis,
                    currentSortOption = state.currentSortOption,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { state.eventSink(HomeUiEvent.OnRefresh) },
                    onContinueClick = { state.eventSink(HomeUiEvent.OnContinueRecentFormationClick) },
                    onCreateMatchClick = { state.eventSink(HomeUiEvent.OnCreateMatchClick) },
                    onUpcomingMatchClick = { state.eventSink(HomeUiEvent.OnUpcomingMatchClick) },
                    onRecentShareClick = { state.eventSink(HomeUiEvent.OnRecentShareClick(it)) },
                    onSortOptionSelected = { state.eventSink(HomeUiEvent.OnSortOptionSelect(it)) },
                    onTeamClick = { state.eventSink(HomeUiEvent.OnTeamCardClick(it.teamId, it.name)) },
                    onTeamDeleteClick = { state.eventSink(HomeUiEvent.OnTeamDeleteClick(it)) },
                    onCreateTeamClick = { state.eventSink(HomeUiEvent.OnAddTeamClick) },
                )
                AdBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SquadBuilderTheme.spacing.spacing4),
                    adUnitId = state.adUnitId,
                )
            }
            if (state.isLoading) {
                SquadBuilderLoadingIndicator()
            }
        }
    }

    if (state.isTeamPickerVisible) {
        TeamPickerSheet(
            teams = state.teams,
            onPick = { state.eventSink(HomeUiEvent.OnTeamPicked(it)) },
            onDismissRequest = { state.eventSink(HomeUiEvent.OnDismissTeamPicker) },
        )
    }

    if (state.isTeamCreateSheetVisible) {
        TeamCreateSheet(
            onCreate = { state.eventSink(HomeUiEvent.OnTeamCreateButtonClick(it)) },
            onDismissRequest = { state.eventSink(HomeUiEvent.OnDismissTeamCreateSheet) },
        )
    }
}

@DevicePreview
@Composable
private fun HomeUiPreview() {
    SquadBuilderTheme {
        HomeUi(
            state = homeUiStateMock,
        )
    }
}

@DevicePreview
@Composable
private fun HomeUiDeleteDialogPreview() {
    SquadBuilderTheme {
        HomeUi(
            state = homeUiStateMock.copy(
                teamToDelete = fakeTeam,
            ),
        )
    }
}

@DevicePreview
@Composable
private fun HomeUiEmptyPreview() {
    SquadBuilderTheme {
        HomeUi(
            state = homeUiStateMock.copy(
                teams = emptyList<Team>().toImmutableList(),
            ),
        )
    }
}

@DevicePreview
@Composable
private fun HomeUiGuestPreview() {
    SquadBuilderTheme {
        HomeUi(
            state = homeUiStateMock.copy(
                isLoggedIn = false,
                teams = emptyList<Team>().toImmutableList(),
            ),
        )
    }
}

@DevicePreview
@Composable
private fun HomeUiMatchSchedulePreview() {
    SquadBuilderTheme {
        HomeUi(
            state = homeUiStateMock.copy(
                featureFlags = FeatureFlags(matchSchedule = true, continueCard = true),
                hasUnreadNotice = true,
                teamSummaries = persistentMapOf(1 to TeamSummary(playerCount = 14, lineupCount = 5, latestFormationAt = "2026-12-18")),
            ),
        )
    }
}
