package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.detail.R

@Composable
internal fun LineupSectionHeader(
    count: Int,
    isSelecting: Boolean,
    isAllSelected: Boolean,
    onSelectClick: () -> Unit,
    onToggleAllClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(SquadColorTokens.Bg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.team_detail_lineup_section, count),
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.title16Bold,
            color = SquadColorTokens.TextPrimary,
        )
        if (isSelecting) {
            HeaderAction(
                text = stringResource(if (isAllSelected) R.string.team_detail_deselect_all else R.string.team_detail_select_all),
                onClick = onToggleAllClick,
                modifier = Modifier.padding(end = 12.dp),
            )
            HeaderAction(text = stringResource(R.string.team_detail_select_cancel), onClick = onCancelClick)
        } else if (count > 0) {
            HeaderAction(text = stringResource(R.string.team_detail_select), onClick = onSelectClick)
        }
    }
}

@Composable
private fun HeaderAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Text(
            text = text,
            style = SquadBuilderTheme.typography.label1SemiBold,
            color = SquadColorTokens.TextSecondary,
        )
    }
}

@ComponentPreview
@Composable
private fun LineupSectionHeaderPreview() {
    SquadBuilderTheme {
        LineupSectionHeader(
            count = 4,
            isSelecting = false,
            isAllSelected = false,
            onSelectClick = {},
            onToggleAllClick = {},
            onCancelClick = {},
        )
    }
}

@ComponentPreview
@Composable
private fun LineupSectionHeaderSelectingPreview() {
    SquadBuilderTheme {
        LineupSectionHeader(
            count = 4,
            isSelecting = true,
            isAllSelected = false,
            onSelectClick = {},
            onToggleAllClick = {},
            onCancelClick = {},
        )
    }
}
