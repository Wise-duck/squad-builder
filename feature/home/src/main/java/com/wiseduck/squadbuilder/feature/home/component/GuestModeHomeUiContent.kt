package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadMascot
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.feature.home.PLAYERS_PER_QUARTER
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.TeamSummary
import com.wiseduck.squadbuilder.feature.home.UpcomingMatch
import kotlinx.collections.immutable.persistentListOf
import java.time.LocalDate
import java.time.ZoneId

private const val SAMPLE_CARD_ALPHA = 0.75f
private const val SAMPLE_TITLE_ALPHA = 0.55f
private const val SAMPLE_KICKOFF_HOUR = 8

@Composable
fun GuestModeHomeUiContent(
    adUnitId: String,
    showMatch: Boolean,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            GuestIntro(onLoginClick = onLoginClick)
            GuestSample(showMatch = showMatch)
        }

        AdBanner(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SquadBuilderTheme.spacing.spacing4),
            adUnitId = adUnitId,
        )
    }
}

@Composable
private fun GuestIntro(onLoginClick: () -> Unit) {
    Column(modifier = Modifier.padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 20.dp)) {
        Text(
            text = stringResource(R.string.guest_home_title),
            style = SquadBuilderTheme.typography.title2SemiBold.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.guest_home_description),
            modifier = Modifier.padding(top = 8.dp),
            style = SquadBuilderTheme.typography.label1Medium,
            color = SquadColorTokens.TextSecondary,
        )
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(text = stringResource(R.string.login_text_button), style = SquadBuilderTheme.typography.body15Bold)
        }
    }
}

@Composable
private fun GuestSample(showMatch: Boolean) {
    val screenX = SquadBuilderTheme.spacing.screenX
    val teamName = stringResource(R.string.guest_sample_team)
    val sampleDay = remember { LocalDate.now().plusDays(1) }

    Column(modifier = Modifier.clearAndSetSemantics {}) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = screenX, end = 38.dp, top = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.guest_sample_label),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp),
                style = SquadBuilderTheme.typography.label2SemiBold,
                color = SquadColorTokens.TextTertiary,
            )
            SquadMascot(
                height = 88.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = 4.dp),
            )
        }
        if (showMatch) {
            UpcomingMatchCard(
                match = UpcomingMatch(
                    teamId = 0,
                    teamName = teamName,
                    formationId = 0,
                    formationName = "",
                    matchAtMillis = sampleDay.atTime(SAMPLE_KICKOFF_HOUR, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                    place = stringResource(R.string.guest_sample_place),
                    opponent = stringResource(R.string.guest_sample_opponent),
                    assignedCounts = persistentListOf(PLAYERS_PER_QUARTER, PLAYERS_PER_QUARTER, PLAYERS_PER_QUARTER, 0),
                ),
                onClick = null,
                modifier = Modifier.alpha(SAMPLE_CARD_ALPHA),
            )
        }
        Text(
            text = stringResource(R.string.home_team_section_title),
            modifier = Modifier
                .alpha(SAMPLE_TITLE_ALPHA)
                .padding(start = screenX, end = screenX, top = 26.dp, bottom = 8.dp),
            style = SquadBuilderTheme.typography.title16Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TeamRow(
            team = Team(teamId = 0, name = teamName, createdAt = ""),
            summary = TeamSummary(playerCount = 14, lineupCount = 5, latestFormationAt = null),
            onClick = null,
            modifier = Modifier.fadeToBottom(),
        )
    }
}

private fun Modifier.fadeToBottom(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)),
            blendMode = BlendMode.DstIn,
        )
    }

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun GuestModeHomeUiContentPreview() {
    SquadBuilderTheme {
        GuestModeHomeUiContent(adUnitId = "", showMatch = true, onLoginClick = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun GuestModeHomeUiContentWithoutMatchPreview() {
    SquadBuilderTheme {
        GuestModeHomeUiContent(adUnitId = "", showMatch = false, onLoginClick = {})
    }
}
