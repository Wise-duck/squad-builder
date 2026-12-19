package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.ui.component.PlayerChip
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun PlayerPlacementLayer(
    players: ImmutableList<Placement>,
    scaleFactor: Float,
    onPlayerDragStart: (Int) -> Unit,
    onPlayerDrag: (Int, Float, Float) -> Unit,
    onPlayerDragEnd: (Int, Float, Float) -> Unit,
    onPlayerClick: (Int) -> Unit,
    soccerFieldWidth: Dp,
    soccerFieldHeight: Dp,
) {
    val originalChipWidth = 56.dp
    val originalChipHeight = 64.dp

    val currentFieldWidth by rememberUpdatedState(soccerFieldWidth)
    val currentFieldHeight by rememberUpdatedState(soccerFieldHeight)
    val currentScaleFactor by rememberUpdatedState(scaleFactor)
    val currentOnDragStart by rememberUpdatedState(onPlayerDragStart)
    val currentOnDrag by rememberUpdatedState(onPlayerDrag)
    val currentOnDragEnd by rememberUpdatedState(onPlayerDragEnd)
    val currentOnClick by rememberUpdatedState(onPlayerClick)

    players.forEach { player ->
        key(player.slotId) {
            val calculatedX = (soccerFieldWidth * player.coordX) - (originalChipWidth / 2)
            val calculatedY = (soccerFieldHeight * player.coordY) - (originalChipHeight / 2)

            val xOffset = calculatedX.coerceIn(0.dp, soccerFieldWidth - originalChipWidth)
            val yOffset = calculatedY.coerceIn(0.dp, soccerFieldHeight - originalChipHeight)

            Column(
                modifier = Modifier
                    .offset(x = xOffset, y = yOffset),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PlayerChip(
                    modifier = Modifier
                        .scale(scaleFactor)
                        .pointerInput(player.slotId) {
                            coroutineScope {
                                launch {
                                    detectDragGestures(
                                        onDragStart = { currentOnDragStart(player.slotId) },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val deltaX = dragAmount.x / currentFieldWidth.toPx()
                                            val deltaY = dragAmount.y / currentFieldHeight.toPx()
                                            currentOnDrag(player.slotId, deltaX, deltaY)
                                        },
                                        onDragEnd = {
                                            val chipScale = currentScaleFactor
                                            val relativeChipWidth = (originalChipWidth.toPx() * chipScale) / currentFieldWidth.toPx()
                                            val relativeChipHeight = (originalChipHeight.toPx() * chipScale) / currentFieldHeight.toPx()
                                            currentOnDragEnd(player.slotId, relativeChipWidth, relativeChipHeight)
                                        },
                                    )
                                }
                                launch {
                                    detectTapGestures(
                                        onTap = { currentOnClick(player.slotId) },
                                    )
                                }
                            }
                        },
                    position = player.playerPosition,
                    number = player.playerBackNumber,
                    name = player.playerName,
                )
            }
        }
    }
}
