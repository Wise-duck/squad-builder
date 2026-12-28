package com.wiseduck.squadbuilder.core.datastore.api.datasource

import com.wiseduck.squadbuilder.core.model.OnboardingState
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.coroutines.flow.Flow

interface UserDataSource {
    val username: Flow<String>

    suspend fun setUsername(username: String)

    suspend fun getUsername(): String

    val loginProvider: Flow<SocialProvider>

    suspend fun setLoginProvider(provider: SocialProvider)

    val onboardingState: Flow<OnboardingState>

    suspend fun setOnboardingCompleted(completed: Boolean)

    /** 마지막으로 확인한 공지 id. 이보다 큰 공지가 있으면 알림 아이콘에 점을 띄운다. */
    val lastSeenNoticeId: Flow<Int>

    suspend fun setLastSeenNoticeId(noticeId: Int)
}
