package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IdentityResponse(
    @SerialName("provider")
    val provider: String,
    @SerialName("email")
    val email: String? = null,
)
