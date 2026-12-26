package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.component.tag.PositionTag
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.core.ui.component.SquadDropdownMenu
import com.wiseduck.squadbuilder.core.ui.component.SquadDropdownMenuDivider
import com.wiseduck.squadbuilder.core.ui.component.SquadDropdownMenuItem
import com.wiseduck.squadbuilder.core.ui.component.SquadSelectionMark
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.core.ui.R as CoreUiR

/**
 * 선수 한 줄: 보드와 같은 셔츠(등번호) · 이름 · 포지션 태그 · ⋯ 메뉴.
 * 줄을 누르면 수정 시트가 열리고, 삭제는 되돌릴 수 없어서 메뉴 안에 둔다.
 */
@Composable
fun PlayerRow(
    player: TeamPlayer,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelecting: Boolean = false,
    isSelected: Boolean = false,
    onToggle: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isSelecting) {
                    Modifier.toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onToggle() })
                } else {
                    Modifier.clickable(onClick = onEditClick)
                },
            )
            .padding(start = SquadBuilderTheme.spacing.screenX, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KitShirt(
            number = player.backNumber?.toString(),
            isGuest = player.isGuest,
            isGoalkeeper = player.position == "GK",
            modifier = Modifier.size(36.dp),
        )
        Text(
            text = player.name,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            style = SquadBuilderTheme.typography.body15SemiBold,
            color = SquadColorTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        PositionTag(position = player.position)
        if (isSelecting) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                SquadSelectionMark(isSelected = isSelected, outlineColor = SquadColorTokens.TextTertiary)
            }
        } else {
            PlayerMenu(playerName = player.name, onEditClick = onEditClick, onDeleteClick = onDeleteClick)
        }
    }
}

@Composable
private fun PlayerMenu(
    playerName: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val menuDescription = stringResource(R.string.players_more_description, playerName)

    Box {
        IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.semantics { contentDescription = menuDescription },
        ) {
            Text(text = "⋯", style = SquadBuilderTheme.typography.headline1SemiBold, color = SquadColorTokens.TextTertiary)
        }
        SquadDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            SquadDropdownMenuItem(
                text = stringResource(R.string.players_edit),
                icon = CoreUiR.drawable.ic_menu_edit,
                onClick = {
                    menuExpanded = false
                    onEditClick()
                },
            )
            SquadDropdownMenuDivider()
            SquadDropdownMenuItem(
                text = stringResource(R.string.players_delete),
                icon = CoreUiR.drawable.ic_menu_delete,
                onClick = {
                    menuExpanded = false
                    onDeleteClick()
                },
                isDestructive = true,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlayerRowGuestPreview() {
    SquadBuilderTheme {
        PlayerRow(
            player = TeamPlayer(id = 2, teamId = 1, name = "신재원", backNumber = null, position = "MF", isGuest = true),
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlayerRowPreview() {
    SquadBuilderTheme {
        PlayerRow(
            player = TeamPlayer(id = 1, teamId = 1, name = "장건우", backNumber = 10, position = "MF"),
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlayerRowSelectedPreview() {
    SquadBuilderTheme {
        PlayerRow(
            player = TeamPlayer(id = 1, teamId = 1, name = "장건우", backNumber = 10, position = "MF"),
            onEditClick = {},
            onDeleteClick = {},
            isSelecting = true,
            isSelected = true,
        )
    }
}
