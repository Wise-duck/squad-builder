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
import com.wiseduck.squadbuilder.core.ui.component.PlayerChipHeight
import com.wiseduck.squadbuilder.core.ui.component.PlayerChipWidth
import com.wiseduck.squadbuilder.feature.edit.formation.data.getPositionForCoordinates
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun PlayerPlacementLayer(
    players: ImmutableList<Placement>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    scaleFactor: Float,
    onPlayerDragStart: (Int) -> Unit,
    onPlayerDrag: (Int, Float, Float) -> Unit,
    onPlayerDragEnd: (Int, Float, Float) -> Unit,
    onPlayerClick: (Int) -> Unit,
    soccerFieldWidth: Dp,
    soccerFieldHeight: Dp,
) {
    val originalChipWidth = PlayerChipWidth
    val originalChipHeight = PlayerChipHeight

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
                    // 저장된 playerPosition은 예전 좌표 기준일 수 있어서, 지금 서 있는 위치로 자리를 판단한다.
                    // 골키퍼 셔츠는 골문 앞에 선 선수가 입는다.
                    position = getPositionForCoordinates(player.coordX, player.coordY).ifEmpty { player.playerPosition },
                    number = player.playerId?.let { player.playerBackNumber },
                    name = player.playerName,
                    playedQuarters = player.playerId?.let { playedQuarters[it] } ?: persistentSetOf(),
                )
            }
        }
    }
}
