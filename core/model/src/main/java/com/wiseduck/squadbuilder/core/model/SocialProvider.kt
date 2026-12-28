package com.wiseduck.squadbuilder.core.model

enum class SocialProvider(val key: String) {
    KAKAO("kakao"),
    GOOGLE("google"),
    ;

    companion object {
        fun fromKey(key: String): SocialProvider? = entries.find { it.key == key }
    }
}
