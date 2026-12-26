package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.pill.SquadPill
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.player.GUEST_GROUP
import com.wiseduck.squadbuilder.feature.edit.player.ROSTER_POSITIONS
import com.wiseduck.squadbuilder.feature.edit.player.filterRoster
import com.wiseduck.squadbuilder.feature.edit.player.groupByRosterPosition
import com.wiseduck.squadbuilder.feature.edit.player.rosterGroup
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import com.wiseduck.squadbuilder.core.ui.R as CoreUiR

private val TopFadeHeight = 12.dp

@Composable
fun PlayerSearchField(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        textStyle = SquadBuilderTheme.typography.label1Medium.copy(color = SquadColorTokens.TextPrimary),
        cursorBrush = SolidColor(SquadColorTokens.TextPrimary),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 4.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SquadColorTokens.Surface1)
            .padding(horizontal = 12.dp),
        decorationBox = { field ->
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(CoreUiR.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = SquadColorTokens.TextTertiary,
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.players_search_hint),
                            style = SquadBuilderTheme.typography.label1Medium,
                            color = SquadColorTokens.TextTertiary,
                        )
                    }
                    field()
                }
            }
        },
    )
}

/** 포지션 탭(인원 수 포함). 포지션별 인원이 보여서 어느 포지션이 모자란지 바로 알 수 있다. */
@Composable
fun PlayerFilterChips(
    players: ImmutableList<TeamPlayer>,
    positionFilter: String?,
    onPositionFilterSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val guestCount = players.count { it.isGuest }
    val chips = buildList<Pair<String?, String>> {
        add(null to stringResource(R.string.players_filter_all, players.size))
        ROSTER_POSITIONS.forEach { pos ->
            add(pos to stringResource(R.string.players_filter_position, pos, players.count { it.rosterGroup == pos }))
        }
        if (guestCount > 0) add(GUEST_GROUP to stringResource(R.string.players_group_guest, guestCount))
    }
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = SquadBuilderTheme.spacing.screenX,
            end = SquadBuilderTheme.spacing.screenX,
            top = 12.dp,
            bottom = 12.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(chips, key = { it.first ?: "all" }) { (position, label) ->
            SquadPill(
                text = label,
                selected = position == positionFilter,
                onClick = { onPositionFilterSelect(position) },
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
    isSelecting: Boolean = false,
    selectedPlayerIds: ImmutableSet<Int> = persistentSetOf(),
    onToggle: (Int) -> Unit = {},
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

    val listState = rememberLazyListState()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .topFade(listState),
        state = listState,
    ) {
        groups.forEachIndexed { index, (position, groupPlayers) ->
            item(key = "group-$position") {
                Text(
                    text = groupLabel(position, groupPlayers.size),
                    modifier = Modifier.padding(
                        start = SquadBuilderTheme.spacing.screenX,
                        top = if (index == 0) 10.dp else 18.dp,
                        bottom = 2.dp,
                    ),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = SquadColorTokens.TextTertiary,
                )
            }
            items(groupPlayers, key = { it.id }) { player ->
                PlayerRow(
                    player = player,
                    onEditClick = { onEditClick(player.id) },
                    onDeleteClick = { onDeleteClick(player.id) },
                    isSelecting = isSelecting,
                    isSelected = player.id in selectedPlayerIds,
                    onToggle = { onToggle(player.id) },
                )
            }
        }
        item(key = "bottom") { Box(modifier = Modifier.height(24.dp)) }
    }
}

private fun Modifier.topFade(listState: LazyListState): Modifier = drawWithContent {
    drawContent()
    val fadeHeight = TopFadeHeight.toPx()
    val scrolled = if (listState.firstVisibleItemIndex > 0) fadeHeight else listState.firstVisibleItemScrollOffset.toFloat()
    drawRect(
        brush = Brush.verticalGradient(colors = listOf(SquadColorTokens.Bg, Color.Transparent), endY = fadeHeight),
        size = size.copy(height = fadeHeight),
        alpha = (scrolled / fadeHeight).coerceIn(0f, 1f),
    )
}

@Composable
private fun groupLabel(position: String, count: Int): String = when (position) {
    "GK" -> stringResource(R.string.players_group_gk, count)
    "DF" -> stringResource(R.string.players_group_df, count)
    "MF" -> stringResource(R.string.players_group_mf, count)
    "FW" -> stringResource(R.string.players_group_fw, count)
    GUEST_GROUP -> stringResource(R.string.players_group_guest, count)
    else -> stringResource(R.string.players_group_other, count)
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun PlayerSearchFieldPreview() {
    SquadBuilderTheme {
        PlayerSearchField(searchQuery = "", onSearchQueryChange = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun PlayerFilterChipsPreview() {
    SquadBuilderTheme {
        PlayerFilterChips(players = persistentListOf(), positionFilter = null, onPositionFilterSelect = {})
    }
}
