package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarIconAction
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.core.ui.R as CoreUiR

/**
 * 팀 상세 상단: 뒤로 · 더보기. 팀 삭제는 되돌릴 수 없어서 홈 목록이 아니라 이 메뉴 안에 둔다.
 */
@Composable
fun TeamDetailHeader(
    onBackClick: () -> Unit,
    onDeleteTeamClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    SquadTopBar(
        modifier = modifier,
        navigationDescription = stringResource(R.string.team_detail_back_description),
        onNavigationClick = onBackClick,
    ) {
        Box {
            SquadTopBarIconAction(
                icon = CoreUiR.drawable.ic_more,
                contentDescription = stringResource(R.string.team_detail_more_description),
                onClick = { menuExpanded = true },
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = SquadColorTokens.Surface2,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.team_detail_delete), color = SquadColorTokens.PositionFw) },
                    onClick = {
                        menuExpanded = false
                        onDeleteTeamClick()
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TeamDetailHeaderPreview() {
    SquadBuilderTheme {
        TeamDetailHeader(onBackClick = {}, onDeleteTeamClick = {})
    }
}
