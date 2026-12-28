package com.wiseduck.squadbuilder.core.social

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider

internal suspend fun requestGoogleLogin(context: Context, webClientId: String): SocialLoginResult {
    if (webClientId.isBlank()) {
        return googleLoginFailure(IllegalStateException("GOOGLE_WEB_CLIENT_ID is empty"))
    }

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
        .build()

    return try {
        val credential = CredentialManager.create(context).getCredential(context, request).credential
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        SocialLoginResult.Success(SocialCredential(SocialProvider.GOOGLE, idToken))
    } catch (e: GetCredentialCancellationException) {
        logFailure(SocialProvider.GOOGLE, e)
        SocialLoginResult.Cancelled
    } catch (e: GetCredentialException) {
        googleLoginFailure(e)
    } catch (e: GoogleIdTokenParsingException) {
        googleLoginFailure(e)
    }
}

private fun googleLoginFailure(cause: Throwable): SocialLoginResult {
    logFailure(SocialProvider.GOOGLE, cause)
    return SocialLoginResult.Failure(UiText.StringResource(R.string.social_login_google_failed))
}
