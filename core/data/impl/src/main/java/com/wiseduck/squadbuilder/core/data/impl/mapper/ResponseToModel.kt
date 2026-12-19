package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.FormationDetail
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.core.network.response.FormationDetailResponse
import com.wiseduck.squadbuilder.core.network.response.FormationListItemResponse
import com.wiseduck.squadbuilder.core.network.response.PlacementResponse
import com.wiseduck.squadbuilder.core.network.response.TeamPlayerResponse
import com.wiseduck.squadbuilder.core.network.response.TeamResponse

internal fun TeamResponse.toModel(): Team {
    return Team(
        teamId = teamId,
        name = name,
        ownerId = ownerId,
        ownerEmail = ownerEmail,
        createdAt = createdAt,
    )
}

internal fun TeamPlayerResponse.toModel(): TeamPlayer {
    return TeamPlayer(
        id = playerId,
        teamId = teamId,
        name = name,
        backNumber = number,
        position = position,
    )
}

internal fun FormationListItemResponse.toModel(): FormationListItem {
    return FormationListItem(
        formationId = formationId,
        name = name,
        createdAt = createdAt,
        thumbnail = thumbnail.map { PitchPoint(x = it.coordX / COORD_SCALE, y = it.coordY / COORD_SCALE) },
    )
}

internal fun PlacementResponse.toModel(): Placement {
    return Placement(
        slotId = playerId,
        playerId = playerId,
        playerName = playerName,
        playerPosition = playerPosition,
        playerBackNumber = playerBackNumber.toString(),
        quarter = quarter,
        coordX = coordX / COORD_SCALE,
        coordY = coordY / COORD_SCALE,
    )
}

internal fun FormationDetailResponse.toModel(): FormationDetail {
    return FormationDetail(
        formationId = formationId,
        name = name,
        createdAt = createdAt,
        teamId = teamId,
        teamName = teamName,
        placements = placements.map { it.toModel() },
        referees = referees,
    )
}

/** 서버 좌표(0~1000)를 앱 좌표(0~1)로 바꾸는 배율. */
private const val COORD_SCALE = 1000f
