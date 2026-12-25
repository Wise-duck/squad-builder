package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

/**
 * 마지막으로 불러오거나 저장한 포메이션. 홈의 "이어서 짜기" 카드에 쓴다.
 * 서버에 저장된 포메이션만 기록하므로 [formationId]로 다시 불러올 수 있다.
 */
@Immutable
data class RecentFormation(
    val teamId: Int,
    val teamName: String,
    val formationId: Int,
    val formationName: String,
    val updatedAtMillis: Long,
)
