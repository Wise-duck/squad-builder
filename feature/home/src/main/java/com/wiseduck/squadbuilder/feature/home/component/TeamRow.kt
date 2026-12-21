package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.team.TeamKitIcon
import com.wiseduck.squadbuilder.feature.home.DateLabel
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.TeamSummary
import com.wiseduck.squadbuilder.feature.home.shortDateLabel
import java.time.LocalDate

/**
 * 팀 목록 한 줄. 삭제는 되돌릴 수 없어서 한 번에 눌리는 버튼 대신 ⋯ 메뉴 안에 둔다.
 */
@Composable
fun TeamRow(
    team: Team,
    summary: TeamSummary?,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = SquadBuilderTheme.spacing.screenX, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TeamKitIcon(teamId = team.teamId, teamName = team.name)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = team.name,
                style = SquadBuilderTheme.typography.body15SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (summary != null) {
                    stringResource(R.string.home_team_summary, summary.playerCount, summary.lineupCount)
                } else {
                    stringResource(R.string.home_team_created_at, team.createdAt.take(10).replace('-', '.'))
                },
                modifier = Modifier.padding(top = 2.dp),
                style = SquadBuilderTheme.typography.caption125Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
        // 오른쪽: 그 팀의 가장 최근 라인업 날짜 (오늘 / 어제 / 12.12)
        summary?.latestFormationAt?.let { raw -> shortDateLabel(raw, LocalDate.now()) }?.let { label ->
            Text(
                text = when (label) {
                    DateLabel.Today -> stringResource(R.string.home_date_today)
                    DateLabel.Yesterday -> stringResource(R.string.home_date_yesterday)
                    is DateLabel.MonthDay -> stringResource(R.string.home_date_month_day, label.month, label.day)
                },
                style = SquadBuilderTheme.typography.caption1Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Text(
                    text = "⋯",
                    style = SquadBuilderTheme.typography.headline1SemiBold,
                    color = SquadColorTokens.TextTertiary,
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = SquadColorTokens.Surface2,
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.home_team_delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDeleteClick()
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TeamRowPreview() {
    SquadBuilderTheme {
        Column {
            TeamRow(team = Team(teamId = 1, name = "FC 와이즈덕", createdAt = "2024-03-02"), summary = null, onClick = {}, onDeleteClick = {})
            TeamRow(team = Team(teamId = 2, name = "판교 조기축구회", createdAt = "2025-11-16"), summary = null, onClick = {}, onDeleteClick = {})
            TeamRow(team = Team(teamId = 3, name = "Bianco United", createdAt = "2025-12-02"), summary = null, onClick = {}, onDeleteClick = {})
        }
    }
}
