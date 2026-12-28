package com.wiseduck.squadbuilder.feature.settings.profile

import androidx.annotation.StringRes
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.feature.settings.R

@get:StringRes
internal val SocialProvider.label: Int
    get() = when (this) {
        SocialProvider.KAKAO -> R.string.social_kakao
        SocialProvider.GOOGLE -> R.string.social_google
    }

@get:StringRes
internal val SocialProvider.accountLabel: Int
    get() = when (this) {
        SocialProvider.KAKAO -> R.string.social_kakao_account
        SocialProvider.GOOGLE -> R.string.social_google_account
    }

@get:StringRes
internal val SocialProvider.loginTypeLabel: Int
    get() = when (this) {
        SocialProvider.KAKAO -> R.string.profile_login_type
        SocialProvider.GOOGLE -> R.string.profile_login_type_google
    }

@get:StringRes
internal val SocialProvider.linkDescription: Int
    get() = when (this) {
        SocialProvider.KAKAO -> R.string.profile_link_description_kakao
        SocialProvider.GOOGLE -> R.string.profile_link_description_google
    }

@get:StringRes
internal val SocialProvider.linkedMessage: Int
    get() = when (this) {
        SocialProvider.KAKAO -> R.string.profile_linked_kakao
        SocialProvider.GOOGLE -> R.string.profile_linked_google
    }
