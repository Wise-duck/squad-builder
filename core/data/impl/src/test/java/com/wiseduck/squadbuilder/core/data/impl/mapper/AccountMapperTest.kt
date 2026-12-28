package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.AccountLinkResult
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.network.response.IdentityResponse
import com.wiseduck.squadbuilder.core.network.response.LinkAccountResponse
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AccountMapperTest {

    private fun error(code: Int, body: String) = Response.error<LinkAccountResponse>(code, body.toResponseBody())

    @Test
    fun readsLinkedAccounts() {
        val response = Response.success(LinkAccountResponse(listOf(IdentityResponse("google", "squad@gmail.com"))))

        assertEquals(
            AccountLinkResult.Linked(listOf(LinkedAccount(SocialProvider.GOOGLE, "squad@gmail.com"))),
            response.toModel(),
        )
    }

    @Test
    fun readsMergeRequiredFromConflict() {
        val body = """
            {"status":"MERGE_REQUIRED","mergeToken":"token","expiresInSeconds":600,"provider":"google",
             "maxTeams":2,"keepCount":2,"myTeams":[{"teamId":1,"name":"FC 새벽"}],
             "otherTeams":[{"teamId":5,"name":"주말 풋살"}]}
        """.trimIndent()

        assertEquals(
            AccountLinkResult.MergeRequired(
                mergeToken = "token",
                accountEmail = null,
                maxTeams = 2,
                teams = listOf(
                    MergeTeam(1, "FC 새벽", isCurrentAccount = true),
                    MergeTeam(5, "주말 풋살", isCurrentAccount = false),
                ),
            ),
            error(409, body).toModel(),
        )
    }

    @Test
    fun throwsOnOtherErrors() {
        val message = """{"status":400,"message":"이미 다른 구글 계정이 연결되어 있습니다."}"""

        assertThrows(HttpException::class.java) { error(400, message).toModel() }
        assertThrows(HttpException::class.java) { error(409, message).toModel() }
    }
}
