package com.wiseduck.squadbuilder.core.social

import android.content.Context
import android.util.Log
import com.wiseduck.squadbuilder.core.model.SocialProvider

internal const val TAG = "SocialLogin"

suspend fun requestSocialLogin(
    context: Context,
    provider: SocialProvider,
    googleWebClientId: String,
): SocialLoginResult = when (provider) {
    SocialProvider.KAKAO -> requestKakaoLogin(context)
    SocialProvider.GOOGLE -> requestGoogleLogin(context, googleWebClientId)
}

internal fun logFailure(provider: SocialProvider, cause: Throwable) {
    Log.e(TAG, "$provider login failed", cause)
}
