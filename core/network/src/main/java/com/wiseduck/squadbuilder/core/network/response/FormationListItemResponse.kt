package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FormationListItemResponse(
    @SerialName("formationId")
    val formationId: Int,
    @SerialName("name")
    val name: String,
    @SerialName("createdAt")
    val createdAt: String,
    @SerialName("thumbnail")
    val thumbnail: List<FormationThumbnailPointResponse> = emptyList(),
    @SerialName("matchAt")
    val matchAt: String? = null,
    @SerialName("matchPlace")
    val matchPlace: String? = null,
    @SerialName("opponent")
    val opponent: String? = null,
)

@Serializable
data class FormationThumbnailPointResponse(
    @SerialName("coordX")
    val coordX: Int,
    @SerialName("coordY")
    val coordY: Int,
)
