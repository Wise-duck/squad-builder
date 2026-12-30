package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.Formation
import com.wiseduck.squadbuilder.core.model.FormationDetail
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.Page
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.Team
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import com.wiseduck.squadbuilder.core.model.UpcomingFormation
import com.wiseduck.squadbuilder.core.network.response.FormationDetailResponse
import com.wiseduck.squadbuilder.core.network.response.FormationResponse
import com.wiseduck.squadbuilder.core.network.response.PageResponse
import com.wiseduck.squadbuilder.core.network.response.PlacementResponse
import com.wiseduck.squadbuilder.core.network.response.TeamPlayerResponse
import com.wiseduck.squadbuilder.core.network.response.TeamResponse
import com.wiseduck.squadbuilder.core.network.response.UpcomingFormationResponse
import java.time.Instant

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
        isGuest = guest,
    )
}

internal fun FormationResponse.toModel(): Formation {
    return Formation(
        formationId = formationId,
        name = name,
        createdAt = createdAt,
        thumbnail = thumbnail.map { ThumbnailPlayer(PitchPoint(x = it.coordX / COORD_SCALE, y = it.coordY / COORD_SCALE), isGuest = it.guest) },
        matchInfo = toMatchInfo(matchAt, matchPlace, opponent),
    )
}

internal fun PageResponse<FormationResponse>.toModel(): Page<Formation> {
    return Page(
        items = content.map { it.toModel() },
        totalCount = totalCount,
        hasNext = hasNext,
    )
}

internal fun UpcomingFormationResponse.toModel(): UpcomingFormation {
    return UpcomingFormation(
        teamId = teamId,
        teamName = teamName,
        formationId = formationId,
        name = name,
        matchAtMillis = Instant.parse(matchAt).toEpochMilli(),
        place = matchPlace?.takeIf { it.isNotBlank() },
        opponent = opponent?.takeIf { it.isNotBlank() },
    )
}

internal fun PlacementResponse.toModel(): Placement {
    return Placement(
        slotId = playerId,
        playerId = playerId,
        playerName = playerName,
        playerPosition = playerPosition,
        playerBackNumber = playerBackNumber?.toString().orEmpty(),
        quarter = quarter,
        coordX = coordX / COORD_SCALE,
        coordY = coordY / COORD_SCALE,
        isGuest = playerGuest,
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
        matchInfo = toMatchInfo(matchAt, matchPlace, opponent),
    )
}

/** 서버 경기 일정 → 모델. 셋 다 비어 있으면 null. 시각을 읽을 수 없으면 시각만 버린다. */
internal fun toMatchInfo(matchAt: String?, place: String?, opponent: String?): MatchInfo? {
    val millis = matchAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
    return MatchInfo(matchAtMillis = millis, place = place?.takeIf { it.isNotBlank() }, opponent = opponent?.takeIf { it.isNotBlank() })
        .takeUnless { it.isEmpty }
}

/** 서버 좌표(0~1000)를 앱 좌표(0~1)로 바꾸는 배율. */
private const val COORD_SCALE = 1000f
