package com.wiseduck.squadbuilder.core.data.impl.repository

import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.core.datastore.api.datasource.UserDataSource
import com.wiseduck.squadbuilder.core.model.OnboardingState
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class UserRepositoryImpl @Inject constructor(
    private val userDataSource: UserDataSource,
) : UserRepository {

    override val onboardingState: Flow<OnboardingState> = userDataSource.onboardingState

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        userDataSource.setOnboardingCompleted(completed)
    }

    override val loginProvider: Flow<SocialProvider> = userDataSource.loginProvider

    override suspend fun getUserName(): String = userDataSource.getUsername()

    override suspend fun setUsername(username: String) {
        userDataSource.setUsername(username)
    }

    override val lastSeenNoticeId: Flow<Int> = userDataSource.lastSeenNoticeId

    override suspend fun setLastSeenNoticeId(noticeId: Int) {
        userDataSource.setLastSeenNoticeId(noticeId)
    }
}
