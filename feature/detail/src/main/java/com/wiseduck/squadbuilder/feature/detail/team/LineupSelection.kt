package com.wiseduck.squadbuilder.feature.detail.team

import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet

internal fun ImmutableSet<Int>.toggled(formationId: Int): ImmutableSet<Int> =
    (if (formationId in this) this - formationId else this + formationId).toPersistentSet()

internal fun ImmutableSet<Int>.toggledAll(lineups: List<LineupCard>): ImmutableSet<Int> =
    if (size == lineups.size) persistentSetOf() else lineups.map { it.formationId }.toPersistentSet()

internal fun ImmutableSet<Int>.keepExisting(lineups: List<LineupCard>): ImmutableSet<Int> =
    lineups.map { it.formationId }.filter { it in this }.toPersistentSet()
