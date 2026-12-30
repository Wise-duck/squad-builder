package com.wiseduck.squadbuilder.feature.detail.team

import com.wiseduck.squadbuilder.core.model.Formation
import kotlinx.collections.immutable.toPersistentList

internal fun Formation.toLineupCard(isMatchScheduleEnabled: Boolean): LineupCard {
    val match = matchInfo.takeIf { isMatchScheduleEnabled }
    return LineupCard(
        formationId = formationId,
        name = name,
        players = thumbnail.toPersistentList(),
        opponent = match?.opponent?.trim()?.takeIf { it.isNotEmpty() },
        matchAtMillis = match?.matchAtMillis,
    )
}
