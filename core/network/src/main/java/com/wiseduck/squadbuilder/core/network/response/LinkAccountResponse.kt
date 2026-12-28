package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LinkAccountResponse(
    @SerialName("identities")
    val identities: List<IdentityResponse>,
)
