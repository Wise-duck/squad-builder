package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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

// 포메이션 전환·교체 때 칩 이동 (디자인 메모: dampingRatio 0.65, StiffnessMediumLow)
private val PlacementSpring = spring<Dp>(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)

@Composable
fun PlayerPlacementLayer(
    players: ImmutableList<Placement>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    scaleFactor: Float,
    isPicking: Boolean,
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
    val haptic = LocalHapticFeedback.current
    var draggingSlotId by remember { mutableStateOf<Int?>(null) }

    players.forEach { player ->
        key(player.slotId) {
            val calculatedX = (soccerFieldWidth * player.coordX) - (originalChipWidth / 2)
            val calculatedY = (soccerFieldHeight * player.coordY) - (originalChipHeight / 2)

            val isDragging = draggingSlotId == player.slotId
            // 드래그 중에는 손가락을 바로 따라가고, 교체·초기화·불러오기처럼 자리가 바뀔 때는 튕기듯 이동한다
            val positionSpec: AnimationSpec<Dp> = if (isDragging) snap() else PlacementSpring
            val xOffset by animateDpAsState(
                targetValue = calculatedX.coerceIn(0.dp, soccerFieldWidth - originalChipWidth),
                animationSpec = positionSpec,
                label = "chip-x",
            )
            val yOffset by animateDpAsState(
                targetValue = calculatedY.coerceIn(0.dp, soccerFieldHeight - originalChipHeight),
                animationSpec = positionSpec,
                label = "chip-y",
            )

            Column(
                modifier = Modifier
                    .zIndex(if (isDragging) 1f else 0f)
                    .offset { IntOffset(xOffset.roundToPx(), yOffset.roundToPx()) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PlayerChip(
                    modifier = Modifier
                        .scale(scaleFactor)
                        .pointerInput(player.slotId) {
                            coroutineScope {
                                launch {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingSlotId = player.slotId
                                            currentOnDragStart(player.slotId)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val deltaX = dragAmount.x / currentFieldWidth.toPx()
                                            val deltaY = dragAmount.y / currentFieldHeight.toPx()
                                            currentOnDrag(player.slotId, deltaX, deltaY)
                                        },
                                        onDragCancel = { draggingSlotId = null },
                                        onDragEnd = {
                                            draggingSlotId = null
                                            haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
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
                    isPickTarget = isPicking,
                    isDragging = isDragging,
                )
            }
        }
    }
}
