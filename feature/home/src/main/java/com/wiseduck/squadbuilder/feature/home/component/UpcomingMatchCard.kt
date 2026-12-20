package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.RecentFormation
import com.wiseduck.squadbuilder.feature.home.PLAYERS_PER_QUARTER
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.UpcomingMatch
import com.wiseduck.squadbuilder.feature.home.daysUntil
import com.wiseduck.squadbuilder.feature.home.nextIncompleteQuarter
import kotlinx.collections.immutable.persistentListOf
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * "다가오는 경기" 카드의 빈 상태. 홈 구조는 항상 같게 두고, 경기 일정 기능이 있다는 걸 이 카드로 알린다.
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

/**
 * 다가오는 경기 카드: D-day · 일시 · 상대 · 장소/팀 · 쿼터별 진행 막대 · 다음 할 일 버튼.
 * 버튼은 아직 다 채우지 않은 첫 쿼터로 바로 보내서 "다음에 뭘 해야 하지?"를 없앤다.
 */
@Composable
fun UpcomingMatchCard(
    match: UpcomingMatch,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
) {
    val dateTime = Instant.ofEpochMilli(match.matchAtMillis).atZone(zone)
    val days = daysUntil(match.matchAtMillis, today, zone)
    val counts = match.assignedCounts
    val nextQuarter = counts?.let(::nextIncompleteQuarter)
    val locale = LocalConfiguration.current.locales[0]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (days == 0L) stringResource(R.string.home_upcoming_dday_today) else stringResource(R.string.home_upcoming_dday, days),
                modifier = Modifier
                    .clip(RoundedCornerShape(SquadBuilderTheme.radius.sm))
                    .background(if (days == 0L) MaterialTheme.colorScheme.primary else SquadColorTokens.AccentSoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                style = SquadBuilderTheme.typography.label2SemiBold,
                color = if (days == 0L) Color.White else SquadColorTokens.AccentText,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = DateTimeFormatter.ofPattern(stringResource(R.string.home_upcoming_date_pattern), locale).format(dateTime),
                style = SquadBuilderTheme.typography.label2SemiBold,
                color = SquadColorTokens.TextTertiary,
            )
        }
        Text(
            text = match.opponent?.let { stringResource(R.string.home_upcoming_vs, it) } ?: match.formationName,
            modifier = Modifier.padding(top = 10.dp),
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = listOfNotNull(match.place, match.teamName).joinToString(" · "),
            modifier = Modifier.padding(top = 2.dp),
            style = SquadBuilderTheme.typography.label2Regular,
            color = SquadColorTokens.TextTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (counts != null) {
            Row(
                modifier = Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                counts.forEachIndexed { index, count ->
                    QuarterProgress(quarter = index + 1, count = count, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(
                text = if (nextQuarter != null) {
                    stringResource(R.string.home_upcoming_next_quarter, nextQuarter)
                } else {
                    stringResource(R.string.home_upcoming_open)
                },
                style = SquadBuilderTheme.typography.label1SemiBold,
            )
        }
    }
}

@Composable
private fun QuarterProgress(
    quarter: Int,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val isComplete = count >= PLAYERS_PER_QUARTER
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(SquadColorTokens.Surface3),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(count.coerceAtMost(PLAYERS_PER_QUARTER) / PLAYERS_PER_QUARTER.toFloat())
                    .height(4.dp)
                    .background(if (isComplete) SquadColorTokens.AccentText else MaterialTheme.colorScheme.onSurfaceVariant),
            )
        }
        Text(
            text = stringResource(R.string.home_upcoming_quarter_progress, quarter, count),
            modifier = Modifier.padding(top = 4.dp),
            style = SquadBuilderTheme.typography.caption2Regular,
            color = if (isComplete) SquadColorTokens.AccentText else SquadColorTokens.TextTertiary,
        )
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

private val previewMatch = UpcomingMatch(
    teamId = 1,
    teamName = "FC 와이즈덕",
    formationId = 10,
    formationName = "12/20 vs 강남 유나이티드",
    matchAtMillis = 1_797_721_200_000L,
    place = "탄천 풋살장",
    opponent = "강남 유나이티드",
    assignedCounts = persistentListOf(11, 11, 7, 0),
)

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun UpcomingMatchCardPreview() {
    SquadBuilderTheme {
        UpcomingMatchCard(
            match = previewMatch,
            onClick = {},
            today = LocalDate.of(2026, 12, 17),
            zone = ZoneId.of("Asia/Seoul"),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun UpcomingMatchCardTodayCompletePreview() {
    SquadBuilderTheme {
        UpcomingMatchCard(
            match = previewMatch.copy(opponent = null, place = null, assignedCounts = persistentListOf(11, 11, 11, 11)),
            onClick = {},
            today = LocalDate.of(2026, 12, 20),
            zone = ZoneId.of("Asia/Seoul"),
        )
    }
}
