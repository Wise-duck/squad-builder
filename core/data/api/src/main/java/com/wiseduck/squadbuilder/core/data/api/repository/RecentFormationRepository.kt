package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.RecentFormation
import kotlinx.coroutines.flow.Flow

/**
 * 마지막으로 연 포메이션 기록(기기 로컬).
 * 팀·포메이션 삭제와 로그아웃·탈퇴 때는 각 Repository가 알아서 지우므로, 화면 코드는 기록만 하면 된다.
 */
interface RecentFormationRepository {
    val recentFormation: Flow<RecentFormation?>

    suspend fun record(
        teamId: Int,
        teamName: String,
        formationId: Int,
        formationName: String,
    )
}
