package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarTextAction
import com.wiseduck.squadbuilder.feature.edit.R

/** 상단: 뒤로 · "선수 관리" · 추가. 인원 수는 아래 포지션 칩(전체 14)에 이미 나온다. */
@Composable
fun PlayerHeader(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    showAddButton: Boolean = true,
) {
    SquadTopBar(
        modifier = modifier,
        title = stringResource(R.string.player_management_screen_header_title),
        onNavigationClick = onBackClick,
    ) {
        if (showAddButton) {
            SquadTopBarTextAction(text = stringResource(R.string.players_add), onClick = onAddClick)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlayerHeaderPreview() {
    SquadBuilderTheme {
        PlayerHeader(onBackClick = {}, onAddClick = {})
    }
}
