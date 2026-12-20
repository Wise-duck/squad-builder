package com.wiseduck.squadbuilder.core.network.request

import kotlinx.serialization.Serializable

@Serializable
data class PlacementSaveRequest(
    val playerId: Int,
    val quarter: Int,
    val coordX: Int,
    val coordY: Int,
)

@Serializable
data class FormationSaveRequest(
    val teamId: Int,
    val name: String,
    val placements: List<PlacementSaveRequest>,
    val referees: Map<String, String>,
    // 경기 일정 (선택). null이면 서버가 기존 값을 유지한다.
    val matchAt: String? = null,
    val matchPlace: String? = null,
    val opponent: String? = null,
    val clearMatch: Boolean? = null,
)
