package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.data.api.repository.RecentFormationRepository
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentFormationDataSource
import com.wiseduck.squadbuilder.core.model.RecentFormation
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class RecentFormationRepositoryImpl @Inject constructor(
    private val dataSource: RecentFormationDataSource,
) : RecentFormationRepository {
    override val recentFormation: Flow<RecentFormation?> = dataSource.recentFormation

    override suspend fun record(
        teamId: Int,
        teamName: String,
        formationId: Int,
        formationName: String,
    ) {
        dataSource.setRecentFormation(
            RecentFormation(
                teamId = teamId,
                teamName = teamName,
                formationId = formationId,
                formationName = formationName,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }
}
