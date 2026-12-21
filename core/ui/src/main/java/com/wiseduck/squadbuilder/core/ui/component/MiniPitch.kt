package com.wiseduck.squadbuilder.core.ui.component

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
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

// 썸네일 셔츠 크기 = 피치 폭의 11%. 11명이 겹치지 않으면서 대형 모양이 보이는 크기
private const val SHIRT_WIDTH_RATIO = 0.11f

/**
 * 라인업 썸네일. 보드와 같은 피치 위에 등번호 없는 셔츠로 대형 모양만 보여준다.
 * 이름보다 대형 모양으로 라인업을 더 빨리 알아볼 수 있다.
 */
@Composable
fun MiniPitch(
    points: ImmutableList<PitchPoint>,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SquadBuilderTheme.radius.md,
) {
    SoccerField(modifier = modifier, cornerRadius = cornerRadius) {
        val shirt = maxWidth * SHIRT_WIDTH_RATIO
        points.forEach { point ->
            KitShirt(
                number = null,
                isGoalkeeper = point.isGoalkeeperArea(),
                modifier = Modifier
                    .size(shirt)
                    .offset(
                        x = maxWidth * point.x - shirt / 2,
                        y = maxHeight * point.y - shirt / 2,
                    ),
            )
        }
    }
}

/** 보드의 GK 구역(가로 40~60%, 세로 80% 아래)에 있으면 골키퍼 셔츠로 그린다. */
internal fun PitchPoint.isGoalkeeperArea(): Boolean = x in 0.4f..0.6f && y >= 0.8f

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MiniPitchPreview() {
    SquadBuilderTheme {
        MiniPitch(
            points = persistentListOf(
                PitchPoint(0.5f, 0.88f),
                PitchPoint(0.16f, 0.72f), PitchPoint(0.38f, 0.76f), PitchPoint(0.62f, 0.76f), PitchPoint(0.84f, 0.72f),
                PitchPoint(0.16f, 0.47f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.47f),
                PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
