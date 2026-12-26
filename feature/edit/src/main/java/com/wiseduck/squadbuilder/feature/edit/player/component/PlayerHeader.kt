package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarTextAction
import com.wiseduck.squadbuilder.feature.edit.R

/** 상단: 뒤로 · "선수 관리" · 선택과 추가. 인원 수는 아래 포지션 칩(전체 14)에 이미 나온다. */
@Composable
fun PlayerHeader(
    isSelecting: Boolean,
    isAllSelected: Boolean,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onSelectClick: () -> Unit,
    onToggleAllClick: () -> Unit,
    onCancelSelectionClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSelectButton: Boolean = true,
    showAddButton: Boolean = true,
) {
    SquadTopBar(
        modifier = modifier,
        title = stringResource(R.string.player_management_screen_header_title),
        onNavigationClick = onBackClick,
    ) {
        if (isSelecting) {
            SquadTopBarTextAction(
                text = stringResource(if (isAllSelected) R.string.players_deselect_all else R.string.players_select_all),
                onClick = onToggleAllClick,
                isSecondary = true,
            )
            SquadTopBarTextAction(
                text = stringResource(R.string.players_select_cancel),
                onClick = onCancelSelectionClick,
                isSecondary = true,
            )
        } else {
            if (showSelectButton) {
                SquadTopBarTextAction(text = stringResource(R.string.players_select), onClick = onSelectClick, isSecondary = true)
            }
            if (showAddButton) {
                SquadTopBarTextAction(text = stringResource(R.string.players_add), onClick = onAddClick)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 360)
@Composable
private fun PlayerHeaderPreview() {
    SquadBuilderTheme {
        Column {
            listOf(false, true).forEach { isSelecting ->
                PlayerHeader(
                    isSelecting = isSelecting,
                    isAllSelected = false,
                    onBackClick = {},
                    onAddClick = {},
                    onSelectClick = {},
                    onToggleAllClick = {},
                    onCancelSelectionClick = {},
                )
            }
        }
    }
}
