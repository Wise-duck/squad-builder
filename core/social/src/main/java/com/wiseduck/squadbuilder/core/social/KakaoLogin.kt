package com.wiseduck.squadbuilder.core.social

import android.content.Context
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.AuthError
import com.kakao.sdk.common.model.AuthErrorCause
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import com.wiseduck.squadbuilder.core.common.extensions.isNetworkError
import com.wiseduck.squadbuilder.core.common.extensions.userFriendlyMessage
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

internal suspend fun requestKakaoLogin(context: Context): SocialLoginResult =
    suspendCancellableCoroutine { continuation ->
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (continuation.isActive) {
                continuation.resume(kakaoLoginResult(token, error))
            }
        }

        if (UserApiClient.instance.isKakaoTalkLoginAvailable(context)) {
            UserApiClient.instance.loginWithKakaoTalk(context, callback = callback)
        } else {
            UserApiClient.instance.loginWithKakaoAccount(context, callback = callback)
        }
    }

private fun kakaoLoginResult(token: OAuthToken?, error: Throwable?): SocialLoginResult {
    if (token != null) {
        return SocialLoginResult.Success(SocialCredential(SocialProvider.KAKAO, token.accessToken))
    }
    if (error?.isKakaoCancelled() == true) return SocialLoginResult.Cancelled

    error?.let { logFailure(SocialProvider.KAKAO, it) }
    return SocialLoginResult.Failure(
        if (error?.isNetworkError() == true) {
            error.userFriendlyMessage
        } else {
            UiText.StringResource(R.string.social_login_kakao_failed)
        },
    )
}

private fun Throwable.isKakaoCancelled(): Boolean =
    (this is ClientError && reason == ClientErrorCause.Cancelled) ||
        (this is AuthError && reason == AuthErrorCause.AccessDenied)
