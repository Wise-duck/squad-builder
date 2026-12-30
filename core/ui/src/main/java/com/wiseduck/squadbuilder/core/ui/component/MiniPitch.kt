package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

// 썸네일 셔츠 크기 = 피치 폭의 11%. 11명이 겹치지 않으면서 대형 모양이 보이는 크기
private const val SHIRT_WIDTH_RATIO = 0.11f

/**
 * 라인업 썸네일. 보드와 같은 피치 위에 등번호 없는 셔츠로 대형 모양만 보여준다.
 * 이름보다 대형 모양으로 라인업을 더 빨리 알아볼 수 있다.
 *
 * @param numbers [players]와 같은 순서의 등번호. 시작 화면처럼 썸네일이 크고 번호를 알 때만 넘긴다.
 */
@Composable
fun MiniPitch(
    players: ImmutableList<ThumbnailPlayer>,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SquadBuilderTheme.radius.md,
    numbers: ImmutableList<String>? = null,
) {
    // 썸네일은 부르는 쪽이 폭·높이를 정하므로 비율을 강제하지 않는다
    SoccerField(modifier = modifier, cornerRadius = cornerRadius, aspectRatio = null) {
        // 등번호를 넣는 큰 썸네일은 피치가 옆으로 넓게 늘어나도 셔츠가 커지지 않게, 피치 비율 기준 폭으로 크기를 정한다
        val baseWidth = if (numbers != null) minOf(maxWidth, maxHeight * SOCCER_FIELD_ASPECT_RATIO) else maxWidth
        val shirt = baseWidth * SHIRT_WIDTH_RATIO
        players.forEachIndexed { index, player ->
            KitShirt(
                number = numbers?.getOrNull(index),
                isGoalkeeper = player.point.isGoalkeeperArea(),
                isGuest = player.isGuest,
                modifier = Modifier
                    .size(shirt)
                    .offset(
                        x = maxWidth * player.point.x - shirt / 2,
                        y = maxHeight * player.point.y - shirt / 2,
                    ),
            )
        }
    }
}

/** 보드의 GK 구역(가로 40~60%, 세로 80% 아래)에 있으면 골키퍼 셔츠로 그린다. */
internal fun PitchPoint.isGoalkeeperArea(): Boolean = x in 0.4f..0.6f && y >= 0.8f

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun MiniPitchPreview() {
    SquadBuilderTheme {
        MiniPitch(
            players = listOf(
                PitchPoint(0.5f, 0.88f),
                PitchPoint(0.16f, 0.72f), PitchPoint(0.38f, 0.76f), PitchPoint(0.62f, 0.76f), PitchPoint(0.84f, 0.72f),
                PitchPoint(0.16f, 0.47f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.47f),
                PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f),
            ).mapIndexed { index, point -> ThumbnailPlayer(point, isGuest = index == 6) }.toPersistentList(),
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .height(250.dp),
        )
    }
}
