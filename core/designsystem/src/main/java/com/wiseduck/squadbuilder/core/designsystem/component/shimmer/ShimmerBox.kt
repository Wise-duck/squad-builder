package com.wiseduck.squadbuilder.core.designsystem.component.shimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.shimmer
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

/** 로딩 자리를 채우는 박스. [animate]가 false면 쉬머 없이 멈춘 박스로 남는다. */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
    animate: Boolean = true,
) {
    Box(
        modifier = modifier
            .then(if (animate) Modifier.shimmer() else Modifier)
            .background(color = SquadColorTokens.Surface2, shape = shape),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun ShimmerBoxPreview() {
    SquadBuilderTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
            )
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                animate = false,
            )
        }
    }
}
