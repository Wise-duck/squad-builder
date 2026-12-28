package com.wiseduck.squadbuilder.feature.settings.profile

import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet

data class AccountMergeState(
    val mergeToken: String,
    val provider: SocialProvider,
    val accountEmail: String?,
    val maxTeams: Int,
    val teams: ImmutableList<MergeTeam>,
    val selectedTeamIds: ImmutableSet<Int> = persistentSetOf(),
) {
    val needsTeamChoice: Boolean
        get() = teams.size > maxTeams

    val remainingCount: Int
        get() = maxTeams - selectedTeamIds.size

    val teamsToDelete: List<MergeTeam>
        get() = if (needsTeamChoice) teams.filterNot { it.id in selectedTeamIds } else emptyList()

    val currentProvider: SocialProvider
        get() = SocialProvider.entries.first { it != provider }

    fun providerOf(team: MergeTeam): SocialProvider = if (team.isCurrentAccount) currentProvider else provider

    fun toggle(teamId: Int): AccountMergeState = when {
        teamId in selectedTeamIds -> copy(selectedTeamIds = (selectedTeamIds - teamId).toImmutableSet())
        remainingCount > 0 -> copy(selectedTeamIds = (selectedTeamIds + teamId).toImmutableSet())
        else -> this
    }

    fun toChoice(): MergeChoice? {
        if (needsTeamChoice && remainingCount != 0) return null

        val deleteTeamIds = teamsToDelete.map { it.id }.toSet()
        return MergeChoice(
            keepTeamIds = teams.map { it.id }.toSet() - deleteTeamIds,
            deleteTeamIds = deleteTeamIds,
        )
    }
}

internal fun AccountLinkResult.MergeRequired.toMergeState(provider: SocialProvider) = AccountMergeState(
    mergeToken = mergeToken,
    provider = provider,
    accountEmail = accountEmail,
    maxTeams = maxTeams,
    teams = teams.toImmutableList(),
)
