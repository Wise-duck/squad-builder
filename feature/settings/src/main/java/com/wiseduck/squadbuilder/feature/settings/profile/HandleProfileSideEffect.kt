package com.wiseduck.squadbuilder.feature.settings.profile

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.skydoves.compose.effects.RememberedEffect
import com.wiseduck.squadbuilder.core.social.requestSocialLogin
import kotlinx.coroutines.launch

@Composable
fun HandleProfileSideEffect(
    state: ProfileUiState,
    eventSink: (ProfileUiEvent) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    RememberedEffect(state.sideEffect) {
        val effect = state.sideEffect ?: return@RememberedEffect

        when (effect) {
            is ProfileSideEffect.ShowToast -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }

            is ProfileSideEffect.LaunchSocialLogin -> scope.launch {
                val result = requestSocialLogin(context, effect.provider, effect.googleWebClientId)
                eventSink(ProfileUiEvent.OnSocialLoginResult(result))
            }
        }

        eventSink(ProfileUiEvent.InitSideEffect)
    }
}
