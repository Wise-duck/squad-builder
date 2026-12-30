package com.wiseduck.squadbuilder.feature.detail.team.mock

import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import com.wiseduck.squadbuilder.feature.detail.team.LineupCard
import com.wiseduck.squadbuilder.feature.detail.team.TeamDetailUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

private val players442 = listOf(
    PitchPoint(0.5f, 0.88f),
    PitchPoint(0.16f, 0.72f), PitchPoint(0.38f, 0.76f), PitchPoint(0.62f, 0.76f), PitchPoint(0.84f, 0.72f),
    PitchPoint(0.16f, 0.47f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.47f),
    PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f),
).mapIndexed { index, point -> ThumbnailPlayer(point, isGuest = index == 6) }.toPersistentList()

internal val teamDetailUiStateMock = TeamDetailUiState(
    teamName = "FC 와이즈덕",
    playerCount = 14,
    lineups = persistentListOf(
        LineupCard(1, "새 포메이션", players442, opponent = "강남 유나이티드", matchAtMillis = 1_797_721_200_000L),
        LineupCard(2, "자체 청백전", persistentListOf()),
    ),
    lineupCount = 2,
    admobBannerId = "",
    eventSink = {},
)
