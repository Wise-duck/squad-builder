package com.wiseduck.squadbuilder.core.network.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MergeAccountsRequest(
    @SerialName("mergeToken")
    val mergeToken: String,
    @SerialName("keepTeamIds")
    val keepTeamIds: List<Int>,
)
