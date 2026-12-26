package com.wiseduck.squadbuilder.core.datastore.impl.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentFormationDataSource
import com.wiseduck.squadbuilder.core.datastore.impl.di.RecentFormationDataStore
import com.wiseduck.squadbuilder.core.model.RecentFormation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecentFormationDataSourceImpl @Inject constructor(
    @RecentFormationDataStore private val dataStore: DataStore<Preferences>,
) : RecentFormationDataSource {
    override val recentFormation: Flow<RecentFormation?> =
        dataStore.data.map { preferences ->
            val teamId = preferences[TEAM_ID] ?: return@map null
            val formationId = preferences[FORMATION_ID] ?: return@map null
            RecentFormation(
                teamId = teamId,
                teamName = preferences[TEAM_NAME].orEmpty(),
                formationId = formationId,
                formationName = preferences[FORMATION_NAME].orEmpty(),
                updatedAtMillis = preferences[UPDATED_AT] ?: 0L,
            )
        }

    override suspend fun setRecentFormation(recentFormation: RecentFormation) {
        dataStore.edit { preferences ->
            preferences[TEAM_ID] = recentFormation.teamId
            preferences[TEAM_NAME] = recentFormation.teamName
            preferences[FORMATION_ID] = recentFormation.formationId
            preferences[FORMATION_NAME] = recentFormation.formationName
            preferences[UPDATED_AT] = recentFormation.updatedAtMillis
        }
    }

    override suspend fun clearIfTeam(teamId: Int) {
        dataStore.edit { preferences ->
            if (preferences[TEAM_ID] == teamId) preferences.clear()
        }
    }

    override suspend fun clearIfFormationIn(formationIds: List<Int>) {
        dataStore.edit { preferences ->
            if (preferences[FORMATION_ID] in formationIds) preferences.clear()
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val TEAM_ID = intPreferencesKey("TEAM_ID")
        val TEAM_NAME = stringPreferencesKey("TEAM_NAME")
        val FORMATION_ID = intPreferencesKey("FORMATION_ID")
        val FORMATION_NAME = stringPreferencesKey("FORMATION_NAME")
        val UPDATED_AT = longPreferencesKey("UPDATED_AT")
    }
}
