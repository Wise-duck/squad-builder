package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.FeatureFlags
import com.wiseduck.squadbuilder.core.model.Notice

interface RemoteConfigRepository {
    suspend fun getLatestVersion(): Result<String>

    suspend fun shouldUpdate(): Result<Boolean>

    /** 마지막으로 받아온 설정 값. 네트워크 요청 없이 읽는다(스플래시에서 이미 받아 둔다). */
    fun getFeatureFlags(): FeatureFlags

    /** 공지 목록(최신 순). 설정이 비었거나 형식이 틀리면 빈 목록. */
    fun getNotices(): List<Notice>
}
