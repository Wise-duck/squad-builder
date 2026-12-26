package com.wiseduck.squadbuilder.feature.home

import androidx.compose.runtime.Immutable
import com.wiseduck.squadbuilder.core.model.Placement
import kotlinx.collections.immutable.ImmutableList
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** 한 쿼터를 다 채운 인원. */
const val PLAYERS_PER_QUARTER = 11
private const val QUARTER_COUNT = 4

/**
 * 홈 "다가오는 경기" 카드 데이터.
 * @param assignedCounts 1~4쿼터 배정 인원. 상세를 아직 못 불러왔으면 null.
 */
@Immutable
data class UpcomingMatch(
    val teamId: Int,
    val teamName: String,
    val formationId: Int,
    val formationName: String,
    val matchAtMillis: Long,
    val place: String?,
    val opponent: String?,
    val assignedCounts: ImmutableList<Int>? = null,
)

/** 경기일까지 남은 날 수. 0이면 오늘(D-DAY). */
fun daysUntil(matchAtMillis: Long, today: LocalDate, zone: ZoneId): Long =
    ChronoUnit.DAYS.between(today, Instant.ofEpochMilli(matchAtMillis).atZone(zone).toLocalDate())

/** 쿼터별 배정 인원(선수가 있는 칸만). */
fun assignedCountsByQuarter(placements: List<Placement>): List<Int> =
    (1..QUARTER_COUNT).map { q -> placements.count { it.quarter == q && it.playerId != null } }

/** 아직 다 채우지 않은 첫 쿼터. 다 채웠으면 null. */
fun nextIncompleteQuarter(counts: List<Int>): Int? =
    counts.indexOfFirst { it < PLAYERS_PER_QUARTER }.takeIf { it >= 0 }?.plus(1)
