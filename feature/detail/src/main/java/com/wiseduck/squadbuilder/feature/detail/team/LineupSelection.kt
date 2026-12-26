package com.wiseduck.squadbuilder.feature.detail.team

import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentSet

internal fun ImmutableSet<Int>.toggled(formationId: Int): ImmutableSet<Int> =
    (if (formationId in this) this - formationId else this + formationId).toPersistentSet()

internal fun ImmutableSet<Int>.toggledAll(formationIds: List<Int>): ImmutableSet<Int> =
    if (size == formationIds.size) persistentSetOf() else formationIds.toPersistentSet()

internal fun ImmutableSet<Int>.keepExisting(formationIds: List<Int>): ImmutableSet<Int> =
    formationIds.filter { it in this }.toPersistentSet()
