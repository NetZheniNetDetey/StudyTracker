package com.studytracker.shared.domain.auth.repository

import com.studytracker.shared.domain.auth.model.RegisterParams
import com.studytracker.shared.domain.user.model.User
import com.studytracker.shared.foundation.RepositoryResult

public interface AuthRepository {

    public suspend fun register(params: RegisterParams): RepositoryResult<User>

    public suspend fun login(email: String, password: String): RepositoryResult<User>

    public suspend fun logout(): RepositoryResult<Unit>

    public suspend fun forgotPassword(email: String): RepositoryResult<Unit>
}
