package com.wiseduck.squadbuilder.core.designsystem.component.pill

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

private val PillHeight = 30.dp
private val PillShape = RoundedCornerShape(15.dp)

/**
 * 칩 버튼(포지션 필터, 공유 쿼터 선택 등). 선택되면 흰 바탕에 검정 글자.
 */
@Composable
fun SquadPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.Tab,
) {
    // 터치 영역은 Compose가 최소 터치 크기(48dp)까지 자동으로 넓혀 준다
    Row(
        modifier = modifier
            .height(PillHeight)
            .clip(PillShape)
            .background(if (selected) Color.White else SquadColorTokens.Surface2)
            .semantics { this.selected = selected }
            .clickable(role = role, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = text,
            style = SquadBuilderTheme.typography.label2SemiBold,
            color = if (selected) Color.Black else SquadColorTokens.TextSecondary,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SquadPillPreview() {
    SquadBuilderTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SquadPill(text = "전체 14", selected = true, onClick = {})
            SquadPill(text = "GK 1", selected = false, onClick = {})
            SquadPill(text = "4쿼터 모아보기", selected = false, onClick = {})
        }
    }
}
