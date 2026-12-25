package com.wiseduck.squadbuilder.feature.edit.formation.data

import androidx.compose.runtime.Immutable
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer

/** [quarter]에서 [outPlayer] 대신 [inPlayer]를 넣으면 출전 차이가 줄어든다는 제안. */
@Immutable
data class BalanceSwap(
    val quarter: Int,
    val outPlayer: TeamPlayer,
    val inPlayer: TeamPlayer,
)

/** 출전 쿼터 차이가 이 값 이상일 때만 교체를 제안한다. 1쿼터 차이는 4쿼터 경기에서 피할 수 없다. */
const val BALANCE_GAP_THRESHOLD = 2

/**
 * 필드 선수(GK 제외) 중 가장 적게 뛴 선수와 가장 많이 뛴 선수를 찾아, 많이 뛴 선수가 뛰고 적게 뛴 선수는
 * 쉬는 쿼터에서 둘을 바꾸는 교체를 하나 제안한다. 골키퍼는 교대 대상이 따로라서 제외한다.
 * 후보가 여럿이면 출전이 적은 순, 등번호 순으로 정해서 결과가 매번 같다.
 */
fun suggestBalanceSwap(
    roster: List<TeamPlayer>,
    placementsByQuarter: Map<Int, List<Placement>>,
): BalanceSwap? {
    val played = playedQuartersByPlayer(placementsByQuarter)
    val fieldPlayers = roster
        .filter { it.position != GOALKEEPER }
        .map { it to (played[it.id]?.size ?: 0) }
    if (fieldPlayers.size < 2) return null

    val min = fieldPlayers.minOf { it.second }
    val max = fieldPlayers.maxOf { it.second }
    if (max - min < BALANCE_GAP_THRESHOLD) return null

    val lows = fieldPlayers.filter { it.second == min }.map { it.first }.sortedBy { it.backNumber }
    val highs = fieldPlayers.filter { it.second == max }.map { it.first }.sortedBy { it.backNumber }

    for (low in lows) {
        for (high in highs) {
            val quarter = (1..4).firstOrNull { q ->
                val ids = placementsByQuarter[q].orEmpty().mapNotNull { it.playerId }
                high.id in ids && low.id !in ids
            }
            if (quarter != null) return BalanceSwap(quarter, outPlayer = high, inPlayer = low)
        }
    }
    return null
}

private const val GOALKEEPER = "GK"
