package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.network.request.LinkIdentityRequest
import com.wiseduck.squadbuilder.core.network.request.LoginRequest
import com.wiseduck.squadbuilder.core.network.response.IdentityResponse
import com.wiseduck.squadbuilder.core.network.response.LinkIdentityResponse

internal fun SocialCredential.toLoginRequest(): LoginRequest = LoginRequest(
    provider = provider.key,
    accessToken = token.takeIf { provider == SocialProvider.KAKAO },
    idToken = token.takeIf { provider == SocialProvider.GOOGLE },
)

internal fun SocialCredential.toLinkRequest(choice: MergeChoice?): LinkIdentityRequest = LinkIdentityRequest(
    provider = provider.key,
    accessToken = token.takeIf { provider == SocialProvider.KAKAO },
    idToken = token.takeIf { provider == SocialProvider.GOOGLE },
    keepTeamIds = choice?.keepTeamIds?.toList(),
    deleteTeamIds = choice?.deleteTeamIds?.toList(),
)

internal fun List<IdentityResponse>.toLinkedAccounts(): List<LinkedAccount> = mapNotNull { identity ->
    SocialProvider.fromKey(identity.provider)?.let { LinkedAccount(provider = it, email = identity.email) }
}

internal fun LinkIdentityResponse.toModel(): AccountLinkResult = when (status) {
    LinkIdentityResponse.Status.LINKED -> AccountLinkResult.Linked(identities.toLinkedAccounts())
    LinkIdentityResponse.Status.MERGE_REQUIRED -> AccountLinkResult.MergeRequired(
        accountEmail = accountEmail,
        maxTeams = maxTeams,
        teams = teams.map { MergeTeam(id = it.teamId, name = it.name, isCurrentAccount = it.currentAccount) },
    )
}
