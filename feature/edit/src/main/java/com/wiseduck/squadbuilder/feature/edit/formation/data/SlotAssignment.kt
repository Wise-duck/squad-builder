package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.mutate

/**
 * [slotId] 자리에 [player]를 넣는다. 자리에 있던 선수는 벤치로 빠진다(목록에서 사라지고 availablePlayers로 돌아감).
 * 같은 선수가 이미 다른 자리에 있으면 그 자리는 비워서 한 쿼터에 한 선수가 두 번 나오지 않게 한다.
 */
fun PersistentList<Placement>.withPlayerInSlot(
    slotId: Int,
    player: TeamPlayer,
): PersistentList<Placement> = mutate { list ->
    val target = list.indexOfFirst { it.slotId == slotId }
    if (target == -1) return@mutate

    val duplicate = list.indexOfFirst { it.playerId == player.id && it.slotId != slotId }
    if (duplicate != -1) list[duplicate] = list[duplicate].asEmptySlot()

    list[target] = list[target].copy(
        playerId = player.id,
        playerName = player.name,
        playerBackNumber = player.backNumber.toString(),
    )
}

fun Placement.asEmptySlot(): Placement = copy(
    playerId = null,
    playerName = EMPTY_SLOT_NAME,
    playerBackNumber = EMPTY_SLOT_NUMBER,
)

/** 쿼터별로 선수가 배정된 자리 수. 쿼터 탭에 "11명" / "7/11"로 표시한다. */
fun assignedCountByQuarter(placementsByQuarter: Map<Int, List<Placement>>): Map<Int, Int> =
    (1..4).associateWith { quarter -> placementsByQuarter[quarter].orEmpty().count { it.playerId != null } }

const val EMPTY_SLOT_NAME = "Player"
const val EMPTY_SLOT_NUMBER = "+"
