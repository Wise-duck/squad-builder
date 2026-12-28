package com.wiseduck.squadbuilder.core.network.token

import com.wiseduck.squadbuilder.core.datastore.api.datasource.TokenDataSource
import com.wiseduck.squadbuilder.core.network.request.RefreshTokenRequest
import com.wiseduck.squadbuilder.core.network.service.SquadBuilderService
import jakarta.inject.Provider
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val dataSource: TokenDataSource,
    private val service: Provider<SquadBuilderService>,
) : Authenticator {

    private val refreshMutex = Mutex()

    override fun authenticate(
        route: Route?,
        response: Response,
    ): Request? {
        if (response.request.url.encodedPath.endsWith(REFRESH_PATH)) return null

        if (response.retryCount() >= MAX_RETRY) return null

        val failedToken = response.request.header(AUTHORIZATION)?.removePrefix(BEARER_PREFIX)

        return runBlocking {
            refreshMutex.withLock {
                val latestToken = dataSource.getAccessToken()
                if (latestToken.isNotBlank() && latestToken != failedToken) {
                    return@withLock response.request.withToken(latestToken)
                }

                val refreshToken = dataSource.getRefreshToken()
                if (refreshToken.isBlank()) {
                    dataSource.resetTokens()
                    return@withLock null
                }

                try {
                    val refreshed = service.get().refreshToken(RefreshTokenRequest(refreshToken))
                    dataSource.setAccessToken(refreshed.accessToken)
                    dataSource.setRefreshToken(refreshed.refreshToken)
                    response.request.withToken(refreshed.accessToken)
                } catch (e: Exception) {
                    if (!e.isRefreshTokenRejected()) throw IOException("Failed to refresh the access token", e)
                    dataSource.resetTokens()
                    null
                }
            }
        }
    }

    private fun Exception.isRefreshTokenRejected(): Boolean =
        this is HttpException && code() == HttpURLConnection.HTTP_UNAUTHORIZED

    private fun Request.withToken(accessToken: String): Request =
        newBuilder()
            .header(AUTHORIZATION, "$BEARER_PREFIX$accessToken")
            .build()

    private fun Response.retryCount(): Int {
        var count = 0
        var prior = priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
        const val REFRESH_PATH = "api/auth/refresh"
        const val MAX_RETRY = 1
    }
}
