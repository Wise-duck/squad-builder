package com.wiseduck.squadbuilder.core.network.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LinkIdentityRequest(
    @SerialName("provider")
    val provider: String,
    @SerialName("accessToken")
    val accessToken: String? = null,
    @SerialName("idToken")
    val idToken: String? = null,
    @SerialName("keepTeamIds")
    val keepTeamIds: List<Int>? = null,
    @SerialName("deleteTeamIds")
    val deleteTeamIds: List<Int>? = null,
)
