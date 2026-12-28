package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.network.request.LoginRequest
import com.wiseduck.squadbuilder.core.network.response.IdentityResponse
import com.wiseduck.squadbuilder.core.network.response.LinkAccountResponse
import com.wiseduck.squadbuilder.core.network.response.MergeRequiredResponse
import com.wiseduck.squadbuilder.core.network.response.MergeTeamResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.net.HttpURLConnection

private val json = Json { ignoreUnknownKeys = true }

internal fun SocialCredential.toLoginRequest(): LoginRequest = LoginRequest(
    provider = provider.key,
    accessToken = token.takeIf { provider == SocialProvider.KAKAO },
    idToken = token.takeIf { provider == SocialProvider.GOOGLE },
)

internal fun List<IdentityResponse>.toLinkedAccounts(): List<LinkedAccount> = mapNotNull { identity ->
    SocialProvider.fromKey(identity.provider)?.let { LinkedAccount(provider = it, email = identity.email) }
}

internal fun Response<LinkAccountResponse>.toModel(): AccountLinkResult {
    if (code() == HttpURLConnection.HTTP_CONFLICT) {
        parseMergeRequired()?.let { return it.toModel() }
    }
    val linked = body() ?: throw HttpException(this)
    return AccountLinkResult.Linked(linked.identities.toLinkedAccounts())
}

private fun Response<*>.parseMergeRequired(): MergeRequiredResponse? = try {
    errorBody()?.string()?.let { json.decodeFromString<MergeRequiredResponse>(it) }
} catch (e: SerializationException) {
    null
}

private fun MergeRequiredResponse.toModel() = AccountLinkResult.MergeRequired(
    mergeToken = mergeToken,
    accountEmail = otherEmail,
    maxTeams = maxTeams,
    teams = myTeams.map { it.toModel(isCurrentAccount = true) } + otherTeams.map { it.toModel(isCurrentAccount = false) },
)

private fun MergeTeamResponse.toModel(isCurrentAccount: Boolean) =
    MergeTeam(id = teamId, name = name, isCurrentAccount = isCurrentAccount)
