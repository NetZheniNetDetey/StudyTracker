package com.studytracker.shared.data.user.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class UserResponse(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val middleName: String? = null,
    val avatarUrl: String? = null,
)

@Serializable
internal data class UpdateProfileRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
    val email: String? = null,
)

@Serializable
internal data class AvatarUploadUrlRequest(val contentType: String)

@Serializable
internal data class AvatarUploadUrlResponse(
    val uploadUrl: String,
    val objectKey: String,
    val expiresAt: String,
)

@Serializable
internal data class ConfirmAvatarRequest(val objectKey: String)
