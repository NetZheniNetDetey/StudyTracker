package com.studytracker.shared.domain.user.model

public data class User(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val middleName: String?,
    val avatarUrl: String?,
)

public data class ProfileUpdate(
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
    val email: String? = null,
)
