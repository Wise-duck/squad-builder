package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.detail.team.LineupCard
import com.wiseduck.squadbuilder.feature.detail.team.dateLabel
import kotlinx.collections.immutable.persistentListOf
import java.time.LocalDate
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

/** 라인업 그리드 한 칸: 1쿼터 대형 썸네일 + 이름 + 상대 팀 · 경기 날짜. 누르면 그 라인업이 바로 열리고, 선택 중이면 고르거나 뺀다. */
@Composable
fun LineupGridCard(
    lineup: LineupCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelecting: Boolean = false,
    isSelected: Boolean = false,
) {
    val shape = RoundedCornerShape(SquadBuilderTheme.radius.md)
    Column(
        modifier = modifier
            .clip(shape)
            .then(
                if (isSelecting) {
                    Modifier.toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onClick() })
                } else {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                },
            ),
    ) {
        Box {
            MiniPitch(
                points = lineup.points,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .then(if (isSelected) Modifier.border(2.dp, SquadColorTokens.Accent, shape) else Modifier),
            )
            if (isSelecting) {
                SelectionMark(
                    isSelected = isSelected,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp)) {
            Text(
                text = lineup.name,
                style = SquadBuilderTheme.typography.label2SemiBold.copy(fontSize = 13.5.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val dateLabel = lineup.dateLabel(LocalDate.now())
            Row(modifier = Modifier.padding(top = 2.dp)) {
                if (lineup.opponent != null) {
                    Text(
                        text = stringResource(R.string.team_detail_lineup_opponent, lineup.opponent),
                        modifier = Modifier.weight(1f, fill = false),
                        style = SquadBuilderTheme.typography.caption125Regular,
                        color = SquadColorTokens.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (dateLabel != null) {
                    Text(
                        text = if (lineup.opponent != null) " · $dateLabel" else dateLabel,
                        style = SquadBuilderTheme.typography.caption125Regular,
                        color = SquadColorTokens.TextTertiary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectionMark(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(if (isSelected) SquadColorTokens.Accent else Color.Black.copy(alpha = 0.45f), CircleShape)
            .then(if (isSelected) Modifier else Modifier.border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 180)
@Composable
private fun LineupGridCardPreview() {
    SquadBuilderTheme {
        LineupGridCard(
            lineup = LineupCard(
                formationId = 1,
                name = "새 포메이션",
                points = persistentListOf(PitchPoint(0.5f, 0.88f), PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f)),
                opponent = "강남 유나이티드",
                matchAtMillis = 1_797_721_200_000L,
            ),
            onClick = {},
            isSelecting = true,
            isSelected = true,
        )
    }
}
