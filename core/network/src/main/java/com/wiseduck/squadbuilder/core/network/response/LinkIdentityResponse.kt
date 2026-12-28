package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LinkIdentityResponse(
    @SerialName("status")
    val status: Status,
    @SerialName("identities")
    val identities: List<IdentityResponse> = emptyList(),
    @SerialName("accountEmail")
    val accountEmail: String? = null,
    @SerialName("maxTeams")
    val maxTeams: Int = 0,
    @SerialName("teams")
    val teams: List<MergeTeamResponse> = emptyList(),
) {
    @Serializable
    enum class Status {
        LINKED,
        MERGE_REQUIRED,
    }
}

@Serializable
data class MergeTeamResponse(
    @SerialName("teamId")
    val teamId: Int,
    @SerialName("name")
    val name: String,
    @SerialName("currentAccount")
    val currentAccount: Boolean,
)
