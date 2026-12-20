package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.Serializable

@Serializable
data class FormationDetailResponse(
    val formationId: Int,
    val name: String,
    val createdAt: String,
    val teamId: Int,
    val teamName: String,
    val placements: List<PlacementResponse>,
    val referees: Map<String, String>,
    // 경기 일정 (배포 전 서버는 내려주지 않으므로 기본값을 둔다)
    val matchAt: String? = null,
    val matchPlace: String? = null,
    val opponent: String? = null,
)
