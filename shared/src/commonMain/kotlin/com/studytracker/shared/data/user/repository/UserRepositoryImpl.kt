package com.studytracker.shared.data.user.repository

import com.studytracker.shared.data.user.mapper.toDomain
import com.studytracker.shared.data.user.mapper.toRequest
import com.studytracker.shared.data.user.remote.UserApi
import com.studytracker.shared.data.user.remote.dto.AvatarUploadUrlRequest
import com.studytracker.shared.data.user.remote.dto.ConfirmAvatarRequest
import com.studytracker.shared.domain.user.model.ProfileUpdate
import com.studytracker.shared.domain.user.model.User
import com.studytracker.shared.domain.user.repository.UserRepository
import com.studytracker.shared.foundation.Failure
import com.studytracker.shared.foundation.RepositoryResult
import com.studytracker.shared.foundation.emptyMapper
import com.studytracker.shared.foundation.repositoryExecute
import io.ktor.client.HttpClient
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

internal class UserRepositoryImpl(
    private val api: UserApi,
) : UserRepository {

    override suspend fun getMe(): RepositoryResult<User> =
        repositoryExecute(block = { api.me() }, mapper = { it.toDomain() })

    override suspend fun updateProfile(update: ProfileUpdate): RepositoryResult<User> =
        repositoryExecute(block = { api.updateProfile(update.toRequest()) }, mapper = { it.toDomain() })

    override suspend fun deleteAccount(): RepositoryResult<Unit> =
        repositoryExecute(block = { api.deleteAccount() }, mapper = ::emptyMapper)

    override suspend fun uploadAvatar(bytes: ByteArray, contentType: String): RepositoryResult<User> =
        repositoryExecute(
            block = {
                val ticket = api.avatarUploadUrl(AvatarUploadUrlRequest(contentType))
                putPresigned(ticket.uploadUrl, bytes, contentType)
                api.confirmAvatar(ConfirmAvatarRequest(ticket.objectKey))
            },
            mapper = { it.toDomain() },
        )
}

private suspend fun putPresigned(url: String, bytes: ByteArray, contentType: String) {
    val client = HttpClient()
    try {
        val response = client.put(url) {
            contentType(ContentType.parse(contentType))
            setBody(bytes)
        }
        if (!response.status.isSuccess()) {
            throw Failure.Api(
                errorCode = response.status.value.toString(),
                displayMessage = "Avatar upload failed",
            )
        }
    } finally {
        client.close()
    }
}
