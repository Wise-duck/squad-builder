package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.player.ROSTER_POSITIONS
import com.wiseduck.squadbuilder.feature.edit.player.filterRoster
import com.wiseduck.squadbuilder.feature.edit.player.groupByRosterPosition
import kotlinx.collections.immutable.ImmutableList

/** 검색창 + 포지션 탭(인원 수 포함). 포지션별 인원이 보여서 어느 포지션이 모자란지 바로 알 수 있다. */
@Composable
fun PlayerFilterBar(
    players: ImmutableList<TeamPlayer>,
    searchQuery: String,
    positionFilter: String?,
    onSearchQueryChange: (String) -> Unit,
    onPositionFilterSelect: (String?) -> Unit,
) {
    BasicTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        textStyle = SquadBuilderTheme.typography.body2Regular.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        decorationBox = { field ->
            Box {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.players_search_hint),
                        style = SquadBuilderTheme.typography.body2Regular,
                        color = SquadColorTokens.TextTertiary,
                    )
                }
                field()
            }
        },
    )
    val chips = listOf<Pair<String?, String>>(null to stringResource(R.string.players_filter_all, players.size)) +
        ROSTER_POSITIONS.map { pos -> pos to stringResource(R.string.players_filter_position, pos, players.count { it.position == pos }) }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(chips, key = { it.first ?: "all" }) { (position, label) ->
            val selected = position == positionFilter
            Text(
                text = label,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) MaterialTheme.colorScheme.onSurface else SquadColorTokens.Surface2)
                    .semantics { this.selected = selected }
                    .clickable(role = Role.Tab) { onPositionFilterSelect(position) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                style = SquadBuilderTheme.typography.label2SemiBold,
                color = if (selected) MaterialTheme.colorScheme.background else SquadColorTokens.TextSecondary,
            )
        }
    }
}

/** 포지션별로 묶은 선수 목록. 묶음 안은 등번호 순. */
@Composable
fun PlayerList(
    players: ImmutableList<TeamPlayer>,
    searchQuery: String,
    positionFilter: String?,
    onEditClick: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = players.filterRoster(searchQuery, positionFilter).groupByRosterPosition()

    if (groups.isEmpty()) {
        Box(modifier = modifier.fillMaxSize().padding(top = 48.dp), contentAlignment = Alignment.TopCenter) {
            Text(
                text = stringResource(R.string.players_no_result),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextTertiary,
            )
        }
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        groups.forEach { (position, groupPlayers) ->
            item(key = "group-$position") {
                Text(
                    text = groupLabel(position, groupPlayers.size),
                    modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 4.dp),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = SquadColorTokens.TextTertiary,
                )
            }
            items(groupPlayers, key = { it.id }) { player ->
                PlayerRow(
                    player = player,
                    onEditClick = { onEditClick(player.id) },
                    onDeleteClick = { onDeleteClick(player.id) },
                )
            }
        }
        item(key = "bottom") { Box(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun groupLabel(position: String, count: Int): String = when (position) {
    "GK" -> stringResource(R.string.players_group_gk, count)
    "DF" -> stringResource(R.string.players_group_df, count)
    "MF" -> stringResource(R.string.players_group_mf, count)
    "FW" -> stringResource(R.string.players_group_fw, count)
    else -> stringResource(R.string.players_group_other, count)
}
