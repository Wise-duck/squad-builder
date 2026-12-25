package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadDimenTokens
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.standingPosition
import com.wiseduck.squadbuilder.feature.edit.formation.data.withPlayerInSlot
import com.wiseduck.squadbuilder.feature.edit.formation.mock.dummyPlayers
import com.wiseduck.squadbuilder.feature.edit.formation.mock.fakeTeamPlayers
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList

private const val MAX_HEIGHT_FRACTION = 0.55f
private const val COLUMN_COUNT = 2
private val SheetScrim = Color.Black.copy(alpha = 0.35f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotSheet(
    slot: Placement,
    players: ImmutableList<TeamPlayer>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    onPlayerClick: (Int) -> Unit,
    onUnassignClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SquadColorTokens.Surface1,
        scrimColor = SheetScrim,
        shape = RoundedCornerShape(topStart = SquadDimenTokens.RadiusSheet, topEnd = SquadDimenTokens.RadiusSheet),
        dragHandle = null,
        contentWindowInsets = { WindowInsets() },
    ) {
        SlotSheetContent(
            slot = slot,
            players = players,
            playedQuarters = playedQuarters,
            onPlayerClick = onPlayerClick,
            onUnassignClick = onUnassignClick,
            modifier = Modifier.heightIn(max = windowHeight() * MAX_HEIGHT_FRACTION),
        )
    }
}

@Composable
private fun SlotSheetContent(
    slot: Placement,
    players: ImmutableList<TeamPlayer>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    onPlayerClick: (Int) -> Unit,
    onUnassignClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFilled = slot.playerId != null
    val gridState = rememberLazyGridState()
    LaunchedEffect(slot.slotId) { gridState.requestScrollToItem(0) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) { SheetGrabber() }
        Text(
            text = if (isFilled) "${slot.standingPosition()} · ${slot.playerName}" else slot.standingPosition(),
            modifier = Modifier.padding(horizontal = SquadBuilderTheme.spacing.screenX),
            style = SquadBuilderTheme.typography.headline18Bold,
            color = SquadColorTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier
                .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, bottom = 12.dp)
                .heightIn(min = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(
                    when {
                        players.isEmpty() -> R.string.formation_bench_empty
                        isFilled -> R.string.formation_slot_sheet_swap
                        else -> R.string.formation_slot_sheet_fill
                    },
                ),
                modifier = Modifier.weight(1f),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextSecondary,
            )
            if (isFilled) UnassignButton(onClick = onUnassignClick)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMN_COUNT),
            modifier = Modifier.weight(1f, fill = false),
            state = gridState,
            contentPadding = PaddingValues(
                start = SquadBuilderTheme.spacing.screenX,
                end = SquadBuilderTheme.spacing.screenX,
                bottom = 20.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(players, key = { it.id }) { player ->
                BenchTile(
                    player = player,
                    playedQuarters = playedQuarters[player.id] ?: persistentSetOf(),
                    selected = false,
                    onClick = { onPlayerClick(player.id) },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SquadColorTokens.Surface2,
                )
            }
        }
    }
}

@Composable
private fun UnassignButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .background(SquadColorTokens.Surface3)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_down),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = SquadColorTokens.TextPrimary,
        )
        Text(
            text = stringResource(R.string.formation_bench_unassign),
            style = SquadBuilderTheme.typography.label2SemiBold,
            color = SquadColorTokens.TextPrimary,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121214)
@Composable
private fun SlotSheetEmptySlotPreview() {
    SquadBuilderTheme {
        SlotSheetContent(
            slot = dummyPlayers.last(),
            players = fakeTeamPlayers.toPersistentList(),
            playedQuarters = persistentMapOf(),
            onPlayerClick = {},
            onUnassignClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121214)
@Composable
private fun SlotSheetFilledSlotPreview() {
    val slotId = dummyPlayers.last().slotId
    SquadBuilderTheme {
        SlotSheetContent(
            slot = dummyPlayers.toPersistentList().withPlayerInSlot(slotId, fakeTeamPlayers.first()).last(),
            players = fakeTeamPlayers.drop(1).toPersistentList(),
            playedQuarters = persistentMapOf(),
            onPlayerClick = {},
            onUnassignClick = {},
        )
    }
}
