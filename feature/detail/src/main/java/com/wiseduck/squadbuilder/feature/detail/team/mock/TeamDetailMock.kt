package com.wiseduck.squadbuilder.feature.detail.team.mock

import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.feature.detail.team.LineupCard
import com.wiseduck.squadbuilder.feature.detail.team.TeamDetailUiState
import kotlinx.collections.immutable.persistentListOf

private val points442 = persistentListOf(
    PitchPoint(0.5f, 0.88f),
    PitchPoint(0.16f, 0.72f), PitchPoint(0.38f, 0.76f), PitchPoint(0.62f, 0.76f), PitchPoint(0.84f, 0.72f),
    PitchPoint(0.16f, 0.47f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.47f),
    PitchPoint(0.38f, 0.22f), PitchPoint(0.62f, 0.22f),
)

internal val teamDetailUiStateMock = TeamDetailUiState(
    teamId = 1,
    teamName = "FC 와이즈덕",
    playerCount = 14,
    lineups = persistentListOf(
        LineupCard(1, "12/20 vs 강남 유나이티드", "2026-12-18T09:00:00Z", points442),
        LineupCard(2, "자체 청백전", "2026-12-13T09:00:00Z", persistentListOf()),
    ),
    admobBannerId = "",
    eventSink = {},
)
