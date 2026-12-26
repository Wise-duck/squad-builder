package com.wiseduck.squadbuilder.feature.edit.player

import com.wiseduck.squadbuilder.core.model.TeamPlayer

/** 등록 폼에서 고를 수 있는 포지션. 목록도 이 순서(골키퍼 → 공격 방향)로 묶는다. */
val ROSTER_POSITIONS = listOf("GK", "DF", "MF", "FW")

const val GUEST_GROUP = "GUEST"
const val MAX_GUEST_COUNT = 10

val TeamPlayer.rosterGroup: String get() = if (isGuest) GUEST_GROUP else position

/**
 * 검색어(이름 일부 또는 등번호)와 포지션 탭으로 거른다.
 * 숫자 검색은 등번호와 정확히 일치할 때만 맞춘다. "1"을 쳤을 때 10·11번까지 섞이면 찾기 어렵다.
 */
fun List<TeamPlayer>.filterRoster(query: String, position: String?): List<TeamPlayer> {
    val q = query.trim()
    return filter { player ->
        (position == null || player.rosterGroup == position) &&
            (q.isEmpty() || player.name.contains(q, ignoreCase = true) || player.backNumber?.toString() == q)
    }
}

/** 포지션별로 묶고 묶음 안은 등번호 순. 폼 밖의 값(예: 예전 데이터의 ST)은 그 뒤, 용병은 맨 뒤로 보낸다. */
fun List<TeamPlayer>.groupByRosterPosition(): List<Pair<String, List<TeamPlayer>>> =
    groupBy { it.rosterGroup }
        .toList()
        .sortedBy { (group, _) ->
            when (group) {
                in ROSTER_POSITIONS -> ROSTER_POSITIONS.indexOf(group)
                GUEST_GROUP -> Int.MAX_VALUE
                else -> ROSTER_POSITIONS.size
            }
        }
        .map { (position, players) -> position to players.sortedBy { it.backNumber ?: Int.MAX_VALUE } }

/** 같은 등번호를 쓰는 다른 선수. 수정 중인 본인은 제외한다. 없으면 null. */
fun List<TeamPlayer>.playerWithSameNumber(backNumber: Int, excludingPlayerId: Int?): TeamPlayer? =
    firstOrNull { it.backNumber == backNumber && it.id != excludingPlayerId }
