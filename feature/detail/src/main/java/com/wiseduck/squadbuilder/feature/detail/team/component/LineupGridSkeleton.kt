package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme

private const val SKELETON_ROW_COUNT = 1
private const val SKELETON_COLUMN_COUNT = 2

@Composable
internal fun LineupGridSkeleton(modifier: Modifier = Modifier) {
    ShimmerProvider {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShimmerLine(
                style = SquadBuilderTheme.typography.title16Bold,
                modifier = Modifier.padding(vertical = 5.dp),
                widthFraction = 0.25f,
            )
            repeat(SKELETON_ROW_COUNT) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(SKELETON_COLUMN_COUNT) {
                        LineupCardSkeleton(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LineupCardSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        )
        ShimmerLine(
            style = SquadBuilderTheme.typography.label2SemiBold,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp),
            widthFraction = 0.8f,
        )
        ShimmerLine(
            style = SquadBuilderTheme.typography.caption125Regular,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 2.dp),
            widthFraction = 0.55f,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun LineupGridSkeletonPreview() {
    SquadBuilderTheme {
        LineupGridSkeleton()
    }
}
