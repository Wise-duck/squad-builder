package com.wiseduck.squadbuilder.core.designsystem.component.shimmer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme

/** 글자 한 줄 자리를 채우는 쉬머 막대. [style]의 줄 높이만큼 자리를 차지한다. */
@Composable
fun ShimmerLine(
    style: TextStyle,
    modifier: Modifier = Modifier,
    widthFraction: Float = 1f,
) {
    val density = LocalDensity.current
    val fontSize = with(density) { style.fontSize.toDp() }
    val lineHeight = if (style.lineHeight.isSpecified) with(density) { style.lineHeight.toDp() } else fontSize * 1.4f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(lineHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .height(fontSize * 0.8f),
            shape = RoundedCornerShape(4.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 390)
@Composable
private fun ShimmerLinePreview() {
    SquadBuilderTheme {
        ShimmerProvider {
            Column(modifier = Modifier.padding(16.dp)) {
                ShimmerLine(style = SquadBuilderTheme.typography.title16Bold, widthFraction = 0.4f)
                ShimmerLine(
                    style = SquadBuilderTheme.typography.caption125Regular,
                    modifier = Modifier.padding(top = 4.dp),
                    widthFraction = 0.6f,
                )
            }
        }
    }
}
