package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf

private val TileShape = RoundedCornerShape(12.dp)

/**
 * 이번 쿼터에 뛰지 않는 선수 목록. 피치 칩과 같은 출전 막대를 보여줘서 덜 뛴 선수를 바로 고를 수 있다.
 * 피치 자리와 벤치 선수를 어느 쪽이든 먼저 탭하고, 이어서 다른 쪽을 탭하면 배치된다.
 */
@Composable
fun BenchRow(
    players: ImmutableList<TeamPlayer>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    selectedPlayerId: Int?,
    onPlayerClick: (Int) -> Unit,
    onStatusClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
    isRosterLoaded: Boolean = true,
    isRosterEmpty: Boolean = false,
    selectedSlotId: Int? = null,
    onUnassignClick: (() -> Unit)? = null,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedSlotId) { listState.requestScrollToItem(0) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(
                    start = SquadBuilderTheme.spacing.screenX,
                    end = SquadBuilderTheme.spacing.screenX,
                    top = 4.dp,
                    bottom = 8.dp,
                )
                .heightIn(min = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.formation_bench_title),
                style = SquadBuilderTheme.typography.label13Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = " " + stringResource(R.string.formation_bench_count, players.size),
                style = SquadBuilderTheme.typography.label13Medium,
                color = SquadColorTokens.TextTertiary,
            )
            Spacer(modifier = Modifier.weight(1f))
            if (!isRosterLoaded || !isRosterEmpty) {
                Text(
                    text = stringResource(R.string.quarter_status_title),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SquadColorTokens.Surface2)
                        .clickable(role = Role.Button, onClick = onStatusClick)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = SquadColorTokens.TextPrimary,
                )
            }
        }

        if (isRosterEmpty) {
            if (isRosterLoaded) {
                NoRosterTile(onRegisterClick = onRegisterClick)
            } else {
                Spacer(modifier = Modifier.height(52.dp))
            }
        } else if (players.isEmpty()) {
            Row(
                modifier = Modifier
                    .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, bottom = 2.dp)
                    .height(50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onUnassignClick != null) UnassignTile(onClick = onUnassignClick)
                Text(
                    text = stringResource(R.string.formation_bench_empty),
                    style = SquadBuilderTheme.typography.caption1Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        } else {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onUnassignClick != null) {
                    item(key = "unassign") { UnassignTile(onClick = onUnassignClick) }
                }
                items(players, key = { it.id }) { player ->
                    BenchTile(
                        player = player,
                        playedQuarters = playedQuarters[player.id] ?: persistentSetOf(),
                        selected = player.id == selectedPlayerId,
                        onClick = { onPlayerClick(player.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun NoRosterTile(
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, bottom = 2.dp)
            .fillMaxWidth()
            .height(50.dp)
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.quarter_status_empty),
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.label2Regular,
            color = SquadColorTokens.TextSecondary,
        )
        Text(
            text = stringResource(R.string.formation_bench_register),
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .clickable(role = Role.Button, onClick = onRegisterClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            style = SquadBuilderTheme.typography.label2SemiBold,
            color = Color.Black,
        )
    }
}

@Composable
private fun UnassignTile(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(50.dp)
            .clip(TileShape)
            .border(1.5.dp, SquadColorTokens.Surface3, TileShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_down),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = SquadColorTokens.TextSecondary,
        )
        Text(
            text = stringResource(R.string.formation_bench_unassign),
            style = SquadBuilderTheme.typography.label2SemiBold,
            color = SquadColorTokens.TextSecondary,
        )
    }
}

@Composable
internal fun BenchTile(
    player: TeamPlayer,
    playedQuarters: ImmutableSet<Int>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(TileShape)
            .background(if (selected) SquadColorTokens.AccentSoft else containerColor)
            .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, TileShape)
            .semantics { this.selected = selected }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KitShirt(
            number = player.backNumber?.toString(),
            isGuest = player.isGuest,
            isGoalkeeper = player.position == "GK",
            modifier = Modifier.size(30.dp),
        )
        Column {
            Text(
                text = player.name,
                style = SquadBuilderTheme.typography.label2SemiBold.copy(lineHeight = 17.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = player.position,
                    style = SquadBuilderTheme.typography.caption105SemiBold.copy(fontWeight = FontWeight.Medium),
                    color = SquadColorTokens.TextTertiary,
                )
                QuarterBar(playedQuarters = playedQuarters)
            }
        }
    }
}

@Composable
private fun QuarterBar(playedQuarters: ImmutableSet<Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (quarter in 1..4) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (quarter in playedQuarters) MaterialTheme.colorScheme.primary else SquadColorTokens.Surface3),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BenchRowPreview() {
    SquadBuilderTheme {
        BenchRow(
            players = persistentListOf(
                TeamPlayer(id = 12, teamId = 1, name = "서준혁", backNumber = 13, position = "DF"),
                TeamPlayer(id = 13, teamId = 1, name = "신재원", backNumber = null, position = "MF", isGuest = true),
            ),
            playedQuarters = persistentMapOf(12 to persistentSetOf(2, 3, 4)),
            selectedPlayerId = 13,
            onPlayerClick = {},
            onStatusClick = {},
            onRegisterClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BenchRowNoRosterPreview() {
    SquadBuilderTheme {
        BenchRow(
            players = persistentListOf(),
            playedQuarters = persistentMapOf(),
            selectedPlayerId = null,
            onPlayerClick = {},
            onStatusClick = {},
            onRegisterClick = {},
            isRosterEmpty = true,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BenchRowFilledSlotSelectedPreview() {
    SquadBuilderTheme {
        BenchRow(
            players = persistentListOf(
                TeamPlayer(id = 12, teamId = 1, name = "서준혁", backNumber = 13, position = "DF"),
            ),
            playedQuarters = persistentMapOf(),
            selectedPlayerId = null,
            onPlayerClick = {},
            onStatusClick = {},
            onRegisterClick = {},
            selectedSlotId = 1,
            onUnassignClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BenchRowFilledSlotSelectedEmptyBenchPreview() {
    SquadBuilderTheme {
        BenchRow(
            players = persistentListOf(),
            playedQuarters = persistentMapOf(),
            selectedPlayerId = null,
            onPlayerClick = {},
            onStatusClick = {},
            onRegisterClick = {},
            selectedSlotId = 1,
            onUnassignClick = {},
        )
    }
}
