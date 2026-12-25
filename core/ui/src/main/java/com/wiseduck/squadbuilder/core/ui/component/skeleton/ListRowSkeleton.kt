package com.wiseduck.squadbuilder.core.ui.component.skeleton

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme

/** 아이콘 + 제목(+ 부제목) 모양의 목록 한 줄 스켈레톤. 팀, 선수, 저장된 라인업 목록에서 쓴다. */
@Composable
fun ListRowSkeleton(
    leadingSize: Dp,
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = SquadBuilderTheme.spacing.screenX, vertical = 12.dp),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerBox(
            modifier = Modifier.size(leadingSize),
            shape = RoundedCornerShape(leadingSize * 0.27f),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            ShimmerLine(style = SquadBuilderTheme.typography.body15SemiBold, widthFraction = 0.45f)
            if (showSubtitle) {
                ShimmerLine(
                    style = SquadBuilderTheme.typography.caption125Regular,
                    modifier = Modifier.padding(top = 2.dp),
                    widthFraction = 0.3f,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun ListRowSkeletonPreview() {
    SquadBuilderTheme {
        ShimmerProvider {
            Column {
                ListRowSkeleton(leadingSize = 44.dp)
                ListRowSkeleton(leadingSize = 36.dp, showSubtitle = false)
            }
        }
    }
}
