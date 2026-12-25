package com.wiseduck.squadbuilder.feature.onboarding.component

import com.wiseduck.squadbuilder.core.model.PitchPoint
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList

internal const val QUARTER_COUNT = 4

internal data class SamplePlayer(
    val position: String,
    val number: String,
    val point: PitchPoint,
    val quarters: ImmutableSet<Int>,
)

internal val SamplePlayers = persistentListOf(
    SamplePlayer("GK", "1", PitchPoint(0.5f, 0.9f), persistentSetOf(1, 2, 3, 4)),
    SamplePlayer("LB", "2", PitchPoint(0.14f, 0.71f), persistentSetOf(1, 3, 4)),
    SamplePlayer("LCB", "4", PitchPoint(0.37f, 0.74f), persistentSetOf(1, 2, 4)),
    SamplePlayer("RCB", "5", PitchPoint(0.63f, 0.74f), persistentSetOf(1, 2, 3)),
    SamplePlayer("RB", "3", PitchPoint(0.86f, 0.71f), persistentSetOf(1, 2, 3, 4)),
    SamplePlayer("LM", "8", PitchPoint(0.14f, 0.46f), persistentSetOf(1, 3, 4)),
    SamplePlayer("LCM", "6", PitchPoint(0.37f, 0.5f), persistentSetOf(1, 2, 4)),
    SamplePlayer("RCM", "10", PitchPoint(0.63f, 0.5f), persistentSetOf(1, 2, 3)),
    SamplePlayer("RM", "7", PitchPoint(0.86f, 0.46f), persistentSetOf(1, 2, 3, 4)),
    SamplePlayer("ST", "9", PitchPoint(0.37f, 0.22f), persistentSetOf(1, 3)),
    SamplePlayer("ST", "11", PitchPoint(0.63f, 0.22f), persistentSetOf(1, 2, 4)),
)

internal val SamplePoints = SamplePlayers.map { it.point }.toImmutableList()

internal val SampleNumbers = SamplePlayers.map { it.number }.toImmutableList()
