package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MergeRequiredResponse(
    @SerialName("mergeToken")
    val mergeToken: String,
    @SerialName("otherEmail")
    val otherEmail: String? = null,
    @SerialName("maxTeams")
    val maxTeams: Int,
    @SerialName("myTeams")
    val myTeams: List<MergeTeamResponse>,
    @SerialName("otherTeams")
    val otherTeams: List<MergeTeamResponse>,
)

@Serializable
data class MergeTeamResponse(
    @SerialName("teamId")
    val teamId: Int,
    @SerialName("name")
    val name: String,
)
