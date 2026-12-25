package com.wiseduck.squadbuilder.core.designsystem.component.tag

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.PlayerPosition
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadDimenTokens

private const val TAG_BACKGROUND_ALPHA = 0.14f
private val TagShape = RoundedCornerShape(SquadDimenTokens.RadiusXs)

/** 포지션 태그 (GK 노랑 · DF 파랑 · MF 초록 · FW 빨강). 글자색과 같은 색 14% 바탕. */
@Composable
fun PositionTag(
    position: String,
    modifier: Modifier = Modifier,
) {
    val color = PlayerPosition.getColor(position)
    Text(
        text = position,
        modifier = modifier
            .height(19.dp)
            .background(color.copy(alpha = TAG_BACKGROUND_ALPHA), TagShape)
            .padding(horizontal = 6.dp)
            .wrapContentHeight(Alignment.CenterVertically),
        style = SquadBuilderTheme.typography.caption11Bold,
        color = color,
        maxLines = 1,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PositionTagPreview() {
    SquadBuilderTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("GK", "DF", "MF", "FW").forEach { PositionTag(position = it) }
        }
    }
}
