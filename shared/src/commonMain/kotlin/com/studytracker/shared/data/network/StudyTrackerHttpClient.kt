package com.studytracker.shared.data.network

import com.studytracker.shared.data.auth.remote.dto.RefreshRequest
import com.studytracker.shared.data.auth.remote.dto.TokenPairResponse
import com.studytracker.shared.foundation.Failure
import com.studytracker.shared.network.plugins.installBearerAuth
import com.studytracker.shared.network.plugins.installBearerRefresh
import com.studytracker.shared.network.plugins.installDefaultRequest
import com.studytracker.shared.network.plugins.installExceptionHandler
import com.studytracker.shared.network.plugins.installJson
import com.studytracker.shared.network.plugins.installLogger
import com.studytracker.shared.network.plugins.installTimeout
import com.studytracker.shared.storage.TokenStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.request.post
import io.ktor.client.request.setBody

internal fun studyTrackerHttpClient(
    isDebug: Boolean,
    tokenStore: TokenStore,
): HttpClient {
    val refreshClient = refreshOnlyHttpClient(isDebug)
    return HttpClient {
        installLogger(level = if (isDebug) LogLevel.ALL else LogLevel.NONE)
        installJson()
        installTimeout()
        installBearerAuth {
            loadToken = { tokenStore.currentAccess() }
            shouldSkip = ::isAuthFreePath
        }
        installBearerRefresh {
            shouldSkip = ::isAuthFreePath
            refresh = { refreshAccessToken(refreshClient, tokenStore) }
        }
        installDefaultRequest(ApiConsts.BASE_URL)
        installExceptionHandler()
    }
}

private fun refreshOnlyHttpClient(isDebug: Boolean): HttpClient = HttpClient {
    installLogger(level = if (isDebug) LogLevel.ALL else LogLevel.NONE)
    installJson()
    installTimeout()
    installDefaultRequest(ApiConsts.BASE_URL)
    installExceptionHandler()
}

private const val REFRESH_PATH = "auth/refresh"

private suspend fun refreshAccessToken(
    client: HttpClient,
    tokenStore: TokenStore,
): String? {
    val refresh = tokenStore.currentRefresh() ?: return null
    return runCatching {
        val pair: TokenPairResponse = client.post(REFRESH_PATH) {
            setBody(RefreshRequest(refreshToken = refresh))
        }.body()
        tokenStore.setTokens(accessToken = pair.accessToken, refreshToken = pair.refreshToken)
        pair.accessToken
    }.onFailure { error ->
        if (error is Failure.InvalidCredentials) tokenStore.clear()
    }.getOrNull()
}
