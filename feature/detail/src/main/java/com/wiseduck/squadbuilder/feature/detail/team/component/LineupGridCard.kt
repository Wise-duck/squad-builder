package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.detail.team.LineupCard
import kotlinx.collections.immutable.persistentListOf

/** 라인업 그리드 한 칸: 1쿼터 대형 썸네일 + 이름 + 생성일. 누르면 그 라인업이 바로 열린다. */
@Composable
fun LineupGridCard(
    lineup: LineupCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        MiniPitch(
            points = lineup.points,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lineup.name,
            style = SquadBuilderTheme.typography.label2SemiBold.copy(fontSize = 13.5.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = lineup.createdAt.take(10).replace('-', '.'),
            modifier = Modifier.padding(top = 2.dp),
            style = SquadBuilderTheme.typography.caption125Regular,
            color = SquadColorTokens.TextTertiary,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 180)
@Composable
private fun LineupGridCardPreview() {
    SquadBuilderTheme {
        LineupGridCard(
            lineup = LineupCard(
                formationId = 1,
                name = "12/20 vs 강남 유나이티드",
                createdAt = "2026-12-18T09:00:00Z",
                points = persistentListOf(PitchPoint(0.5f, 0.88f), PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f)),
            ),
            onClick = {},
        )
    }
}
