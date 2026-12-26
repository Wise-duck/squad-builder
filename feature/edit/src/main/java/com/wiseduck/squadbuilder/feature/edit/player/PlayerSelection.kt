package com.wiseduck.squadbuilder.feature.edit.player

import com.wiseduck.squadbuilder.core.model.TeamPlayer
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toPersistentSet

internal fun ImmutableSet<Int>.toggled(playerId: Int): ImmutableSet<Int> =
    (if (playerId in this) this - playerId else this + playerId).toPersistentSet()

internal fun ImmutableSet<Int>.coversAll(players: List<TeamPlayer>): Boolean =
    players.isNotEmpty() && players.all { it.id in this }

internal fun ImmutableSet<Int>.toggledAll(players: List<TeamPlayer>): ImmutableSet<Int> {
    val ids = players.map { it.id }.toSet()
    return (if (coversAll(players)) this - ids else this + ids).toPersistentSet()
}

internal fun ImmutableSet<Int>.keepExisting(players: List<TeamPlayer>): ImmutableSet<Int> =
    players.map { it.id }.filter { it in this }.toPersistentSet()
