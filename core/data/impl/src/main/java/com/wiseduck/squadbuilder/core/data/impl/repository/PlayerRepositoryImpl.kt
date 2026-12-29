package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.common.utils.suspendRunCatching
import com.wiseduck.squadbuilder.core.data.api.repository.PlayerRepository
import com.wiseduck.squadbuilder.core.data.impl.mapper.toModel
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.core.network.request.TeamPlayerCreationRequest
import com.wiseduck.squadbuilder.core.network.request.TeamPlayerUpdateRequest
import com.wiseduck.squadbuilder.core.network.service.SquadBuilderService
import jakarta.inject.Inject

internal class PlayerRepositoryImpl @Inject constructor(
    private val service: SquadBuilderService,
) : PlayerRepository {

    override suspend fun updateTeamPlayer(
        teamId: Int,
        playerId: Int,
        name: String,
        position: String,
        backNumber: Int?,
    ): Result<TeamPlayer> = suspendRunCatching {
        service.updateTeamPlayer(
            teamId = teamId,
            playerId = playerId,
            TeamPlayerUpdateRequest(name, position, backNumber),
        ).toModel()
    }

    override suspend fun deleteTeamPlayers(
        teamId: Int,
        playerIds: List<Int>,
    ): Result<Unit> = suspendRunCatching {
        service.deleteTeamPlayers(teamId, playerIds)
    }

    override suspend fun getTeamPlayers(
        teamId: Int,
    ): Result<List<TeamPlayer>> = suspendRunCatching {
        service.getTeamPlayers(teamId).map { it.toModel() }
    }

    override suspend fun createTeamPlayer(
        teamId: Int,
        name: String,
        position: String,
        backNumber: Int?,
        isGuest: Boolean,
    ): Result<TeamPlayer> = suspendRunCatching {
        service.createTeamPlayer(
            teamId = teamId,
            TeamPlayerCreationRequest(name, position, backNumber, isGuest),
        ).toModel()
    }
}
