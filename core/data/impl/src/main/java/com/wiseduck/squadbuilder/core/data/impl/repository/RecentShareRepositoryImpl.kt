package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.data.api.repository.RecentShareRepository
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentShareDataSource
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class RecentShareRepositoryImpl @Inject constructor(
    private val dataSource: RecentShareDataSource,
) : RecentShareRepository {
    override val recentShares: Flow<List<RecentSharedLineup>> = dataSource.recentShares

    override suspend fun record(item: RecentSharedLineup) {
        dataSource.add(item, maxSize = MAX_RECENT_SHARES)
    }

    private companion object {
        /** 홈 가로 목록에 보여줄 최대 개수. */
        const val MAX_RECENT_SHARES = 6
    }
}
