package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.feature.edit.formation.data.FormationConstants.SLOT_ZONES_BOUNDS
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

fun createDefaultPlayers(quarter: Int = 1): ImmutableList<Placement> {
    val formation433 =
        listOf(
            "GK",
            "LB", "LCB", "RCB", "RB",
            "LCM", "CDM", "RCM",
            "LW", "ST", "RW",
        )

    return formation433.mapIndexed { index, positionKey ->
        val bounds =
            SLOT_ZONES_BOUNDS[positionKey]
                ?: PositionBounds(0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f)

        Placement(
            slotId = index + 1,
            playerId = null,
            playerName = "Player",
            playerPosition = positionKey,
            playerBackNumber = "+",
            quarter = quarter,
            coordX = bounds.centerX,
            coordY = bounds.centerY,
        )
    }.toPersistentList()
}

private const val SLOTS_PER_QUARTER = 11

/**
 * 서버에서 불러온 쿼터 배치를 11개 슬롯으로 복원합니다.
 *
 * 서버는 선수가 배정된 배치만 내려주므로, 그대로 쓰면 빈 슬롯이 사라집니다.
 * 불러온 배치에 1부터 slotId를 다시 매기고, 부족한 만큼 기본 포메이션의 빈 슬롯을 채웁니다.
 * 이미 차지된 포지션의 기본 슬롯은 겹치지 않도록 먼저 건너뜁니다.
 */
fun mergeWithDefaultSlots(
    quarter: Int,
    loaded: List<Placement>,
): ImmutableList<Placement> {
    val reindexed = loaded.mapIndexed { index, placement ->
        placement.copy(slotId = index + 1, quarter = quarter)
    }

    val missingCount = SLOTS_PER_QUARTER - reindexed.size
    if (missingCount <= 0) return reindexed.toPersistentList()

    val occupiedPositions = reindexed.map { it.playerPosition }.toSet()
    val (freeDefaults, occupiedDefaults) = createDefaultPlayers(quarter)
        .partition { it.playerPosition !in occupiedPositions }

    val fillers = (freeDefaults + occupiedDefaults)
        .take(missingCount)
        .mapIndexed { index, placement ->
            placement.copy(slotId = reindexed.size + index + 1)
        }

    return (reindexed + fillers).toPersistentList()
}
