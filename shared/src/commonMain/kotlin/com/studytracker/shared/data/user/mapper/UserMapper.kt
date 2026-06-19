package com.studytracker.shared.data.user.mapper

import com.studytracker.shared.data.user.remote.dto.UpdateProfileRequest
import com.studytracker.shared.data.user.remote.dto.UserResponse
import com.studytracker.shared.domain.user.model.ProfileUpdate
import com.studytracker.shared.domain.user.model.User

internal fun UserResponse.toDomain(): User = User(
    id = id,
    email = email,
    firstName = firstName,
    lastName = lastName,
    middleName = middleName,
    avatarUrl = avatarUrl,
)

internal fun ProfileUpdate.toRequest(): UpdateProfileRequest = UpdateProfileRequest(
    firstName = firstName,
    lastName = lastName,
    middleName = middleName,
    email = email,
)
