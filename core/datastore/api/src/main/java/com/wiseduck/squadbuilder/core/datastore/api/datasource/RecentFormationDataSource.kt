package com.wiseduck.squadbuilder.core.datastore.api.datasource

import com.wiseduck.squadbuilder.core.model.RecentFormation
import kotlinx.coroutines.flow.Flow

interface RecentFormationDataSource {
    /** 기록이 없으면 null. */
    val recentFormation: Flow<RecentFormation?>

    suspend fun setRecentFormation(recentFormation: RecentFormation)

    /** 기록이 [teamId] 팀의 것일 때만 지운다. */
    suspend fun clearIfTeam(teamId: Int)

    /** 기록이 [formationIds] 중 하나일 때만 지운다. */
    suspend fun clearIfFormationIn(formationIds: List<Int>)

    suspend fun clear()
}
