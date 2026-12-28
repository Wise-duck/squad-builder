package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.OnboardingState
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val onboardingState: Flow<OnboardingState>

    suspend fun setOnboardingCompleted(completed: Boolean)

    val loginProvider: Flow<SocialProvider>

    suspend fun getUserName(): String

    suspend fun setUsername(username: String)

    val lastSeenNoticeId: Flow<Int>

    suspend fun setLastSeenNoticeId(noticeId: Int)
}
