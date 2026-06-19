package com.studytracker.shared.data.user.remote

import com.studytracker.shared.data.user.remote.dto.AvatarUploadUrlRequest
import com.studytracker.shared.data.user.remote.dto.AvatarUploadUrlResponse
import com.studytracker.shared.data.user.remote.dto.ConfirmAvatarRequest
import com.studytracker.shared.data.user.remote.dto.UpdateProfileRequest
import com.studytracker.shared.data.user.remote.dto.UserResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

internal interface UserApi {
    suspend fun me(): UserResponse
    suspend fun updateProfile(body: UpdateProfileRequest): UserResponse
    suspend fun deleteAccount()
    suspend fun avatarUploadUrl(body: AvatarUploadUrlRequest): AvatarUploadUrlResponse
    suspend fun confirmAvatar(body: ConfirmAvatarRequest): UserResponse
}

internal class DefaultUserApi(
    private val client: HttpClient,
) : UserApi {

    override suspend fun me(): UserResponse =
        client.get("me").body()

    override suspend fun updateProfile(body: UpdateProfileRequest): UserResponse =
        client.patch("me") { setBody(body) }.body()

    override suspend fun deleteAccount() {
        client.delete("me")
    }

    override suspend fun avatarUploadUrl(body: AvatarUploadUrlRequest): AvatarUploadUrlResponse =
        client.post("me/avatar/upload-url") { setBody(body) }.body()

    override suspend fun confirmAvatar(body: ConfirmAvatarRequest): UserResponse =
        client.put("me/avatar") { setBody(body) }.body()
}
