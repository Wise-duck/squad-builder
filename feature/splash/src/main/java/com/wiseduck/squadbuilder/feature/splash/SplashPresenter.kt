package com.wiseduck.squadbuilder.feature.splash

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.collectAsRetainedState
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.model.OnboardingState
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.OnboardingScreen
import com.wiseduck.squadbuilder.feature.screens.SplashScreen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashPresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val userRepository: UserRepository,
) : Presenter<SplashUiState> {

    @CircuitInject(SplashScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): SplashPresenter
    }

    @Composable
    override fun present(): SplashUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<SplashSideEffect?>(null) }
        val onboardingState by userRepository.onboardingState.collectAsRetainedState(OnboardingState.NOT_YET)
        var isUpdateDialogVisible by remember { mutableStateOf(false) }
        var isUpdateCheckFailedDialogVisible by remember { mutableStateOf(false) }

        fun goToNextScreen() {
            when (onboardingState) {
                OnboardingState.NOT_YET -> {
                    navigator.resetRoot(OnboardingScreen)
                }

                OnboardingState.COMPLETED -> {
                    navigator.resetRoot(HomeScreen)
                }
            }
        }

        fun checkUpdate() {
            scope.launch {
                remoteConfigRepository.shouldUpdate()
                    .onSuccess {
                        if (it) {
                            isUpdateDialogVisible = true
                        } else {
                            goToNextScreen()
                        }
                    }
                    .onFailure {
                        // 최소 버전을 확인하지 못한 채 들어가면 강제 업데이트가 우회되므로, 성공할 때까지 진입을 막는다
                        Log.e("REMOTE_CONFIG", "업데이트 여부 확인 실패: $it")
                        isUpdateCheckFailedDialogVisible = true
                    }
            }
        }

        fun handleEvent(event: SplashUiEvent) {
            when (event) {
                SplashUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                SplashUiEvent.OnCloseDialogButtonClick -> {
                    isUpdateDialogVisible = false
                }

                SplashUiEvent.OnUpdateButtonClick -> {
                    sideEffect = SplashSideEffect.OnUpdateClick
                }

                SplashUiEvent.OnRetryUpdateCheckClick -> {
                    isUpdateCheckFailedDialogVisible = false
                    checkUpdate()
                }
            }
        }

        LaunchedEffect(Unit) {
            delay(1000L)
            checkUpdate()
        }

        return SplashUiState(
            isUpdateDialogVisible = isUpdateDialogVisible,
            isUpdateCheckFailedDialogVisible = isUpdateCheckFailedDialogVisible,
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
