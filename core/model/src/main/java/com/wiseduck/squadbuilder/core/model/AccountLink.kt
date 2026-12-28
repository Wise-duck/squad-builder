package com.wiseduck.squadbuilder.core.model

data class LinkedAccount(
    val provider: SocialProvider,
    val email: String?,
)

data class MergeTeam(
    val id: Int,
    val name: String,
    val isCurrentAccount: Boolean,
)

data class MergeChoice(
    val keepTeamIds: Set<Int>,
    val deleteTeamIds: Set<Int>,
)

sealed interface AccountLinkResult {
    data class Linked(val accounts: List<LinkedAccount>) : AccountLinkResult

    data class MergeRequired(
        val mergeToken: String,
        val accountEmail: String?,
        val maxTeams: Int,
        val teams: List<MergeTeam>,
    ) : AccountLinkResult
}
