package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.skeleton.ListRowSkeleton

private const val SKELETON_TEAM_COUNT = 3

/** 홈 첫 로딩 스켈레톤. [showTopCard]면 다가오는 경기 카드 자리도 채운다. */
@Composable
internal fun HomeSkeleton(
    showTopCard: Boolean,
    modifier: Modifier = Modifier,
) {
    ShimmerProvider {
        Column(modifier = modifier.fillMaxSize()) {
            if (showTopCard) {
                ShimmerLine(
                    style = SquadBuilderTheme.typography.title16Bold,
                    modifier = Modifier.padding(
                        start = SquadBuilderTheme.spacing.screenX,
                        end = SquadBuilderTheme.spacing.screenX,
                        top = 12.dp,
                        bottom = 12.dp,
                    ),
                    widthFraction = 0.3f,
                )
                UpcomingMatchCardSkeleton()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = SquadBuilderTheme.spacing.screenX, end = 12.dp, top = 26.dp, bottom = 4.dp)
                    .height(40.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                ShimmerLine(style = SquadBuilderTheme.typography.title16Bold, widthFraction = 0.25f)
            }
            repeat(SKELETON_TEAM_COUNT) {
                ListRowSkeleton(leadingSize = 44.dp)
            }
        }
    }
}

@Composable
private fun UpcomingMatchCardSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SquadBuilderTheme.spacing.screenX)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(SquadColorTokens.Surface1)
            .padding(16.dp),
    ) {
        ShimmerLine(style = SquadBuilderTheme.typography.label2Regular, widthFraction = 0.35f)
        ShimmerLine(
            style = SquadBuilderTheme.typography.headline19Bold,
            modifier = Modifier.padding(top = 8.dp),
            widthFraction = 0.6f,
        )
        ShimmerLine(
            style = SquadBuilderTheme.typography.caption125Regular,
            modifier = Modifier.padding(top = 3.dp),
            widthFraction = 0.45f,
        )
        ShimmerBox(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .height(42.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390, heightDp = 640)
@Composable
private fun HomeSkeletonPreview() {
    SquadBuilderTheme {
        HomeSkeleton(showTopCard = true)
    }
}
