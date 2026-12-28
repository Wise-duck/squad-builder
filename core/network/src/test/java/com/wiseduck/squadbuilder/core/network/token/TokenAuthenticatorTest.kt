package com.wiseduck.squadbuilder.core.network.token

import com.wiseduck.squadbuilder.core.datastore.api.datasource.TokenDataSource
import com.wiseduck.squadbuilder.core.network.request.RefreshTokenRequest
import com.wiseduck.squadbuilder.core.network.response.RefreshTokenResponse
import com.wiseduck.squadbuilder.core.network.service.SquadBuilderService
import jakarta.inject.Provider
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException
import java.lang.reflect.Proxy
import java.net.SocketTimeoutException
import retrofit2.Response as RetrofitResponse

class TokenAuthenticatorTest {
    private val tokens = FakeTokenDataSource(access = "old-access", refresh = "old-refresh")

    @Test
    fun `retries with the new token after a refresh`() {
        val request = authenticate { RefreshTokenResponse(accessToken = "new-access", refreshToken = "new-refresh") }

        assertEquals("Bearer new-access", request?.header("Authorization"))
        assertEquals("new-access", tokens.accessToken.value)
        assertEquals("new-refresh", tokens.refreshToken.value)
    }

    @Test
    fun `clears the tokens when the server rejects the refresh token`() {
        assertNull(authenticate { throw httpException(401) })

        assertEquals("", tokens.accessToken.value)
        assertEquals("", tokens.refreshToken.value)
    }

    @Test
    fun `keeps the tokens when the refresh times out`() {
        assertThrows(IOException::class.java) { authenticate { throw SocketTimeoutException() } }

        assertEquals("old-access", tokens.accessToken.value)
        assertEquals("old-refresh", tokens.refreshToken.value)
    }

    @Test
    fun `keeps the tokens when the server fails`() {
        assertThrows(IOException::class.java) { authenticate { throw httpException(503) } }

        assertEquals("old-access", tokens.accessToken.value)
        assertEquals("old-refresh", tokens.refreshToken.value)
    }

    private fun authenticate(refresh: () -> RefreshTokenResponse): Request? {
        val service = FakeService(refresh)
        val request = Request.Builder()
            .url("https://example.com/api/teams")
            .header("Authorization", "Bearer old-access")
            .build()
        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .build()
        return TokenAuthenticator(tokens, Provider { service }).authenticate(route = null, response = response)
    }

    private fun httpException(code: Int) = HttpException(RetrofitResponse.error<Unit>(code, "".toResponseBody()))

    private class FakeService(
        private val refresh: () -> RefreshTokenResponse,
    ) : SquadBuilderService by unusedService {
        override suspend fun refreshToken(refreshTokenRequest: RefreshTokenRequest): RefreshTokenResponse = refresh()
    }

    private class FakeTokenDataSource(access: String, refresh: String) : TokenDataSource {
        override val accessToken = MutableStateFlow(access)
        override val refreshToken = MutableStateFlow(refresh)

        override suspend fun getAccessToken(): String = accessToken.value

        override suspend fun getRefreshToken(): String = refreshToken.value

        override suspend fun setAccessToken(accessToken: String) {
            this.accessToken.value = accessToken
        }

        override suspend fun setRefreshToken(refreshToken: String) {
            this.refreshToken.value = refreshToken
        }

        override suspend fun resetTokens() {
            accessToken.value = ""
            refreshToken.value = ""
        }
    }

    private companion object {
        val unusedService = Proxy.newProxyInstance(
            SquadBuilderService::class.java.classLoader,
            arrayOf(SquadBuilderService::class.java),
        ) { _, method, _ -> error("Unexpected call: ${method.name}") } as SquadBuilderService
    }
}
