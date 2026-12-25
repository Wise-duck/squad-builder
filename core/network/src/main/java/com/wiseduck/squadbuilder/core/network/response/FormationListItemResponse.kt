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
    // 서버 썸네일 필드. 배포 전 서버는 내려주지 않으므로 기본값을 둔다.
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
