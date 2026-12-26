package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FormationPageResponse(
    @SerialName("content")
    val content: List<FormationListItemResponse>,
    @SerialName("hasNext")
    val hasNext: Boolean,
    @SerialName("totalCount")
    val totalCount: Int,
)
