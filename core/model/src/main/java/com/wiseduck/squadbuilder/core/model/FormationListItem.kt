package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class FormationListItem(
    val formationId: Int,
    val name: String,
    val createdAt: String,
    /** 1쿼터 선수 위치(0~1). 서버가 썸네일을 내려주지 않으면 빈 목록이다. */
    val thumbnail: List<PitchPoint> = emptyList(),
    val matchInfo: MatchInfo? = null,
)

/** 피치 위 상대 좌표. x는 왼쪽→오른쪽, y는 상대 골문→우리 골문 방향으로 0~1. */
@Immutable
data class PitchPoint(
    val x: Float,
    val y: Float,
)
