package com.studytracker.shared.data.auth.repository

import com.studytracker.shared.data.auth.mapper.loginRequest
import com.studytracker.shared.data.auth.mapper.toDeviceDto
import com.studytracker.shared.data.auth.mapper.toRequest
import com.studytracker.shared.data.auth.remote.AuthApi
import com.studytracker.shared.data.user.mapper.toDomain
import com.studytracker.shared.domain.auth.model.RegisterParams
import com.studytracker.shared.domain.auth.repository.AuthRepository
import com.studytracker.shared.domain.user.model.User
import com.studytracker.shared.foundation.RepositoryResult
import com.studytracker.shared.foundation.emptyMapper
import com.studytracker.shared.foundation.repositoryExecute
import com.studytracker.shared.platform.PlatformInfo
import com.studytracker.shared.storage.TokenStore

internal class AuthRepositoryImpl(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
    private val platformInfo: PlatformInfo,
) : AuthRepository {

    override suspend fun register(params: RegisterParams): RepositoryResult<User> =
        repositoryExecute(
            block = {
                val device = platformInfo.toDeviceDto(tokenStore.deviceId())
                val response = api.register(params.toRequest(device))
                tokenStore.setTokens(response.tokens.accessToken, response.tokens.refreshToken)
                response.user
            },
            mapper = { it.toDomain() },
        )

    override suspend fun login(email: String, password: String): RepositoryResult<User> =
        repositoryExecute(
            block = {
                val device = platformInfo.toDeviceDto(tokenStore.deviceId())
                val response = api.login(loginRequest(email, password, device))
                tokenStore.setTokens(response.tokens.accessToken, response.tokens.refreshToken)
                response.user
            },
            mapper = { it.toDomain() },
        )

    override suspend fun logout(): RepositoryResult<Unit> =
        repositoryExecute(
            block = {
                tokenStore.currentRefresh()?.takeIf { it.isNotBlank() }?.let { refresh ->
                    runCatching { api.logout(refresh) }
                }
                tokenStore.clear()
            },
            mapper = ::emptyMapper,
        )

    override suspend fun forgotPassword(email: String): RepositoryResult<Unit> =
        repositoryExecute(
            block = { api.forgotPassword(email) },
            mapper = ::emptyMapper,
        )
}
