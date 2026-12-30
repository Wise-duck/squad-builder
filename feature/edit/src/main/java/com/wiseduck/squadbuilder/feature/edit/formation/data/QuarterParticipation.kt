package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toImmutableSet

/**
 * 선수별로 이번 경기에서 출전한 쿼터 번호를 모은다. 빈 자리(playerId == null)는 세지 않는다.
 * 피치 칩의 출전 막대와 벤치 표시에 쓴다.
 */
fun playedQuartersByPlayer(
    placementsByQuarter: Map<Int, List<Placement>>,
): ImmutableMap<Int, ImmutableSet<Int>> =
    placementsByQuarter
        .flatMap { (quarter, placements) ->
            placements.mapNotNull { placement -> placement.playerId?.let { it to quarter } }
        }
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .mapValues { (_, quarters) -> quarters.toSortedSet().toImmutableSet() }
        .toImmutableMap()

/** 썸네일용 선수: 1쿼터, 1쿼터가 비어 있으면 선수가 있는 첫 쿼터의 배정된 선수. */
fun Map<Int, List<Placement>>.thumbnailPlayers(): List<ThumbnailPlayer> {
    val quarter = (1..4).firstOrNull { q -> this[q].orEmpty().any { it.playerId != null } } ?: return emptyList()
    return this[quarter].orEmpty().filter { it.playerId != null }.map { ThumbnailPlayer(PitchPoint(it.coordX, it.coordY), it.isGuest) }
}

data class ParticipationStats(
    val average: Double,
    val min: Int,
    val max: Int,
)

/** 선수별 출전 쿼터 수로 요약을 낸다. 평균은 한 쿼터라도 뛴 선수만, 최소와 최대는 0쿼터 선수까지 본다. */
fun participationStats(quarterCounts: List<Int>): ParticipationStats {
    val played = quarterCounts.filter { it > 0 }
    return ParticipationStats(
        average = if (played.isEmpty()) 0.0 else played.average(),
        min = quarterCounts.minOrNull() ?: 0,
        max = quarterCounts.maxOrNull() ?: 0,
    )
}
