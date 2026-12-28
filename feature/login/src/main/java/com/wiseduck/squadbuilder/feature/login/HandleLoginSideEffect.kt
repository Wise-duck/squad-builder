package com.wiseduck.squadbuilder.feature.login

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.wiseduck.squadbuilder.core.social.SocialLoginResult
import com.wiseduck.squadbuilder.core.social.requestSocialLogin
import kotlinx.coroutines.launch

@Composable
fun HandleLoginSideEffect(
    state: LoginUiState,
    eventSink: (LoginUiEvent) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.sideEffect) {
        val effect = state.sideEffect ?: return@LaunchedEffect

        when (effect) {
            is LoginSideEffect.LaunchSocialLogin -> scope.launch {
                when (val result = requestSocialLogin(context, effect.provider, effect.googleWebClientId)) {
                    is SocialLoginResult.Success -> eventSink(LoginUiEvent.OnLoginSuccess(result.credential))
                    is SocialLoginResult.Failure -> eventSink(LoginUiEvent.OnLoginFailure(result.message))
                    SocialLoginResult.Cancelled -> Unit
                }
            }

            is LoginSideEffect.ShowToast -> {
                Toast.makeText(context, effect.messge.asString(context), Toast.LENGTH_SHORT).show()
            }
        }

        eventSink(LoginUiEvent.InitSideEffect)
    }
}
