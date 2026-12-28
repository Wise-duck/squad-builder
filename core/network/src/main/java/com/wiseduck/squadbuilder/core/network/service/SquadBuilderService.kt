package com.wiseduck.squadbuilder.core.network.service

import com.wiseduck.squadbuilder.core.network.request.FormationSaveRequest
import com.wiseduck.squadbuilder.core.network.request.LoginRequest
import com.wiseduck.squadbuilder.core.network.request.MergeAccountsRequest
import com.wiseduck.squadbuilder.core.network.request.RefreshTokenRequest
import com.wiseduck.squadbuilder.core.network.request.TeamCreationRequest
import com.wiseduck.squadbuilder.core.network.request.TeamPlayerCreationRequest
import com.wiseduck.squadbuilder.core.network.request.TeamPlayerUpdateRequest
import com.wiseduck.squadbuilder.core.network.response.AccountInfoResponse
import com.wiseduck.squadbuilder.core.network.response.FormationDetailResponse
import com.wiseduck.squadbuilder.core.network.response.FormationResponse
import com.wiseduck.squadbuilder.core.network.response.LinkAccountResponse
import com.wiseduck.squadbuilder.core.network.response.LoginResponse
import com.wiseduck.squadbuilder.core.network.response.PageResponse
import com.wiseduck.squadbuilder.core.network.response.RefreshTokenResponse
import com.wiseduck.squadbuilder.core.network.response.TeamPlayerResponse
import com.wiseduck.squadbuilder.core.network.response.TeamResponse
import com.wiseduck.squadbuilder.core.network.response.UpcomingFormationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SquadBuilderService {
    // [AUTH] [PUBLIC] ENDPOINTS
    @POST("api/auth/social-login")
    suspend fun login(
        @Body loginRequest: LoginRequest,
    ): LoginResponse

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body refreshTokenRequest: RefreshTokenRequest,
    ): RefreshTokenResponse

    // [AUTH] [PRIVATE] ENDPOINTS
    @POST("api/auth/logout")
    suspend fun logout()

    @DELETE("api/auth/withdraw")
    suspend fun withdraw()

    @GET("api/auth/info")
    suspend fun getAccountInfo(): AccountInfoResponse

    @POST("api/auth/link")
    suspend fun linkAccount(
        @Body request: LoginRequest,
    ): Response<LinkAccountResponse>

    @POST("api/auth/link/merge")
    suspend fun mergeAccounts(
        @Body request: MergeAccountsRequest,
    ): LinkAccountResponse

    // [TEAM] [PRIVATE] ENDPOINTS
    @POST("api/teams")
    suspend fun createTeam(
        @Body request: TeamCreationRequest,
    ): TeamResponse

    @GET("api/teams")
    suspend fun getTeams(): List<TeamResponse>

    @DELETE("api/teams/{teamId}")
    suspend fun deleteTeam(
        @Path("teamId") teamId: Int,
    )

    // [TEAM PLAYER] [PRIVATE] ENDPOINTS
    @PUT("api/teams/{teamId}/players/{playerId}")
    suspend fun updateTeamPlayer(
        @Path("teamId") teamId: Int,
        @Path("playerId") playerId: Int,
        @Body() teamPlayerUpdateRequest: TeamPlayerUpdateRequest,
    ): TeamPlayerResponse

    @DELETE("api/teams/{teamId}/players")
    suspend fun deleteTeamPlayers(
        @Path("teamId") teamId: Int,
        @Query("ids") playerIds: List<Int>,
    )

    @GET("api/teams/{teamId}/players")
    suspend fun getTeamPlayers(
        @Path("teamId") teamId: Int,
    ): List<TeamPlayerResponse>

    @POST("api/teams/{teamId}/players")
    suspend fun createTeamPlayer(
        @Path("teamId") teamId: Int,
        @Body() teamPlayerCreationRequest: TeamPlayerCreationRequest,
    ): TeamPlayerResponse

    // [FORMATION] [PRIVATE] ENDPOINTS
    @GET("api/formation/page")
    suspend fun getFormationPage(
        @Query("teamId") teamId: Int,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("sort") sort: String,
    ): PageResponse<FormationResponse>

    @GET("api/formation/upcoming")
    suspend fun getUpcomingFormation(): Response<UpcomingFormationResponse>

    @GET("api/formation/{formationId}")
    suspend fun getFormationDetail(
        @Path("formationId") formationId: Int,
    ): FormationDetailResponse

    /** 서버는 201과 함께 새 포메이션 id를 본문으로 돌려준다. */
    @POST("api/formation")
    suspend fun createFormation(
        @Body request: FormationSaveRequest,
    ): Int

    @PUT("api/formation/{formationId}")
    suspend fun updateFormation(
        @Path("formationId") formationId: Int,
        @Body request: FormationSaveRequest,
    ): Unit

    @DELETE("api/formation")
    suspend fun deleteFormations(
        @Query("ids") formationIds: List<Int>,
    ): Unit
}
