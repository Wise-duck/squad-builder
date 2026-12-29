package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.common.utils.suspendRunCatching
import com.wiseduck.squadbuilder.core.data.api.repository.AuthRepository
import com.wiseduck.squadbuilder.core.data.impl.mapper.toLinkedAccounts
import com.wiseduck.squadbuilder.core.data.impl.mapper.toLoginRequest
import com.wiseduck.squadbuilder.core.data.impl.mapper.toModel
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentFormationDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentShareDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.TokenDataSource
import com.wiseduck.squadbuilder.core.datastore.api.datasource.UserDataSource
import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.SocialCredential
import com.wiseduck.squadbuilder.core.network.request.MergeAccountsRequest
import com.wiseduck.squadbuilder.core.network.service.SquadBuilderService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AuthRepositoryImpl @Inject constructor(
    private val dataSource: TokenDataSource,
    private val service: SquadBuilderService,
    private val userDataSource: UserDataSource,
    private val recentFormationDataSource: RecentFormationDataSource,
    private val recentShareDataSource: RecentShareDataSource,
) : AuthRepository {

    override val loginState: Flow<LoginState> =
        dataSource.accessToken.map { accessToken ->
            if (accessToken.isBlank()) {
                LoginState.NOT_YET
            } else {
                LoginState.LOGGED_IN
            }
        }

    override suspend fun login(
        credential: SocialCredential,
    ): Result<Unit> = suspendRunCatching {
        val response = service.login(credential.toLoginRequest())

        dataSource.apply {
            setAccessToken(response.accessToken)
            setRefreshToken(response.refreshToken)
        }

        userDataSource.apply {
            setUsername(response.username)
            setLoginProvider(credential.provider)
        }
    }

    override suspend fun logout(): Result<Unit> = suspendRunCatching {
        service.logout()
        dataSource.resetTokens()
        recentFormationDataSource.clear()
        recentShareDataSource.clear()
    }

    override suspend fun getLinkedAccounts(): Result<List<LinkedAccount>> = suspendRunCatching {
        service.getAccountInfo().identities.toLinkedAccounts()
    }

    override suspend fun linkAccount(
        credential: SocialCredential,
    ): Result<AccountLinkResult> = suspendRunCatching {
        service.linkAccount(credential.toLoginRequest()).toModel()
    }

    override suspend fun mergeAccounts(
        mergeToken: String,
        choice: MergeChoice,
    ): Result<List<LinkedAccount>> = suspendRunCatching {
        val response = service.mergeAccounts(MergeAccountsRequest(mergeToken, choice.keepTeamIds.toList()))
        choice.deleteTeamIds.forEach { teamId ->
            recentFormationDataSource.clearIfTeam(teamId)
            recentShareDataSource.removeTeam(teamId)
        }
        response.identities.toLinkedAccounts()
    }

    override suspend fun withdraw(): Result<Unit> = suspendRunCatching {
        service.withdraw()
        dataSource.resetTokens()
        recentFormationDataSource.clear()
        recentShareDataSource.clear()
    }
}
