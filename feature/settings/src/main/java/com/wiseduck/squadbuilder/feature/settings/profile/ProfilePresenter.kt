package com.wiseduck.squadbuilder.feature.settings.profile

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
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.common.constants.WebViewUrls
import com.wiseduck.squadbuilder.core.common.di.AdmobBannerId
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.AuthRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.coroutines.launch

class ProfilePresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    @AdmobBannerId private val admobBannerId: String,
) : Presenter<ProfileUiState> {

    @CircuitInject(ProfileScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): ProfilePresenter
    }

    @Composable
    override fun present(): ProfileUiState {
        val scope = rememberCoroutineScope()
        var sideEffect by remember { mutableStateOf<ProfileSideEffect?>(null) }
        var isLoading by remember { mutableStateOf(false) }
        val loginState by authRepository.loginState.collectAsRetainedState(LoginState.NOT_YET)
        val isLoggedIn = loginState == LoginState.LOGGED_IN
        var userName by rememberRetained { mutableStateOf<String?>(null) }
        var isLogoutDialogVisible by remember { mutableStateOf(false) }
        var isWithdrawDialogVisible by remember { mutableStateOf(false) }

        fun handleEvent(event: ProfileUiEvent) {
            when (event) {
                ProfileUiEvent.InitSideEffect -> {
                    sideEffect = null
                }

                is ProfileUiEvent.OnLogoutButtonClick -> {
                    isLogoutDialogVisible = true
                }

                ProfileUiEvent.OnWithDrawButtonClick -> {
                    isWithdrawDialogVisible = true
                }

                ProfileUiEvent.OnDismissDialog -> {
                    isLogoutDialogVisible = false
                    isWithdrawDialogVisible = false
                }

                ProfileUiEvent.OnLoginClick -> {
                    navigator.goTo(LoginScreen)
                }

                ProfileUiEvent.OnLogoutConfirm -> {
                    isLogoutDialogVisible = false
                    isLoading = true
                    scope.launch {
                        authRepository.logout()
                            .onSuccess {
                                isLoading = false
                                userRepository.setUsername("")
                                navigator.resetRoot(HomeScreen, Navigator.StateOptions(clear = true))
                            }
                            .onFailure { exception ->
                                isLoading = false
                                handleException(
                                    exception = exception,
                                    onError = { uiText ->
                                        sideEffect = ProfileSideEffect.ShowToast(uiText)
                                    },
                                )
                                Log.e("ProfilePresenter", "로그아웃 실패: $exception")
                            }
                    }
                }

                ProfileUiEvent.OnWithdrawConfirm -> {
                    isWithdrawDialogVisible = false
                    isLoading = true
                    scope.launch {
                        authRepository.withdraw()
                            .onSuccess {
                                // 로그아웃과 같이 사용자 정보를 지우고 홈으로 보낸다(기존에는 성공해도 화면에 그대로 남았다)
                                isLoading = false
                                userRepository.setUsername("")
                                navigator.resetRoot(HomeScreen, Navigator.StateOptions(clear = true))
                            }
                            .onFailure { exception ->
                                isLoading = false
                                handleException(
                                    exception = exception,
                                    onError = { uiText ->
                                        sideEffect = ProfileSideEffect.ShowToast(uiText)
                                    },
                                )
                                Log.e("ProfilePresenter", "계정 탈퇴 실패: $exception")
                            }
                    }
                }

                is ProfileUiEvent.OnTabSelect -> {
                    navigator.resetRoot(event.screen, Navigator.StateOptions.SaveAndRestore)
                }

                ProfileUiEvent.OnPrivacyPolicyButtonClick -> {
                    val webView = WebViewUrls.PRIVACY_POLICY

                    navigator.goTo(WebViewScreen(url = webView.url, type = WebViewType.PRIVACY_POLICY))
                }
            }
        }

        LaunchedEffect(Unit) {
            try {
                userName = userRepository.getUserName()
            } catch (e: Exception) {
                Log.e("ProfilePresenter", "유저 이름 로드 실패", e)
                userName = "익명"
            }
        }

        return ProfileUiState(
            isLoading = isLoading,
            isLoggedIn = isLoggedIn,
            userName = userName,
            adUnitId = admobBannerId,
            isLogoutDialogVisible = isLogoutDialogVisible,
            isWithdrawDialogVisible = isWithdrawDialogVisible,
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
