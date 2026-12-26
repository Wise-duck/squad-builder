package com.wiseduck.squadbuilder.feature.detail.team

import com.wiseduck.squadbuilder.core.model.FormationListItem
import kotlinx.collections.immutable.toPersistentList

internal fun FormationListItem.toLineupCard(isMatchScheduleEnabled: Boolean): LineupCard {
    val match = matchInfo.takeIf { isMatchScheduleEnabled }
    return LineupCard(
        formationId = formationId,
        name = name,
        points = thumbnail.toPersistentList(),
        opponent = match?.opponent?.trim()?.takeIf { it.isNotEmpty() },
        matchAtMillis = match?.matchAtMillis,
    )
}
