package com.wiseduck.squadbuilder.feature.edit.formation.data

import androidx.compose.runtime.Immutable
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.PlacementSaveModel

private const val COORDINATE_SCALE = 1000

@Immutable
data class LineupSnapshot(
    val placements: Set<PlacementSaveModel> = emptySet(),
    val referees: Map<Int, String> = emptyMap(),
    val name: String = "",
    val matchInfo: MatchInfo? = null,
)

fun lineupSnapshot(
    placementsByQuarter: Map<Int, List<Placement>>,
    referees: Map<Int, String>,
    name: String,
    matchInfo: MatchInfo?,
): LineupSnapshot = LineupSnapshot(
    placements = placementsByQuarter.toSaveModels().toSet(),
    referees = referees.mapValues { (_, referee) -> referee.trim() }.filterValues { it.isNotEmpty() },
    name = name.trim(),
    matchInfo = matchInfo?.normalized(),
)

fun Map<Int, List<Placement>>.toSaveModels(): List<PlacementSaveModel> = flatMap { (quarter, placements) ->
    placements.mapNotNull { placement ->
        placement.playerId?.let { playerId ->
            PlacementSaveModel(
                playerId,
                quarter,
                (placement.coordX * COORDINATE_SCALE).toInt(),
                (placement.coordY * COORDINATE_SCALE).toInt(),
            )
        }
    }
}
