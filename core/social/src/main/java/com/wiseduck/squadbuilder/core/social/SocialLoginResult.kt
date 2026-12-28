package com.wiseduck.squadbuilder.core.social

import com.wiseduck.squadbuilder.core.common.utils.UiText
import com.wiseduck.squadbuilder.core.model.SocialCredential

sealed interface SocialLoginResult {
    data class Success(val credential: SocialCredential) : SocialLoginResult

    data class Failure(val message: UiText) : SocialLoginResult

    data object Cancelled : SocialLoginResult
}
