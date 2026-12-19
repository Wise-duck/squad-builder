package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.RecentFormation
import com.wiseduck.squadbuilder.feature.home.R

/**
 * "다가오는 경기" 카드의 빈 상태. 홈 구조는 항상 같게 두고, 경기 일정 기능이 있다는 걸 이 카드로 알린다.
 * 실제 경기 정보 표시는 서버에 경기 일정이 생긴 뒤(2단계)에 채운다.
 *
 * @param recentFormation 있으면 카드 아래쪽에 "최근 연 라인업" 한 줄을 둬서 빠른 이동을 유지한다.
 */
@Composable
fun UpcomingMatchEmptyCard(
    hasTeam: Boolean,
    recentFormation: RecentFormation?,
    onCreateClick: () -> Unit,
    onRecentClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(if (hasTeam) R.string.home_upcoming_empty_title else R.string.home_upcoming_no_team),
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (hasTeam) {
            Text(
                text = stringResource(R.string.home_upcoming_empty_description),
                modifier = Modifier.padding(top = 4.dp),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onCreateClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(
                text = stringResource(if (hasTeam) R.string.home_upcoming_create else R.string.team_create_section_title),
                style = SquadBuilderTheme.typography.label1SemiBold,
            )
        }
        if (recentFormation != null) {
            HorizontalDivider(modifier = Modifier.padding(top = 14.dp), color = SquadColorTokens.Line)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRecentClick)
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_recent_line),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.TextTertiary,
                )
                Text(
                    text = recentFormation.formationName,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.home_recent_line_open),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = SquadColorTokens.AccentText,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun UpcomingMatchEmptyCardPreview() {
    SquadBuilderTheme {
        UpcomingMatchEmptyCard(
            hasTeam = true,
            recentFormation = RecentFormation(1, "FC 와이즈덕", 10, "12/20 vs 강남", 0L),
            onCreateClick = {},
            onRecentClick = {},
        )
    }
}
