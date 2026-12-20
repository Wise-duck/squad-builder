package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.FeatureFlags
import com.wiseduck.squadbuilder.core.model.RecentFormation
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.TeamSortOption
import com.wiseduck.squadbuilder.feature.home.TeamSummary
import com.wiseduck.squadbuilder.feature.home.UpcomingMatch
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap

/**
 * 홈 본문: (맨 위 칸) → 내 팀 → 최근 공유한 라인업. 비어 있으면 마스코트 빈 화면.
 *
 * 맨 위 칸은 Remote Config 플래그로 정한다.
 * - 경기 일정 on: "다가오는 경기" 카드 (경기가 없으면 빈 상태 + 경기 일정 만들기)
 * - 경기 일정 off: "이어서 짜기" 카드 (이어서 짜기 플래그가 켜져 있고 기록이 있을 때)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamList(
    teams: ImmutableList<Team>,
    teamSummaries: ImmutableMap<Int, TeamSummary>,
    featureFlags: FeatureFlags,
    recentFormation: RecentFormation?,
    recentShares: ImmutableList<RecentSharedLineup>,
    upcomingMatch: UpcomingMatch?,
    nowMillis: Long,
    currentSortOption: TeamSortOption,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onContinueClick: () -> Unit,
    onCreateMatchClick: () -> Unit,
    onUpcomingMatchClick: () -> Unit,
    onRecentShareClick: (RecentSharedLineup) -> Unit,
    onSortOptionSelected: (TeamSortOption) -> Unit,
    onTeamClick: (Team) -> Unit,
    onTeamDeleteClick: (Team) -> Unit,
    onCreateTeamClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        modifier = modifier,
        state = rememberPullToRefreshState(),
        onRefresh = onRefresh,
        isRefreshing = isRefreshing,
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (featureFlags.matchSchedule) {
                item(key = "upcoming-title") { SectionTitle(stringResource(R.string.home_upcoming_title)) }
                item(key = "upcoming") {
                    if (upcomingMatch != null) {
                        UpcomingMatchCard(match = upcomingMatch, onClick = onUpcomingMatchClick)
                        return@item
                    }
                    UpcomingMatchEmptyCard(
                        hasTeam = teams.isNotEmpty(),
                        recentFormation = recentFormation?.takeIf { featureFlags.continueCard },
                        onCreateClick = if (teams.isEmpty()) onCreateTeamClick else onCreateMatchClick,
                        onRecentClick = onContinueClick,
                    )
                }
            } else if (featureFlags.continueCard && recentFormation != null) {
                item(key = "continue-title") { SectionTitle(stringResource(R.string.home_continue_title)) }
                item(key = "continue") {
                    ContinueFormationCard(
                        recentFormation = recentFormation,
                        nowMillis = nowMillis,
                        onClick = onContinueClick,
                    )
                }
            }

            if (teams.isEmpty()) {
                item(key = "empty") {
                    MascotEmptyState(
                        title = stringResource(R.string.logged_in_team_list_empty),
                        description = stringResource(R.string.home_empty_description),
                        buttonText = stringResource(R.string.team_create_section_title),
                        onButtonClick = onCreateTeamClick,
                        modifier = Modifier.padding(top = 48.dp),
                    )
                }
            } else {
                item(key = "teams-title") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.home_team_section_title, teams.size),
                            style = SquadBuilderTheme.typography.body1SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TeamSortDropdown(
                            currentSortOption = currentSortOption,
                            onSortOptionSelected = onSortOptionSelected,
                        )
                    }
                }
                items(items = teams, key = { it.teamId }) { team ->
                    TeamRow(
                        team = team,
                        summary = teamSummaries[team.teamId],
                        onClick = { onTeamClick(team) },
                        onDeleteClick = { onTeamDeleteClick(team) },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp),
                        color = SquadColorTokens.Line,
                    )
                }
            }

            if (recentShares.isNotEmpty()) {
                item(key = "shares-title") {
                    SectionTitle(text = stringResource(R.string.home_recent_shares_title), topPadding = 24.dp)
                }
                item(key = "shares") {
                    RecentSharesRow(shares = recentShares, onClick = onRecentShareClick)
                }
            }
            item(key = "bottom") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionTitle(text: String, topPadding: Dp = 8.dp) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = topPadding, bottom = 10.dp),
        style = SquadBuilderTheme.typography.body1SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
