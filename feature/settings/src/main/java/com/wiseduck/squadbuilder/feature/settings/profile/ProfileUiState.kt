package com.wiseduck.squadbuilder.feature.settings.profile

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.Screen
import com.wiseduck.squadbuilder.core.common.utils.UiText

data class ProfileUiState(
    val isLoading: Boolean,
    val isLoggedIn: Boolean = false,
    val userName: String? = null,
    val adUnitId: String = "",
    val isLogoutDialogVisible: Boolean = false,
    val isWithdrawDialogVisible: Boolean = false,
    val sideEffect: ProfileSideEffect? = null,
    val eventSink: (ProfileUiEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ProfileSideEffect {
    data class ShowToast(
        val message: UiText,
    ) : ProfileSideEffect
}

sealed interface ProfileUiEvent : CircuitUiEvent {
    data object InitSideEffect : ProfileUiEvent

    /** 확인 다이얼로그를 띄운다. 실제 로그아웃은 [OnLogoutConfirm]. */
    data object OnLogoutButtonClick : ProfileUiEvent

    data object OnLogoutConfirm : ProfileUiEvent

    /** 확인 다이얼로그를 띄운다. 실제 탈퇴는 [OnWithdrawConfirm]. */
    data object OnWithDrawButtonClick : ProfileUiEvent

    data object OnWithdrawConfirm : ProfileUiEvent

    data object OnDismissDialog : ProfileUiEvent

    /** 게스트일 때 로그인 화면으로. */
    data object OnLoginClick : ProfileUiEvent

    data class OnTabSelect(
        val screen: Screen,
    ) : ProfileUiEvent

    data object OnPrivacyPolicyButtonClick : ProfileUiEvent
}
