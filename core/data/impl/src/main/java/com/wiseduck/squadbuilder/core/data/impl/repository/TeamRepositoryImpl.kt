package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.common.utils.suspendRunCatching
import com.wiseduck.squadbuilder.core.data.api.repository.TeamRepository
import com.wiseduck.squadbuilder.core.data.impl.mapper.toModel
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentFormationDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentShareDataSource
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.network.request.TeamCreationRequest
import com.wiseduck.squadbuilder.core.network.service.SquadBuilderService
import javax.inject.Inject

internal class TeamRepositoryImpl @Inject constructor(
    private val service: SquadBuilderService,
    private val recentFormationDataSource: RecentFormationDataSource,
    private val recentShareDataSource: RecentShareDataSource,
) : TeamRepository {

    override suspend fun createTeam(name: String): Result<Team> = suspendRunCatching {
        service.createTeam(
            request = TeamCreationRequest(name),
        ).toModel()
    }

    override suspend fun getTeams(): Result<List<Team>> = suspendRunCatching {
        service.getTeams().map { it.toModel() }
    }

    override suspend fun deleteTeam(teamId: Int): Result<Unit> = suspendRunCatching {
        service.deleteTeam(teamId)
        recentFormationDataSource.clearIfTeam(teamId)
        recentShareDataSource.removeTeam(teamId)
    }
}
