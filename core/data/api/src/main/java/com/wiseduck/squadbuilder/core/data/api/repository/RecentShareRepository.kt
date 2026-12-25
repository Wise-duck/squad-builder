package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import kotlinx.coroutines.flow.Flow

/**
 * 최근 공유한 라인업 기록(기기 로컬). 팀·포메이션 삭제와 로그아웃·탈퇴 때는
 * 각 Repository가 정리하므로 화면 코드는 기록만 하면 된다.
 */
interface RecentShareRepository {
    val recentShares: Flow<List<RecentSharedLineup>>

    suspend fun record(item: RecentSharedLineup)
}
