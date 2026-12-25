package com.wiseduck.squadbuilder.feature.onboarding

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.data.api.repository.AuthRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.feature.onboarding.component.OnboardingStep
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import com.wiseduck.squadbuilder.feature.screens.OnboardingScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val ONBOARDING_STEPS = OnboardingStep.entries.size

class OnboardingPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : Presenter<OnboardingUiState> {

    @CircuitInject(OnboardingScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): OnboardingPresenter
    }

    @Composable
    override fun present(): OnboardingUiState {
        val scope = rememberCoroutineScope()
        val pagerState =
            rememberPagerState(
                pageCount = { ONBOARDING_STEPS },
            )

        /**
         * 온보딩을 끝내면 로그인 화면으로 보낸다. 처음 쓰는 사람에게 로그인을 한 번 권하고,
         * 로그인 없이 둘러보기도 그 화면에서 고를 수 있다. 이미 로그인돼 있으면 바로 홈으로.
         */
        suspend fun finishOnboarding() {
            userRepository.setOnboardingCompleted(true)
            val isLoggedIn = authRepository.loginState.first() == LoginState.LOGGED_IN
            navigator.resetRoot(if (isLoggedIn) HomeScreen else LoginScreen)
        }

        fun handleEvent(event: OnboardingUiEvent) {
            when (event) {
                is OnboardingUiEvent.OnNextButtonClick -> {
                    if (event.currentPage == ONBOARDING_STEPS - 1) {
                        scope.launch { finishOnboarding() }
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(event.currentPage + 1)
                        }
                    }
                }

                OnboardingUiEvent.OnSkipButtonClick -> {
                    // 건너뛰어도 완료로 저장한다. 저장하지 않으면 다음 실행 때 온보딩이 다시 나온다.
                    scope.launch { finishOnboarding() }
                }
            }
        }

        return OnboardingUiState(
            pagerState = pagerState,
            eventSink = ::handleEvent,
        )
    }
}
