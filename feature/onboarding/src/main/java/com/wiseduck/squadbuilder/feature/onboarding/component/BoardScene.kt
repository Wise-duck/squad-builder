package com.wiseduck.squadbuilder.feature.onboarding.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.PlayerChip
import com.wiseduck.squadbuilder.core.ui.component.PlayerChipHeight
import com.wiseduck.squadbuilder.core.ui.component.PlayerChipWidth
import com.wiseduck.squadbuilder.core.ui.component.SoccerField
import com.wiseduck.squadbuilder.feature.onboarding.R

private val DesignPitchHeight = 400.dp
private const val MIN_CHIP_SCALE = 0.8f
private const val ENTER_SCALE = 0.6f

private val FillOrder = listOf(9, 10, 5, 6, 7, 8, 1, 2, 3, 4, 0)

internal val BoardSceneSteps = FillOrder.size

@Composable
internal fun BoardScene(
    step: Int,
    modifier: Modifier = Modifier,
) {
    val names = stringArrayResource(R.array.onboarding_sample_players)

    SoccerField(modifier = modifier.fillMaxSize(), aspectRatio = null) {
        val chipScale = (maxHeight / DesignPitchHeight).coerceIn(MIN_CHIP_SCALE, 1f)
        SamplePlayers.forEachIndexed { index, player ->
            BoardSlot(
                player = player,
                name = names[index],
                isFilled = FillOrder.indexOf(index) < step,
                modifier = Modifier
                    .offset(
                        x = maxWidth * player.point.x - PlayerChipWidth / 2,
                        y = maxHeight * player.point.y - PlayerChipHeight / 2,
                    )
                    .graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                    },
            )
        }
    }
}

@Composable
private fun BoardSlot(
    player: SamplePlayer,
    name: String,
    isFilled: Boolean,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = if (isFilled) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "board-slot",
    )

    Box(modifier = modifier.size(width = PlayerChipWidth, height = PlayerChipHeight)) {
        PlayerChip(
            position = player.position,
            number = null,
            name = "",
            modifier = Modifier.graphicsLayer { alpha = (1f - progress).coerceIn(0f, 1f) },
        )
        PlayerChip(
            position = player.position,
            number = player.number,
            name = name,
            playedQuarters = player.quarters,
            modifier = Modifier.graphicsLayer {
                alpha = progress.coerceIn(0f, 1f)
                val scale = ENTER_SCALE + (1f - ENTER_SCALE) * progress
                scaleX = scale
                scaleY = scale
            },
        )
    }
}

@ComponentPreview
@Composable
private fun BoardScenePreview() {
    SquadBuilderTheme {
        BoardScene(step = 5, modifier = Modifier.height(420.dp))
    }
}
