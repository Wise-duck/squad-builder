package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.wiseduck.squadbuilder.feature.home.Elapsed
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.elapsedSince

/**
 * 마지막으로 연 포메이션을 바로 이어서 여는 카드.
 * 경기 전날·당일에 같은 라인업을 여러 번 고치는 흐름에서 홈 → 팀 → 포메이션 → 목록 4단계를 한 번으로 줄인다.
 */
@Composable
fun ContinueFormationCard(
    recentFormation: RecentFormation,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val elapsed = when (val e = elapsedSince(recentFormation.updatedAtMillis, nowMillis)) {
        Elapsed.JustNow -> stringResource(R.string.home_elapsed_just_now)
        is Elapsed.Minutes -> stringResource(R.string.home_elapsed_minutes, e.value)
        is Elapsed.Hours -> stringResource(R.string.home_elapsed_hours, e.value)
        is Elapsed.Days -> stringResource(R.string.home_elapsed_days, e.value)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SquadBuilderTheme.spacing.screenX)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(SquadColorTokens.Surface1)
            .padding(16.dp),
    ) {
        Text(
            text = recentFormation.teamName,
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.AccentText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = recentFormation.formationName,
            style = SquadBuilderTheme.typography.headline19Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = elapsed,
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextTertiary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(text = stringResource(R.string.home_continue_button), style = SquadBuilderTheme.typography.label14Bold)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ContinueFormationCardPreview() {
    SquadBuilderTheme {
        ContinueFormationCard(
            recentFormation = RecentFormation(1, "FC 와이즈덕", 10, "12/20 vs 강남 유나이티드", 0L),
            nowMillis = 3 * 60 * 60_000L,
            onClick = {},
        )
    }
}
