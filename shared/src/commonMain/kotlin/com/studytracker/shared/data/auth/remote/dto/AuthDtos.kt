package com.studytracker.shared.data.auth.remote.dto

import com.studytracker.shared.data.user.remote.dto.UserResponse
import kotlinx.serialization.Serializable

@Serializable
internal enum class OsType { ANDROID, IOS }

@Serializable
internal data class DeviceDto(
    val uuid: String,
    val os: OsType,
    val osVersion: String,
    val appVersion: String,
    val model: String? = null,
)

@Serializable
internal data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val middleName: String? = null,
    val device: DeviceDto,
)

@Serializable
internal data class LoginRequest(
    val email: String,
    val password: String,
    val device: DeviceDto,
)

@Serializable
internal data class RefreshRequest(val refreshToken: String)

@Serializable
internal data class ForgotPasswordRequest(val email: String)

@Serializable
internal data class TokenPairResponse(
    val accessToken: String,
    val refreshToken: String,
    val accessExpiresAt: String,
)

@Serializable
internal data class AuthResponse(
    val tokens: TokenPairResponse,
    val user: UserResponse,
)
