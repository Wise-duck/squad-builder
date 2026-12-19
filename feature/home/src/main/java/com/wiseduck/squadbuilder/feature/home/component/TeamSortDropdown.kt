package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.TeamSortOption

/** 목록 제목 옆의 작은 정렬 버튼. 팀이 최대 3개라 정렬은 보조 기능이므로 자리를 적게 쓴다. */
@Composable
fun TeamSortDropdown(
    currentSortOption: TeamSortOption,
    onSortOptionSelected: (TeamSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Text(
            text = stringResource(currentSortOption.labelRes()) + " ▾",
            modifier = Modifier
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 8.dp, vertical = 12.dp),
            style = SquadBuilderTheme.typography.label2Regular,
            color = SquadColorTokens.TextSecondary,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SquadColorTokens.Surface2,
        ) {
            TeamSortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(option.labelRes()),
                            color = if (option == currentSortOption) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                SquadColorTokens.TextSecondary
                            },
                        )
                    },
                    onClick = {
                        expanded = false
                        onSortOptionSelected(option)
                    },
                )
            }
        }
    }
}

private fun TeamSortOption.labelRes() = when (this) {
    TeamSortOption.LATEST -> R.string.team_sort_option_1
    TeamSortOption.NAME -> R.string.team_sort_option_2
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TeamSortDropdownPreview() {
    SquadBuilderTheme {
        TeamSortDropdown(currentSortOption = TeamSortOption.LATEST, onSortOptionSelected = {})
    }
}
