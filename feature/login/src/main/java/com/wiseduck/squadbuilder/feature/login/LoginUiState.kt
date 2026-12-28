package com.wiseduck.squadbuilder.feature.login

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider

data class LoginUiState(
    val isLoading: Boolean = false,
    val eventSink: (LoginUiEvent) -> Unit,
    val sideEffect: LoginSideEffect? = null,
) : CircuitUiState

@Immutable
sealed interface LoginSideEffect {
    data class LaunchSocialLogin(
        val provider: SocialProvider,
        val googleWebClientId: String,
    ) : LoginSideEffect

    data class ShowToast(
        val messge: UiText,
    ) : LoginSideEffect
}

sealed interface LoginUiEvent : CircuitUiEvent {
    data object InitSideEffect : LoginUiEvent

    data class OnSocialLoginButtonClick(
        val provider: SocialProvider,
    ) : LoginUiEvent

    /** 로그인 없이 게스트로 홈에 들어간다. */
    data object OnBrowseAsGuestClick : LoginUiEvent

    data class OnLoginSuccess(
        val credential: SocialCredential,
    ) : LoginUiEvent

    data class OnLoginFailure(
        val message: UiText,
    ) : LoginUiEvent
}
