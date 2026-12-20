package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class PlacementSaveModel(
    val playerId: Int,
    val quarter: Int,
    val coordX: Int,
    val coordY: Int,
)

@Immutable
data class FormationSaveModel(
    val teamId: Int,
    val name: String,
    val placements: List<PlacementSaveModel>,
    val referees: Map<String, String>,
    /** null이면 경기 정보를 보내지 않는다(서버는 기존 값을 유지). */
    val matchInfo: MatchInfo? = null,
    /** true면 서버에서 경기 정보를 모두 지운다. */
    val clearMatch: Boolean = false,
)
