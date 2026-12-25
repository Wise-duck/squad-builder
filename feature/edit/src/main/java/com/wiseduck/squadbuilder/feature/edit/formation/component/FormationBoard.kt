package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.ui.component.SoccerField
import com.wiseduck.squadbuilder.feature.edit.formation.mock.dummyPlayers
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentMapOf

private val DesignPitchWidth = 304.dp
private const val MIN_CHIP_SCALE = 0.85f
private const val MAX_CHIP_SCALE = 1.25f

@Composable
fun FormationBoard(
    modifier: Modifier = Modifier,
    players: ImmutableList<Placement>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>> = persistentMapOf(),
    onPlayerClick: (Int) -> Unit,
    onPlayerDragStart: (Int) -> Unit,
    onPlayerDrag: (Int, Float, Float) -> Unit,
    onPlayerDragEnd: (Int, Float, Float) -> Unit,
    onPitchClick: () -> Unit = {},
    selectedSlotId: Int? = null,
    background: @Composable (maxWidth: Dp, maxHeight: Dp) -> Unit = { _, _ -> SoccerField() },
) {
    val currentOnPitchClick by rememberUpdatedState(onPitchClick)

    BoxWithConstraints(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(onTap = { currentOnPitchClick() })
        },
    ) {
        // 디자인 기준 피치 폭(304dp)에서 셔츠 34dp. 더 넓은 화면에서는 같은 비율로 키우되 너무 커지지 않게 막는다
        val scaleFactor = (maxWidth / DesignPitchWidth).coerceIn(MIN_CHIP_SCALE, MAX_CHIP_SCALE)

        background(maxWidth, maxHeight)

        PlayerPlacementLayer(
            players = players,
            playedQuarters = playedQuarters,
            scaleFactor = scaleFactor,
            selectedSlotId = selectedSlotId,
            onPlayerClick = onPlayerClick,
            onPlayerDragStart = onPlayerDragStart,
            onPlayerDrag = onPlayerDrag,
            onPlayerDragEnd = onPlayerDragEnd,
            soccerFieldWidth = maxWidth,
            soccerFieldHeight = maxHeight,
        )
    }
}

@ComponentPreview
@Composable
private fun FormationBoardPreview() {
    SquadBuilderTheme {
        FormationBoard(
            players = dummyPlayers,
            onPlayerClick = {},
            onPlayerDragStart = {},
            onPlayerDrag = { _, _, _ -> },
            onPlayerDragEnd = { _, _, _ -> },
        )
    }
}
