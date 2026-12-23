package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.skeleton.ListRowSkeleton

private const val SKELETON_CHIP_COUNT = 4
private const val SKELETON_ROW_COUNT = 6

/** 선수 목록 첫 로딩 스켈레톤: 검색창, 포지션 필터, 선수 줄. */
@Composable
internal fun PlayerListSkeleton(modifier: Modifier = Modifier) {
    val screenX = SquadBuilderTheme.spacing.screenX
    ShimmerProvider {
        Column(modifier = modifier.fillMaxSize()) {
            ShimmerBox(
                modifier = Modifier
                    .padding(start = screenX, end = screenX, top = 4.dp)
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(10.dp),
            )
            Row(
                modifier = Modifier.padding(start = screenX, end = screenX, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(SKELETON_CHIP_COUNT) {
                    ShimmerBox(
                        modifier = Modifier.size(width = 56.dp, height = 30.dp),
                        shape = RoundedCornerShape(15.dp),
                    )
                }
            }
            repeat(SKELETON_ROW_COUNT) {
                ListRowSkeleton(
                    leadingSize = 36.dp,
                    showSubtitle = false,
                    contentPadding = PaddingValues(horizontal = screenX, vertical = 16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390, heightDp = 640)
@Composable
private fun PlayerListSkeletonPreview() {
    SquadBuilderTheme {
        PlayerListSkeleton()
    }
}
