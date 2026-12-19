package com.wiseduck.squadbuilder.core.data.impl.repository

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.get
import com.wiseduck.squadbuilder.core.common.utils.isUpdateRequired
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.data.impl.BuildConfig
import com.wiseduck.squadbuilder.core.data.impl.remoteconfig.RemoteConfigKeys
import com.wiseduck.squadbuilder.core.data.impl.remoteconfig.parseNotices
import com.wiseduck.squadbuilder.core.model.FeatureFlags
import com.wiseduck.squadbuilder.core.model.Notice
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class RemoteConfigRepositoryImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
) : RemoteConfigRepository {

    override suspend fun getLatestVersion(): Result<String> =
        suspendCancellableCoroutine { continuation ->
            remoteConfig.fetchAndActivate().addOnCompleteListener {
                if (it.isSuccessful) {
                    val latestVersion = remoteConfig[RemoteConfigKeys.LATEST_VERSION].asString()
                    Log.d("RemoteConfig", "Latest version: $latestVersion")
                    continuation.resume(Result.success(latestVersion))
                } else {
                    Log.e("RemoteConfig", "Fetch failed")
                    continuation.resume(Result.failure(it.exception ?: IllegalStateException("Fetch failed")))
                }
            }
        }

    override suspend fun shouldUpdate(): Result<Boolean> =
        suspendCancellableCoroutine { continuation ->
            remoteConfig.fetchAndActivate().addOnCompleteListener {
                if (it.isSuccessful) {
                    val minimumVersion = remoteConfig[RemoteConfigKeys.MINIMUM_VERSION].asString()
                    val currentVersion = BuildConfig.VERSION_NAME
                    Log.d("RemoteConfig", "Minimum version: $minimumVersion")
                    continuation.resume(Result.success(isUpdateRequired(currentVersion, minimumVersion)))
                } else {
                    Log.e("RemoteConfig", "Fetch failed")
                    continuation.resume(Result.failure(it.exception ?: IllegalStateException("Fetch failed")))
                }
            }
        }

    override fun getFeatureFlags(): FeatureFlags = FeatureFlags(
        matchSchedule = remoteConfig.getBoolean(RemoteConfigKeys.FEATURE_MATCH_SCHEDULE),
        continueCard = remoteConfig.getBoolean(RemoteConfigKeys.FEATURE_CONTINUE_CARD),
    )

    override fun getNotices(): List<Notice> = parseNotices(remoteConfig.getString(RemoteConfigKeys.HOME_NOTICES))
}
