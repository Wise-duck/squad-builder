package com.wiseduck.squadbuilder.feature.onboarding.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.onboarding.R
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay

internal enum class OnboardingStep(
    @StringRes val description: Int,
    val sceneSteps: Int,
    val stepMillis: Long,
) {
    BOARD(R.string.onboarding_page_1_description, BoardSceneSteps, 170L),
    QUARTER(R.string.onboarding_page_2_description, QUARTER_COUNT, 380L),
    CHAT(R.string.onboarding_page_3_description, CHAT_SCENE_STEPS, 700L),
}

@Composable
internal fun OnboardingPage(
    page: OnboardingStep,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    val step = rememberSceneStep(page = page, isCurrent = isCurrent)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 22.dp, end = 22.dp, top = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clearAndSetSemantics {},
        ) {
            when (page) {
                OnboardingStep.BOARD -> BoardScene(step = step)
                OnboardingStep.QUARTER -> QuarterScene(step = step)
                OnboardingStep.CHAT -> ChatScene(step = step)
            }
        }
        Text(
            text = stringResource(page.description),
            modifier = Modifier.padding(top = 24.dp, bottom = 22.dp),
            style = SquadBuilderTheme.typography.display27Bold,
            color = SquadColorTokens.TextPrimary,
        )
    }
}

@Composable
private fun rememberSceneStep(page: OnboardingStep, isCurrent: Boolean): Int {
    val isInspection = LocalInspectionMode.current
    var step by remember(page) { mutableIntStateOf(if (isInspection) page.sceneSteps else 0) }

    LaunchedEffect(page, isCurrent) {
        if (!isCurrent) return@LaunchedEffect
        if (currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f) step = page.sceneSteps
        while (step < page.sceneSteps) {
            delay(page.stepMillis)
            step++
        }
    }
    return step
}

@DevicePreview
@Composable
private fun OnboardingPageBoardPreview() {
    SquadBuilderTheme {
        OnboardingPage(page = OnboardingStep.BOARD, isCurrent = true)
    }
}

@DevicePreview
@Composable
private fun OnboardingPageQuarterPreview() {
    SquadBuilderTheme {
        OnboardingPage(page = OnboardingStep.QUARTER, isCurrent = true)
    }
}

@DevicePreview
@Composable
private fun OnboardingPageChatPreview() {
    SquadBuilderTheme {
        OnboardingPage(page = OnboardingStep.CHAT, isCurrent = true)
    }
}
