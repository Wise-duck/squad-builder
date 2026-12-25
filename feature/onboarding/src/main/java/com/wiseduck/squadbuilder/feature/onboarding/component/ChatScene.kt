package com.wiseduck.squadbuilder.feature.onboarding.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadMascot
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.onboarding.R

internal const val CHAT_SCENE_STEPS = 3

private val ChatMaxHeight = 400.dp
private val EnterOffset = 14.dp
private const val ENTER_MILLIS = 280
private val MyBubbleShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
private val ReplyBubbleShape =
    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp)

@Composable
internal fun ChatScene(
    step: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .heightIn(max = ChatMaxHeight)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LineupBubble(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.End)
                    .chatEnter(isVisible = step >= 1),
            )
            Reply(
                text = stringResource(R.string.onboarding_chat_reply_player),
                modifier = Modifier.chatEnter(isVisible = step >= 2),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_chat_reply_player_initial),
                    style = SquadBuilderTheme.typography.label13Bold,
                    color = SquadColorTokens.TextSecondary,
                )
            }
            Reply(
                text = stringResource(R.string.onboarding_chat_reply_mascot),
                modifier = Modifier.chatEnter(isVisible = step >= CHAT_SCENE_STEPS),
            ) {
                SquadMascot(height = 28.dp)
            }
        }
    }
}

@Composable
private fun LineupBubble(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(206.dp)
            .background(SquadColorTokens.Surface2, MyBubbleShape)
            .padding(10.dp),
    ) {
        MiniPitch(
            points = SamplePoints,
            numbers = SampleNumbers,
            cornerRadius = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
        Text(
            text = stringResource(R.string.onboarding_chat_lineup_title),
            modifier = Modifier.padding(top = 9.dp),
            style = SquadBuilderTheme.typography.label1SemiBold,
            color = SquadColorTokens.TextPrimary,
        )
        Text(
            text = stringResource(R.string.onboarding_chat_lineup_caption),
            modifier = Modifier.padding(top = 2.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextSecondary,
        )
    }
}

@Composable
private fun Reply(
    text: String,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(SquadColorTokens.Surface2, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            avatar()
        }
        Text(
            text = text,
            modifier = Modifier
                .background(SquadColorTokens.Surface2, ReplyBubbleShape)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            style = SquadBuilderTheme.typography.body2Medium,
            color = SquadColorTokens.TextPrimary,
        )
    }
}

@Composable
private fun Modifier.chatEnter(isVisible: Boolean): Modifier {
    val progress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(ENTER_MILLIS),
        label = "chat-enter",
    )
    return graphicsLayer {
        alpha = progress
        translationY = EnterOffset.toPx() * (1f - progress)
    }
}

@ComponentPreview
@Composable
private fun ChatScenePreview() {
    SquadBuilderTheme {
        ChatScene(step = CHAT_SCENE_STEPS, modifier = Modifier.height(420.dp))
    }
}
