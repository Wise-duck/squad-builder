package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.LoginState
import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.SocialCredential
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(credential: SocialCredential): Result<Unit>

    suspend fun logout(): Result<Unit>

    suspend fun withdraw(): Result<Unit>

    suspend fun getLinkedAccounts(): Result<List<LinkedAccount>>

    suspend fun linkAccount(credential: SocialCredential): Result<AccountLinkResult>

    suspend fun mergeAccounts(
        mergeToken: String,
        choice: MergeChoice,
    ): Result<List<LinkedAccount>>

    val loginState: Flow<LoginState>
}
