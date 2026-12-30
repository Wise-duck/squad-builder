package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

/**
 * 최근 공유한 라인업 기록(기기 로컬). 홈의 "최근 공유한 라인업"에 쓴다.
 * 썸네일 좌표를 공유 시점에 같이 저장해서 홈에서 추가 요청 없이 그린다.
 */
@Immutable
data class RecentSharedLineup(
    val teamId: Int,
    val teamName: String,
    val formationId: Int,
    val formationName: String,
    /** 선수가 배정된 쿼터 수. */
    val quarterCount: Int,
    val sharedAtMillis: Long,
    /** 1쿼터(없으면 첫 배정 쿼터) 선수. */
    val players: List<ThumbnailPlayer>,
)
