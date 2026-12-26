package com.wiseduck.squadbuilder.core.datastore.api.datasource

import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import kotlinx.coroutines.flow.Flow

interface RecentShareDataSource {
    /** 최근 공유 순. */
    val recentShares: Flow<List<RecentSharedLineup>>

    /** 맨 앞에 추가한다. 같은 포메이션이 있으면 기존 기록을 지우고, [maxSize]개까지만 남긴다. */
    suspend fun add(item: RecentSharedLineup, maxSize: Int)

    suspend fun removeTeam(teamId: Int)

    suspend fun removeFormations(formationIds: List<Int>)

    suspend fun clear()
}
