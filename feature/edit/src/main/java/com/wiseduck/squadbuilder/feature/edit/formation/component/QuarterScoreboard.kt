package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.edit.R

private const val SLOT_COUNT = 11

/**
 * 스코어보드형 쿼터 탭. 다 채운 쿼터는 인원 수, 덜 채운 쿼터는 "작성 중"을 보여줘서
 * 어느 쿼터 라인업이 아직 덜 짜였는지 탭을 눌러보지 않아도 알 수 있다.
 */
@Composable
fun QuarterScoreboard(
    currentQuarter: Int,
    assignedCounts: Map<Int, Int>,
    onQuarterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .background(SquadColorTokens.Surface1)
            .padding(3.dp),
    ) {
        for (quarter in 1..4) {
            val selected = quarter == currentQuarter
            val count = assignedCounts[quarter] ?: 0
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) SquadColorTokens.Surface3 else SquadColorTokens.Surface1)
                    .semantics { this.selected = selected }
                    .clickable(role = Role.Tab) { onQuarterClick(quarter) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.formation_quarter_tab_label, quarter),
                    style = SquadBuilderTheme.typography.body15Bold,
                    color = if (selected) SquadColorTokens.TextPrimary else SquadColorTokens.TextSecondary,
                )
                Text(
                    text = if (count == SLOT_COUNT) {
                        stringResource(R.string.formation_quarter_full, count)
                    } else {
                        stringResource(R.string.formation_quarter_in_progress)
                    },
                    style = SquadBuilderTheme.typography.caption105SemiBold.copy(fontSize = 10.sp),
                    color = when {
                        selected -> SquadColorTokens.AccentText
                        else -> SquadColorTokens.TextTertiary
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun QuarterScoreboardPreview() {
    SquadBuilderTheme {
        QuarterScoreboard(
            currentQuarter = 1,
            assignedCounts = mapOf(1 to 11, 2 to 11, 3 to 11, 4 to 7),
            onQuarterClick = {},
        )
    }
}
