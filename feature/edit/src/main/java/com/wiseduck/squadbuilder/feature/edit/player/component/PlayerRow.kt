package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.PlayerPosition
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R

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
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val positionColor = PlayerPosition.getColor(player.position)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick)
            .padding(start = 20.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KitShirt(
            number = player.backNumber.toString(),
            isGoalkeeper = player.position == "GK",
            modifier = Modifier.size(38.dp),
        )
        Text(
            text = player.name,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            style = SquadBuilderTheme.typography.body1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = player.position,
            modifier = Modifier
                .background(positionColor.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
                .padding(horizontal = 6.dp, vertical = 1.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = positionColor,
        )
        val menuDescription = stringResource(R.string.players_more_description, player.name)
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.semantics { contentDescription = menuDescription },
            ) {
                Text(text = "⋯", style = SquadBuilderTheme.typography.headline1SemiBold, color = SquadColorTokens.TextTertiary)
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = SquadColorTokens.Surface2,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.players_edit)) },
                    onClick = {
                        menuExpanded = false
                        onEditClick()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.players_delete), color = MaterialTheme.colorScheme.error) },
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
private fun PlayerRowPreview() {
    SquadBuilderTheme {
        PlayerRow(
            player = TeamPlayer(id = 1, teamId = 1, name = "장건우", backNumber = 10, position = "MF"),
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}
