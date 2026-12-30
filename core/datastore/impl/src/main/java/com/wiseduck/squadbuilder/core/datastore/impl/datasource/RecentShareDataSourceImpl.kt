package com.wiseduck.squadbuilder.core.datastore.impl.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wiseduck.squadbuilder.core.datastore.api.datasource.RecentShareDataSource
import com.wiseduck.squadbuilder.core.datastore.impl.di.RecentShareDataStore
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** 최근 공유 기록을 JSON 문자열 하나로 저장한다. 최대 몇 개뿐이라 Room까지 쓸 필요가 없다. */
class RecentShareDataSourceImpl @Inject constructor(
    @RecentShareDataStore private val dataStore: DataStore<Preferences>,
) : RecentShareDataSource {
    override val recentShares: Flow<List<RecentSharedLineup>> =
        dataStore.data.map { preferences -> decode(preferences[RECENT_SHARES]).map { it.toModel() } }

    override suspend fun add(item: RecentSharedLineup, maxSize: Int) = update { list ->
        (listOf(item.toEntry()) + list.filterNot { it.formationId == item.formationId }).take(maxSize)
    }

    override suspend fun removeTeam(teamId: Int) = update { list -> list.filterNot { it.teamId == teamId } }

    override suspend fun removeFormations(formationIds: List<Int>) = update { list -> list.filterNot { it.formationId in formationIds } }

    override suspend fun clear() {
        dataStore.edit { it.remove(RECENT_SHARES) }
    }

    private suspend fun update(transform: (List<Entry>) -> List<Entry>) {
        dataStore.edit { preferences ->
            preferences[RECENT_SHARES] = json.encodeToString(transform(decode(preferences[RECENT_SHARES])))
        }
    }

    private fun decode(raw: String?): List<Entry> =
        raw?.let { runCatching { json.decodeFromString<List<Entry>>(it) }.getOrNull() }.orEmpty()

    @Serializable
    private data class Entry(
        val teamId: Int,
        val teamName: String,
        val formationId: Int,
        val formationName: String,
        val quarterCount: Int,
        val sharedAtMillis: Long,
        val points: List<Point>,
    )

    @Serializable
    private data class Point(val x: Float, val y: Float, val isGuest: Boolean = false)

    private fun Entry.toModel() = RecentSharedLineup(
        teamId = teamId,
        teamName = teamName,
        formationId = formationId,
        formationName = formationName,
        quarterCount = quarterCount,
        sharedAtMillis = sharedAtMillis,
        players = points.map { ThumbnailPlayer(PitchPoint(it.x, it.y), it.isGuest) },
    )

    private fun RecentSharedLineup.toEntry() = Entry(
        teamId = teamId,
        teamName = teamName,
        formationId = formationId,
        formationName = formationName,
        quarterCount = quarterCount,
        sharedAtMillis = sharedAtMillis,
        points = players.map { Point(it.point.x, it.point.y, it.isGuest) },
    )

    private companion object {
        val RECENT_SHARES = stringPreferencesKey("RECENT_SHARES")
        val json = Json { ignoreUnknownKeys = true }
    }
}
