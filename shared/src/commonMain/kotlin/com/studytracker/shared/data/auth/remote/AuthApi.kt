package com.studytracker.shared.data.auth.remote

import com.studytracker.shared.data.auth.remote.dto.AuthResponse
import com.studytracker.shared.data.auth.remote.dto.ForgotPasswordRequest
import com.studytracker.shared.data.auth.remote.dto.LoginRequest
import com.studytracker.shared.data.auth.remote.dto.RefreshRequest
import com.studytracker.shared.data.auth.remote.dto.RegisterRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

internal interface AuthApi {
    suspend fun register(body: RegisterRequest): AuthResponse
    suspend fun login(body: LoginRequest): AuthResponse
    suspend fun logout(refreshToken: String)
    suspend fun forgotPassword(email: String)
}

internal class DefaultAuthApi(
    private val client: HttpClient,
) : AuthApi {

    override suspend fun register(body: RegisterRequest): AuthResponse =
        client.post("auth/register") { setBody(body) }.body()

    override suspend fun login(body: LoginRequest): AuthResponse =
        client.post("auth/login") { setBody(body) }.body()

    override suspend fun logout(refreshToken: String) {
        client.post("auth/logout") { setBody(RefreshRequest(refreshToken)) }
    }

    override suspend fun forgotPassword(email: String) {
        client.post("auth/forgot-password") { setBody(ForgotPasswordRequest(email)) }
    }
}
