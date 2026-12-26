package com.wiseduck.squadbuilder.core.data.api.repository

import com.wiseduck.squadbuilder.core.model.FormationDetail
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.FormationSaveModel
import com.wiseduck.squadbuilder.core.model.Page
import com.wiseduck.squadbuilder.core.model.UpcomingFormation

interface FormationRepository {
    suspend fun getFormationPage(
        teamId: Int,
        page: Int,
        size: Int = PAGE_SIZE,
    ): Result<Page<FormationListItem>>

    suspend fun getUpcomingFormation(): Result<UpcomingFormation?>

    suspend fun getFormationDetail(formationId: Int): Result<FormationDetail>

    /** 성공하면 새 포메이션 id를 돌려준다. */
    suspend fun createFormation(request: FormationSaveModel): Result<Int>

    suspend fun updateFormation(
        formationId: Int,
        request: FormationSaveModel,
    ): Result<Unit>

    suspend fun deleteFormations(formationIds: List<Int>): Result<Unit>

    companion object {
        const val MAX_DELETE_COUNT = 100
        const val PAGE_SIZE = 20
        const val MAX_PAGE_SIZE = 50
    }
}
