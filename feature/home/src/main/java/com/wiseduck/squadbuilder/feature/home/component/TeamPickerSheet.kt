package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.team.TeamKitIcon
import com.wiseduck.squadbuilder.feature.home.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** 팀이 여러 개일 때 "경기 일정 만들기" 대상 팀을 고르는 시트. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamPickerSheet(
    teams: ImmutableList<Team>,
    onPick: (Team) -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        TeamPickerContent(teams = teams, onPick = onPick, modifier = Modifier.navigationBarsPadding())
    }
}

@Composable
private fun TeamPickerContent(
    teams: ImmutableList<Team>,
    onPick: (Team) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.home_pick_team_title),
            modifier = Modifier.padding(horizontal = 20.dp),
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        teams.forEach { team ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPick(team) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamKitIcon(teamId = team.teamId, teamName = team.name)
                Text(
                    text = team.name,
                    modifier = Modifier.padding(start = 12.dp),
                    style = SquadBuilderTheme.typography.body1SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun TeamPickerContentPreview() {
    SquadBuilderTheme {
        TeamPickerContent(
            teams = persistentListOf(
                Team(teamId = 1, name = "FC 와이즈덕"),
                Team(teamId = 2, name = "판교 조기축구회"),
            ),
            onPick = {},
        )
    }
}
