package com.wiseduck.squadbuilder.core.model

data class SocialCredential(
    val provider: SocialProvider,
    val token: String,
) {
    override fun toString(): String = "SocialCredential(provider=$provider)"
}
