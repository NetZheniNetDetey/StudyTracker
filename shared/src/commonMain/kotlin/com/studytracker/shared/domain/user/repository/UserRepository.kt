package com.studytracker.shared.domain.user.repository

import com.studytracker.shared.domain.user.model.ProfileUpdate
import com.studytracker.shared.domain.user.model.User
import com.studytracker.shared.foundation.RepositoryResult

public interface UserRepository {

    public suspend fun getMe(): RepositoryResult<User>

    public suspend fun updateProfile(update: ProfileUpdate): RepositoryResult<User>

    public suspend fun deleteAccount(): RepositoryResult<Unit>

    public suspend fun uploadAvatar(bytes: ByteArray, contentType: String): RepositoryResult<User>
}
