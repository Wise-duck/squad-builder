package com.wiseduck.squadbuilder.core.datastore.impl.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wiseduck.squadbuilder.core.datastore.api.datasource.UserDataSource
import com.wiseduck.squadbuilder.core.datastore.impl.di.UserDataStore
import com.wiseduck.squadbuilder.core.model.OnboardingState
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserDataSourceImpl @Inject constructor(
    @UserDataStore private val userDataStore: DataStore<Preferences>,
) : UserDataSource {
    override val onboardingState: Flow<OnboardingState> =
        userDataStore.data.map { preferences ->
            when (preferences[ONBOARDING_STATE] ?: false) {
                false -> OnboardingState.NOT_YET
                true -> OnboardingState.COMPLETED
            }
        }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        userDataStore.edit { preferences ->
            preferences[ONBOARDING_STATE] = completed
        }
    }

    override val username: Flow<String> =
        userDataStore.data.map { preferences ->
            preferences[USER_NAME] ?: ""
        }

    override suspend fun setUsername(username: String) {
        userDataStore.edit { preferences ->
            preferences[USER_NAME] = username
        }
    }

    override suspend fun getUsername(): String = username.first()

    override val loginProvider: Flow<SocialProvider> =
        userDataStore.data.map { preferences ->
            preferences[LOGIN_PROVIDER]?.let(SocialProvider::fromKey) ?: SocialProvider.KAKAO
        }

    override suspend fun setLoginProvider(provider: SocialProvider) {
        userDataStore.edit { preferences ->
            preferences[LOGIN_PROVIDER] = provider.key
        }
    }

    override val lastSeenNoticeId: Flow<Int> =
        userDataStore.data.map { preferences -> preferences[LAST_SEEN_NOTICE_ID] ?: 0 }

    override suspend fun setLastSeenNoticeId(noticeId: Int) {
        userDataStore.edit { preferences -> preferences[LAST_SEEN_NOTICE_ID] = noticeId }
    }

    private companion object {
        val USER_NAME = stringPreferencesKey("USER_NAME")
        val LOGIN_PROVIDER = stringPreferencesKey("LOGIN_PROVIDER")
        val ONBOARDING_STATE = booleanPreferencesKey("ONBOARDING_STATE")
        val LAST_SEEN_NOTICE_ID = intPreferencesKey("LAST_SEEN_NOTICE_ID")
    }
}
