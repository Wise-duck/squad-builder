package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.RecentFormation
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.TeamSortOption
import kotlinx.collections.immutable.ImmutableList

/** 홈 본문: 이어서 짜기 카드 → 팀 목록(제목 + 정렬) → 팀 행. 비어 있으면 마스코트 빈 화면. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamList(
    teams: ImmutableList<Team>,
    recentFormation: RecentFormation?,
    nowMillis: Long,
    currentSortOption: TeamSortOption,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onContinueClick: () -> Unit,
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
            if (recentFormation != null) {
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
                        onClick = { onTeamClick(team) },
                        onDeleteClick = { onTeamDeleteClick(team) },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp),
                        color = SquadColorTokens.Line,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp),
        style = SquadBuilderTheme.typography.body1SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
