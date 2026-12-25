package com.wiseduck.squadbuilder.feature.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.PageDots
import com.wiseduck.squadbuilder.feature.onboarding.component.OnboardingPage
import com.wiseduck.squadbuilder.feature.onboarding.component.OnboardingStep
import com.wiseduck.squadbuilder.feature.screens.OnboardingScreen
import dagger.hilt.android.components.ActivityRetainedComponent

@CircuitInject(OnboardingScreen::class, ActivityRetainedComponent::class)
@Composable
fun OnboardingUi(
    modifier: Modifier = Modifier,
    state: OnboardingUiState,
) {
    val currentPage = state.pagerState.currentPage
    val isLastPage = currentPage == ONBOARDING_STEPS - 1

    SquadBuilderScaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            SkipBar(
                isSkipVisible = !isLastPage,
                onSkipClick = { state.eventSink(OnboardingUiEvent.OnSkipButtonClick) },
            )
            HorizontalPager(
                state = state.pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                OnboardingPage(
                    page = OnboardingStep.entries[page],
                    isCurrent = page == currentPage,
                )
            }
            PageDots(
                pageCount = ONBOARDING_STEPS,
                currentPage = currentPage,
                description = stringResource(R.string.onboarding_page_indicator, currentPage + 1, ONBOARDING_STEPS),
                modifier = Modifier.padding(horizontal = 22.dp),
            )
            Button(
                onClick = { state.eventSink(OnboardingUiEvent.OnNextButtonClick(currentPage)) },
                modifier = Modifier
                    .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                colors = ButtonDefaults.buttonColors(containerColor = SquadColorTokens.Accent, contentColor = Color.White),
            ) {
                Text(
                    text = stringResource(if (isLastPage) R.string.onboarding_start_button else R.string.onboarding_next_button),
                    style = SquadBuilderTheme.typography.body15Bold,
                )
            }
        }
    }
}

@Composable
private fun SkipBar(isSkipVisible: Boolean, onSkipClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        if (isSkipVisible) {
            TextButton(onClick = onSkipClick) {
                Text(
                    text = stringResource(R.string.onboarding_skip_button),
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextSecondary,
                )
            }
        }
    }
}

@DevicePreview
@Composable
private fun OnboardingUiPreview() {
    SquadBuilderTheme {
        OnboardingUi(
            state = OnboardingUiState(
                pagerState = rememberPagerState { ONBOARDING_STEPS },
                eventSink = {},
            ),
        )
    }
}

@DevicePreview
@Composable
private fun OnboardingUiLastPagePreview() {
    SquadBuilderTheme {
        OnboardingUi(
            state = OnboardingUiState(
                pagerState = rememberPagerState(initialPage = ONBOARDING_STEPS - 1) { ONBOARDING_STEPS },
                eventSink = {},
            ),
        )
    }
}
