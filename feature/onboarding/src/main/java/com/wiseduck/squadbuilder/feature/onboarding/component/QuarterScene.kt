package com.wiseduck.squadbuilder.feature.onboarding.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.onboarding.R

private val ListMaxHeight = 394.dp
private val CellWidth = 30.dp
private val CellShape = RoundedCornerShape(7.dp)
private const val CELL_HEIGHT_RATIO = 0.65f
private const val CELL_ENTER_SCALE = 0.5f
private const val CELL_ENTER_MILLIS = 250
private val ListedPlayers = 1..8

@Composable
internal fun QuarterScene(
    step: Int,
    modifier: Modifier = Modifier,
) {
    val names = stringArrayResource(R.array.onboarding_sample_players)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .heightIn(max = ListMaxHeight)
                .fillMaxSize()
                .background(SquadColorTokens.Surface1, RoundedCornerShape(18.dp))
                .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 10.dp),
        ) {
            QuarterHeader()
            ListedPlayers.forEach { index ->
                QuarterRow(
                    player = SamplePlayers[index],
                    name = names[index],
                    filledQuarters = step,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuarterHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        for (quarter in 1..QUARTER_COUNT) {
            Text(
                text = "${quarter}Q",
                modifier = Modifier.width(CellWidth),
                style = SquadBuilderTheme.typography.caption1Regular,
                color = SquadColorTokens.TextTertiary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun QuarterRow(
    player: SamplePlayer,
    name: String,
    filledQuarters: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = player.number,
            modifier = Modifier.width(24.dp),
            style = SquadBuilderTheme.typography.numberBold,
            color = SquadColorTokens.TextSecondary,
            maxLines = 1,
        )
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.body15SemiBold,
            color = SquadColorTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        for (quarter in 1..QUARTER_COUNT) {
            QuarterCell(isOn = quarter in player.quarters && quarter <= filledQuarters)
        }
    }
}

@Composable
private fun QuarterCell(isOn: Boolean) {
    val progress by animateFloatAsState(
        targetValue = if (isOn) 1f else 0f,
        animationSpec = tween(CELL_ENTER_MILLIS),
        label = "quarter-cell",
    )

    Box(
        modifier = Modifier
            .width(CellWidth)
            .fillMaxHeight(CELL_HEIGHT_RATIO)
            .background(SquadColorTokens.Surface2, CellShape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = progress
                    val scale = CELL_ENTER_SCALE + (1f - CELL_ENTER_SCALE) * progress
                    scaleX = scale
                    scaleY = scale
                }
                .background(SquadColorTokens.Accent, CellShape),
        )
    }
}

@ComponentPreview
@Composable
private fun QuarterScenePreview() {
    SquadBuilderTheme {
        QuarterScene(step = QUARTER_COUNT, modifier = Modifier.height(420.dp))
    }
}
