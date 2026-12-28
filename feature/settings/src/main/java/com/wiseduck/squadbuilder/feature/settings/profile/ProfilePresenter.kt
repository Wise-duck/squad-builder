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
import com.wiseduck.squadbuilder.core.common.di.GoogleWebClientId
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.common.utils.handleException
import com.wiseduck.squadbuilder.core.data.api.repository.AuthRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.social.SocialLoginResult
import com.wiseduck.squadbuilder.feature.screens.HomeScreen
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

class ProfilePresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    @AdmobBannerId private val admobBannerId: String,
    @GoogleWebClientId private val googleWebClientId: String,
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
        val loginProvider by userRepository.loginProvider.collectAsRetainedState(SocialProvider.KAKAO)
        var linkedAccounts by rememberRetained { mutableStateOf<ImmutableList<LinkedAccount>?>(null) }
        var linkCredential by rememberRetained { mutableStateOf<SocialCredential?>(null) }
        var merge by rememberRetained { mutableStateOf<AccountMergeState?>(null) }
        var isLogoutDialogVisible by remember { mutableStateOf(false) }
        var isWithdrawDialogVisible by remember { mutableStateOf(false) }

        fun linkAccount(credential: SocialCredential, choice: MergeChoice? = null) {
            if (isLoading) return
            isLoading = true
            scope.launch {
                authRepository.linkAccount(credential, choice)
                    .onSuccess { result ->
                        when (result) {
                            is AccountLinkResult.Linked -> {
                                linkedAccounts = result.accounts.toImmutableList()
                                linkCredential = null
                                merge = null
                                sideEffect = ProfileSideEffect.ShowToast(
                                    UiText.StringResource(credential.provider.linkedMessage),
                                )
                            }

                            is AccountLinkResult.MergeRequired -> {
                                linkCredential = credential
                                merge = result.toMergeState(credential.provider)
                            }
                        }
                    }
                    .onFailure { exception ->
                        Log.e("ProfilePresenter", "계정 연결 실패", exception)
                        handleException(
                            exception = exception,
                            onError = { uiText -> sideEffect = ProfileSideEffect.ShowToast(uiText) },
                        )
                    }
                isLoading = false
            }
        }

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

                is ProfileUiEvent.OnLinkAccountClick -> {
                    sideEffect = ProfileSideEffect.LaunchSocialLogin(event.provider, googleWebClientId)
                }

                is ProfileUiEvent.OnSocialLoginResult -> when (val result = event.result) {
                    is SocialLoginResult.Success -> linkAccount(result.credential)
                    is SocialLoginResult.Failure -> sideEffect = ProfileSideEffect.ShowToast(result.message)
                    SocialLoginResult.Cancelled -> Unit
                }

                is ProfileUiEvent.OnMergeTeamClick -> {
                    merge = merge?.toggle(event.teamId)
                }

                ProfileUiEvent.OnMergeConfirm -> {
                    val credential = linkCredential
                    val choice = merge?.toChoice()
                    if (credential != null && choice != null) linkAccount(credential, choice)
                }

                ProfileUiEvent.OnMergeCancel -> if (!isLoading) {
                    linkCredential = null
                    merge = null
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

        LaunchedEffect(isLoggedIn) {
            if (isLoggedIn) {
                authRepository.getLinkedAccounts()
                    .onSuccess { linkedAccounts = it.toImmutableList() }
                    .onFailure { Log.e("ProfilePresenter", "연결된 계정 로드 실패", it) }
            }
        }

        return ProfileUiState(
            isLoading = isLoading,
            isLoggedIn = isLoggedIn,
            userName = userName,
            loginProvider = loginProvider,
            linkedAccounts = linkedAccounts,
            merge = merge,
            adUnitId = admobBannerId,
            isLogoutDialogVisible = isLogoutDialogVisible,
            isWithdrawDialogVisible = isWithdrawDialogVisible,
            sideEffect = sideEffect,
            eventSink = ::handleEvent,
        )
    }
}
