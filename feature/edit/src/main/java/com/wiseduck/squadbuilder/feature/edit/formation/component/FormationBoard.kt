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
import com.wiseduck.squadbuilder.core.ui.component.SoccerField
import com.wiseduck.squadbuilder.feature.edit.formation.mock.dummyPlayers
import kotlinx.collections.immutable.persistentMapOf

private val DesignPitchWidth = 304.dp
private val DesignPitchHeight = 400.dp
private const val MIN_CHIP_SCALE = 0.85f
private const val MAX_CHIP_SCALE = 1.25f

@Composable
fun FormationBoard(
    onPitchClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (width: Dp, height: Dp, scaleFactor: Float) -> Unit,
) {
    val currentOnPitchClick by rememberUpdatedState(onPitchClick)

    BoxWithConstraints(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(onTap = { currentOnPitchClick() })
        },
    ) {
        // 디자인 기준 피치(304x400dp)에서 셔츠 34dp. 폭과 높이 중 더 빠듯한 쪽에 맞추되 너무 커지거나 작아지지 않게 막는다
        val scaleFactor = minOf(maxWidth / DesignPitchWidth, maxHeight / DesignPitchHeight).coerceIn(MIN_CHIP_SCALE, MAX_CHIP_SCALE)

        content(maxWidth, maxHeight, scaleFactor)
    }
}

@ComponentPreview
@Composable
private fun FormationBoardPreview() {
    SquadBuilderTheme {
        FormationBoard(onPitchClick = {}) { width, height, scaleFactor ->
            SoccerField(aspectRatio = null)
            PlayerPlacementLayer(
                players = dummyPlayers,
                playedQuarters = persistentMapOf(),
                scaleFactor = scaleFactor,
                selectedSlotId = null,
                isDimmingEnabled = true,
                onPlayerDragStart = {},
                onPlayerDrag = { _, _, _ -> },
                onPlayerDragEnd = { _, _ -> },
                onPlayerClick = {},
                soccerFieldWidth = width,
                soccerFieldHeight = height,
            )
        }
    }
}
